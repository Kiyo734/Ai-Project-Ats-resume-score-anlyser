package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.response.AtsAnalysisResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

class AtsScoringServiceTest {

    private AtsScoringService atsScoringService;

    @BeforeEach
    void setUp() {
        // Pass RestTemplate and ObjectMapper instances to comply with updated constructor
        atsScoringService = new AtsScoringServiceImpl(new RestTemplate(), new ObjectMapper());
    }

    @Test
    void testCalculateAtsScore_WithEmptyResume_ReturnsEmptyResult() {
        AtsAnalysisResult result = atsScoringService.calculateAtsScore("", "Looking for Java developer");

        assertNotNull(result);
        assertEquals(0, result.getAtsScore());
        assertEquals(0, result.getSkillsScore());
        assertTrue(result.getMatchedSkills().isEmpty());
        assertFalse(result.getRecommendations().isEmpty());
    }

    @Test
    void testCalculateAtsScore_WithNullResume_ReturnsEmptyResult() {
        AtsAnalysisResult result = atsScoringService.calculateAtsScore(null, "Java, React");

        assertNotNull(result);
        assertEquals(0, result.getAtsScore());
    }

    @Test
    void testCalculateAtsScore_WithPerfectMatch_CalculatesCorrectly() {
        String resumeText = "Experienced Software Engineer. Technical skills: Java, Spring Boot, React, Docker, Kubernetes, MySQL. " +
                "Work Experience: Developed enterprise REST APIs. Designed scalable microservices. " +
                "Projects: Developed capstone application. GitHub repository link at portfolio. " +
                "Education: Bachelor of Science in Computer Science from State University.";
                
        String jobDescription = "Required skills: Java, Spring Boot, React, Docker, Kubernetes, MySQL.";

        AtsAnalysisResult result = atsScoringService.calculateAtsScore(resumeText, jobDescription);

        assertNotNull(result);
        assertTrue(result.getAtsScore() > 70, "Score should reflect matching skills and formatting.");
        assertTrue(result.getMatchedSkills().contains("java"));
        assertTrue(result.getMatchedSkills().contains("spring boot"));
        assertTrue(result.getMatchedSkills().contains("react"));
        assertTrue(result.getMatchedSkills().contains("docker"));
        assertTrue(result.getMissingSkills().isEmpty(), "No required skills should be missing.");
    }

    @Test
    void testCalculateAtsScore_WithMissingSkills_IdentifiesCorrectly() {
        String resumeText = "Software Engineer. Skills: Java, Spring Boot, MySQL. " +
                "Education: BS in Computer Science.";
                
        String jobDescription = "Required skills: Java, React, Docker, Kubernetes, Kafka.";

        AtsAnalysisResult result = atsScoringService.calculateAtsScore(resumeText, jobDescription);

        assertNotNull(result);
        assertTrue(result.getMatchedSkills().contains("java"));
        assertFalse(result.getMatchedSkills().contains("react"));
        assertTrue(result.getMissingSkills().contains("react"));
        assertTrue(result.getMissingSkills().contains("docker"));
        assertTrue(result.getMissingSkills().contains("kafka"));
    }
}
