package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.response.AnalysisResponse;
import com.analyzer.airesume.dto.response.AtsAnalysisResult;
import com.analyzer.airesume.dto.response.ResumeResponse;
import com.analyzer.airesume.entity.Analysis;
import com.analyzer.airesume.entity.Resume;
import com.analyzer.airesume.entity.User;
import com.analyzer.airesume.exception.ApiException;
import com.analyzer.airesume.exception.ResourceNotFoundException;
import com.analyzer.airesume.repository.AnalysisRepository;
import com.analyzer.airesume.repository.ResumeRepository;
import com.analyzer.airesume.repository.UserRepository;
import com.analyzer.airesume.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ResumeParserService resumeParserService;
    private final AnalysisRepository analysisRepository;
    private final AtsScoringService atsScoringService;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public ResumeResponse uploadResume(UserPrincipal currentUser, MultipartFile file, String jobDescription) {
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File is empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File size exceeds maximum limit of 5MB.");
        }

        String fileType = file.getContentType();
        String originalFilename = file.getOriginalFilename();
        
        // Validate it's a PDF
        if (!"application/pdf".equalsIgnoreCase(fileType) && 
            (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf"))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF files are supported.");
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        try {
            // Save physical file
            String uniqueFileName = fileStorageService.storeFile(file);
            
            // Extract text in-memory
            String extractedText = resumeParserService.extractText(file.getBytes(), "application/pdf");

            Resume resume = Resume.builder()
                    .fileName(originalFilename)
                    .fileType("application/pdf")
                    .filePath(uniqueFileName) // Decoupled storage path
                    .extractedText(extractedText)
                    .jobDescription(jobDescription)
                    .user(user)
                    .build();

            Resume savedResume = resumeRepository.save(resume);
            return mapToResumeResponse(savedResume);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload resume file: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getResume(UserPrincipal currentUser, Long resumeId) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Resume resume = resumeRepository.findByIdAndUser(resumeId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        return mapToResumeResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResumeResponse> getResumes(UserPrincipal currentUser, int page, int size) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        // Enforce maximum size validation to prevent OOM / resource exhaustion attacks
        int validatedSize = Math.min(100, Math.max(1, size));

        Pageable pageable = PageRequest.of(page, validatedSize, Sort.by("uploadedAt").descending());
        Page<Resume> resumes = resumeRepository.findByUser(user, pageable);

        return resumes.map(this::mapToResumeResponse);
    }

    @Override
    @Transactional
    public void deleteResume(UserPrincipal currentUser, Long resumeId) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Resume resume = resumeRepository.findByIdAndUser(resumeId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        // Delete physical file
        fileStorageService.deleteFile(resume.getFilePath());

        resumeRepository.delete(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalysisResponse getAnalysis(UserPrincipal currentUser, Long resumeId) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Resume resume = resumeRepository.findByIdAndUser(resumeId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        Analysis analysis = analysisRepository.findByResumeId(resume.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Analysis", "resumeId", resumeId));

        return mapToAnalysisResponse(analysis);
    }

    @Override
    @Transactional
    public AnalysisResponse analyzeResume(UserPrincipal currentUser, Long resumeId, String jobDescription) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Resume resume = resumeRepository.findByIdAndUser(resumeId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        // Update Job Description context if a new one is provided
        if (jobDescription != null && !jobDescription.trim().isEmpty()) {
            resume.setJobDescription(jobDescription);
            resumeRepository.save(resume);
        }

        String jdToUse = resume.getJobDescription() != null ? resume.getJobDescription() : "";

        // Calculate score
        AtsAnalysisResult result = atsScoringService.calculateAtsScore(resume.getExtractedText(), jdToUse);

        // Save or Update Analysis
        Analysis analysis = analysisRepository.findByResumeId(resume.getId()).orElse(null);
        if (analysis == null) {
            analysis = Analysis.builder()
                    .resume(resume)
                    .build();
        }

        analysis.setScore(result.getAtsScore());
        analysis.setMatchedKeywords(String.join(",", result.getMatchedSkills()));
        analysis.setMissingKeywords(String.join(",", result.getMissingSkills()));
        analysis.setSuggestions(String.join("\n", result.getRecommendations()));

        Analysis savedAnalysis = analysisRepository.save(analysis);
        resume.setAnalysis(savedAnalysis);

        return mapToAnalysisResponse(savedAnalysis);
    }

    private ResumeResponse mapToResumeResponse(Resume resume) {
        return ResumeResponse.builder()
                .id(resume.getId())
                .fileName(resume.getFileName())
                .fileType(resume.getFileType())
                .jobDescription(resume.getJobDescription())
                .uploadedAt(resume.getUploadedAt())
                .analyzed(resume.getAnalysis() != null)
                .build();
    }

    private AnalysisResponse mapToAnalysisResponse(Analysis analysis) {
        List<String> matchedKeywordsList = parseKeywords(analysis.getMatchedKeywords());
        List<String> missingKeywordsList = parseKeywords(analysis.getMissingKeywords());

        return AnalysisResponse.builder()
                .id(analysis.getId())
                .resumeId(analysis.getResume().getId())
                .atsScore(analysis.getScore())
                .skillsScore(null) 
                .experienceScore(null)
                .formattingScore(null)
                .grammarScore(null)
                .matchedKeywords(matchedKeywordsList) 
                .missingKeywords(missingKeywordsList)
                .formattingFeedback(null)
                .experienceFeedback(null)
                .skillsFeedback(null)
                .suggestions(analysis.getSuggestions())
                .createdAt(analysis.getCreatedAt())
                .build();
    }

    private List<String> parseKeywords(String keywordsStr) {
        if (keywordsStr == null || keywordsStr.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(keywordsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
