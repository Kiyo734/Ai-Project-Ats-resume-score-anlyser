package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.request.AnalysisRequest;
import com.analyzer.airesume.dto.response.AnalysisResponse;
import com.analyzer.airesume.dto.response.AtsAnalysisResult;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService {

    private final AnalysisRepository analysisRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final AtsScoringService atsScoringService;

    @Override
    @Transactional
    public AnalysisResponse analyzeResume(UserPrincipal currentUser, AnalysisRequest request) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Resume resume = resumeRepository.findByIdAndUser(request.getResumeId(), user)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", request.getResumeId()));

        // Update Job Description context if provided in this request
        if (request.getJobDescription() != null && !request.getJobDescription().trim().isEmpty()) {
            resume.setJobDescription(request.getJobDescription());
            resumeRepository.save(resume);
        }

        String jdToUse = resume.getJobDescription() != null ? resume.getJobDescription() : "";

        // Perform programmatic scoring
        AtsAnalysisResult result = atsScoringService.calculateAtsScore(resume.getExtractedText(), jdToUse);

        // Check if an analysis already exists for this resume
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

    @Override
    @Transactional(readOnly = true)
    public Page<AnalysisResponse> getAnalysisHistory(UserPrincipal currentUser, int page, int size) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        // Enforce page bounds validation
        int validatedSize = Math.min(100, Math.max(1, size));

        Pageable pageable = PageRequest.of(page, validatedSize, Sort.by("createdAt").descending());
        Page<Analysis> analyses = analysisRepository.findByResumeUser(user, pageable);

        return analyses.map(this::mapToAnalysisResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalysisResponse getAnalysisById(UserPrincipal currentUser, Long analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis", "id", analysisId));

        // Security check: ensure analysis belongs to current user
        if (!analysis.getResume().getUser().getId().equals(currentUser.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied. You do not own this analysis report.");
        }

        return mapToAnalysisResponse(analysis);
    }

    @Override
    @Transactional
    public void deleteAnalysisById(UserPrincipal currentUser, Long analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis", "id", analysisId));

        // Security check: ensure analysis belongs to current user
        if (!analysis.getResume().getUser().getId().equals(currentUser.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied. You do not own this analysis report.");
        }

        analysisRepository.delete(analysis);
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
