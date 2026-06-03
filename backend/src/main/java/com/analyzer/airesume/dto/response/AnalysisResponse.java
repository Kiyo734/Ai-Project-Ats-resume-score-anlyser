package com.analyzer.airesume.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResponse {
    private Long id;
    private Long resumeId;
    private Integer atsScore;
    private Integer skillsScore;
    private Integer experienceScore;
    private Integer formattingScore;
    private Integer grammarScore;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private String formattingFeedback;
    private String experienceFeedback;
    private String skillsFeedback;
    private String suggestions;
    private String summary;
    private LocalDateTime createdAt;
}
