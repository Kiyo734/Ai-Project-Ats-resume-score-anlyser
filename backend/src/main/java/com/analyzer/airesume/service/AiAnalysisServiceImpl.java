package com.analyzer.airesume.service;

import com.analyzer.airesume.entity.Analysis;
import org.springframework.stereotype.Service;

@Service
public class AiAnalysisServiceImpl implements AiAnalysisService {

    @Override
    public Analysis analyze(String resumeText, String jobDescription) {
        throw new UnsupportedOperationException("LLM parsing and evaluation execution logic not implemented yet.");
    }
}
