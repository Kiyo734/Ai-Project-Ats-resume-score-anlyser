package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.response.AtsAnalysisResult;

public interface AtsScoringService {
    AtsAnalysisResult calculateAtsScore(String resumeText, String jobDescription);
}
