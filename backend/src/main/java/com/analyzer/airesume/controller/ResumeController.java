package com.analyzer.airesume.controller;

import com.analyzer.airesume.dto.request.AnalysisRequest;
import com.analyzer.airesume.dto.response.AnalysisResponse;
import com.analyzer.airesume.dto.response.ApiResponse;
import com.analyzer.airesume.dto.response.ResumeResponse;
import com.analyzer.airesume.security.CurrentUser;
import com.analyzer.airesume.security.UserPrincipal;
import com.analyzer.airesume.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<ResumeResponse> uploadResume(
            @CurrentUser UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "jobDescription", required = false) String jobDescription) {
        ResumeResponse resumeResponse = resumeService.uploadResume(currentUser, file, jobDescription);
        return new ResponseEntity<>(resumeResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<ResumeResponse>> getResumes(
            @CurrentUser UserPrincipal currentUser,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<ResumeResponse> resumes = resumeService.getResumes(currentUser, page, size);
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResumeResponse> getResume(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id) {
        ResumeResponse resumeResponse = resumeService.getResume(currentUser, id);
        return ResponseEntity.ok(resumeResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteResume(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id) {
        resumeService.deleteResume(currentUser, id);
        return ResponseEntity.ok(new ApiResponse(true, "Resume deleted successfully"));
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<AnalysisResponse> analyzeResume(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody AnalysisRequest analysisRequest) {
        AnalysisResponse analysisResponse = resumeService.analyzeResume(currentUser, id, analysisRequest.getJobDescription());
        return ResponseEntity.ok(analysisResponse);
    }

    @GetMapping("/{id}/analysis")
    public ResponseEntity<AnalysisResponse> getAnalysis(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id) {
        AnalysisResponse analysisResponse = resumeService.getAnalysis(currentUser, id);
        return ResponseEntity.ok(analysisResponse);
    }
}
