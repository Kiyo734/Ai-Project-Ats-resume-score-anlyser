package com.analyzer.airesume.controller;

import com.analyzer.airesume.dto.request.AnalysisRequest;
import com.analyzer.airesume.dto.response.AnalysisResponse;
import com.analyzer.airesume.dto.response.ApiResponse;
import com.analyzer.airesume.security.CurrentUser;
import com.analyzer.airesume.security.UserPrincipal;
import com.analyzer.airesume.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyzeResume(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody AnalysisRequest request) {
        AnalysisResponse analysisResponse = analysisService.analyzeResume(currentUser, request);
        return ResponseEntity.ok(analysisResponse);
    }

    @GetMapping("/history")
    public ResponseEntity<Page<AnalysisResponse>> getAnalysisHistory(
            @CurrentUser UserPrincipal currentUser,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<AnalysisResponse> history = analysisService.getAnalysisHistory(currentUser, page, size);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnalysisResponse> getAnalysisById(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id) {
        AnalysisResponse analysisResponse = analysisService.getAnalysisById(currentUser, id);
        return ResponseEntity.ok(analysisResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteAnalysis(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id) {
        analysisService.deleteAnalysisById(currentUser, id);
        return ResponseEntity.ok(new ApiResponse(true, "Analysis report deleted successfully"));
    }
}
