package com.analyzer.airesume.service;

public interface ResumeParserService {
    String extractText(byte[] fileData, String fileType);
}
