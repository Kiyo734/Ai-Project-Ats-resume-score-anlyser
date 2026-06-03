package com.analyzer.airesume.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeFile(MultipartFile file);
    byte[] loadFile(String filePath);
    void deleteFile(String filePath);
}
