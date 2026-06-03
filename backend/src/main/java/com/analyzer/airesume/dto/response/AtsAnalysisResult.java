package com.analyzer.airesume.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtsAnalysisResult {
    private Integer atsScore;
    private Integer skillsScore;
    private Integer projectsScore;
    private Integer experienceScore;
    private Integer educationScore;
    private Integer formattingScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> recommendations;
}
