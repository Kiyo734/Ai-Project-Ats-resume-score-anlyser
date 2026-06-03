package com.analyzer.airesume.service;

import com.analyzer.airesume.exception.ApiException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class ResumeParserServiceImpl implements ResumeParserService {

    @Override
    public String extractText(byte[] fileData, String fileType) {
        if (!"application/pdf".equalsIgnoreCase(fileType)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported file type. Only PDF files are supported!");
        }

        try (PDDocument document = Loader.loadPDF(fileData)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.trim().isEmpty()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "PDF file is empty or does not contain extractable text.");
            }
            return text.trim();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to parse PDF resume: " + e.getMessage());
        }
    }
}
