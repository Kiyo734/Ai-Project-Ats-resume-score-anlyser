package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.response.AnalysisResponse;
import com.analyzer.airesume.dto.response.ResumeResponse;
import com.analyzer.airesume.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {
    ResumeResponse uploadResume(UserPrincipal currentUser, MultipartFile file, String jobDescription);
    ResumeResponse getResume(UserPrincipal currentUser, Long resumeId);
    Page<ResumeResponse> getResumes(UserPrincipal currentUser, int page, int size);
    void deleteResume(UserPrincipal currentUser, Long resumeId);
    AnalysisResponse getAnalysis(UserPrincipal currentUser, Long resumeId);
    AnalysisResponse analyzeResume(UserPrincipal currentUser, Long resumeId, String jobDescription);
}
