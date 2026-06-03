package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.request.AnalysisRequest;
import com.analyzer.airesume.dto.response.AnalysisResponse;
import com.analyzer.airesume.security.UserPrincipal;
import org.springframework.data.domain.Page;

public interface AnalysisService {
    AnalysisResponse analyzeResume(UserPrincipal currentUser, AnalysisRequest request);
    Page<AnalysisResponse> getAnalysisHistory(UserPrincipal currentUser, int page, int size);
    AnalysisResponse getAnalysisById(UserPrincipal currentUser, Long analysisId);
    void deleteAnalysisById(UserPrincipal currentUser, Long analysisId);
}
