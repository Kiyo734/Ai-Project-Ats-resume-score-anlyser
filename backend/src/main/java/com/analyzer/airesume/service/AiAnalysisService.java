package com.analyzer.airesume.service;

import com.analyzer.airesume.entity.Analysis;

public interface AiAnalysisService {
    Analysis analyze(String resumeText, String jobDescription);
}
