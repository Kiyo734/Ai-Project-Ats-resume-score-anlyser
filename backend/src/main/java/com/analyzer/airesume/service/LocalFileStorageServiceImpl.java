package com.analyzer.airesume.service;

import com.analyzer.airesume.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalFileStorageServiceImpl implements FileStorageService {

    private static final String UPLOAD_DIR = "uploads";
    private final Path fileStorageLocation;

    public LocalFileStorageServiceImpl() {
        this.fileStorageLocation = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create file upload directory: " + ex.getMessage());
        }
    }

    @Override
    public String storeFile(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Filename is invalid.");
        }

        // Clean path to prevent directory traversal attack
        String cleanedFileName = Paths.get(originalFileName).getFileName().toString();
        
        // Append unique UUID to prevent overwriting files with identical names
        String uniqueFileName = UUID.randomUUID() + "_" + cleanedFileName;

        try {
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return uniqueFileName;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store file: " + ex.getMessage());
        }
    }

    @Override
    public byte[] loadFile(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            if (!Files.exists(file)) {
                throw new ApiException(HttpStatus.NOT_FOUND, "File not found: " + filePath);
            }
            return Files.readAllBytes(file);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read file: " + ex.getMessage());
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            // Log warning but don't break transaction
            System.err.println("Failed to delete physical file: " + filePath + ". Error: " + ex.getMessage());
        }
    }
}
