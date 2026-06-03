package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.response.AtsAnalysisResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AtsScoringServiceImpl implements AtsScoringService {

    @Value("${app.ai.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${app.ai.gemini.model:gemini-1.5-flash}")
    private String geminiModel;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Technical keywords dictionary
    private static final Set<String> TECH_DICTIONARY = Set.of(
        "java", "spring boot", "spring security", "jpa", "hibernate", "maven", "gradle",
        "mysql", "postgresql", "oracle", "sql", "redis", "mongodb", "cassandra", "kafka", "rabbitmq",
        "python", "django", "flask", "fastapi", "javascript", "typescript", "react", "angular", "vue",
        "next.js", "node.js", "express", "html", "css", "docker", "kubernetes", "aws", "azure", "gcp",
        "git", "github", "gitlab", "jenkins", "ci/cd", "microservices", "rest api", "graphql", "soap",
        "junit", "mockito", "selenium", "agile", "scrum", "jira", "linux", "c++", "c#", "go", "rust",
        "scala", "kotlin", "swift", "flutter", "react native", "devops", "cloud", "security"
    );

    @Override
    public AtsAnalysisResult calculateAtsScore(String resumeText, String jobDescription) {
        if (resumeText == null || resumeText.trim().isEmpty()) {
            return buildEmptyResult();
        }

        // Delegate to Google Gemini API if configured; otherwise, fall back to local parsing
        if (geminiApiKey != null && !geminiApiKey.trim().isEmpty()) {
            try {
                return calculateAtsScoreWithGemini(resumeText, jobDescription);
            } catch (Exception e) {
                log.error("Failed to execute Gemini AI audit scoring. Falling back to local algorithmic checks.", e);
            }
        } else {
            log.info("Gemini API key is not configured. Utilizing local programmatic matching.");
        }

        return calculateAtsScoreLocally(resumeText, jobDescription);
    }

    private AtsAnalysisResult calculateAtsScoreWithGemini(String resumeText, String jobDescription) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + geminiModel + ":generateContent?key=" + geminiApiKey;

        // Formulate prompt forcing JSON formatting rules
        String systemInstructions = "You are a professional ATS parser engine. Compare the candidate's resume with the job description and output a structured JSON evaluation. You must respond ONLY with a single JSON block. Do not include markdown code block syntax (like ```json ... ```) or any additional conversational text. Your response must match this schema:\n" +
                "{\n" +
                "  \"atsScore\": Integer,\n" +
                "  \"skillsScore\": Integer,\n" +
                "  \"projectsScore\": Integer,\n" +
                "  \"experienceScore\": Integer,\n" +
                "  \"educationScore\": Integer,\n" +
                "  \"formattingScore\": Integer,\n" +
                "  \"matchedSkills\": [String],\n" +
                "  \"missingSkills\": [String],\n" +
                "  \"recommendations\": [String]\n" +
                "}\n" +
                "Compute scores based on these weights:\n" +
                "- Skills Match = 40% (overall tech alignment)\n" +
                "- Projects Match = 20% (use of action verbs, portfolio references)\n" +
                "- Experience Match = 20% (impact metrics, duration of roles)\n" +
                "- Education Match = 10% (relevant degrees)\n" +
                "- Formatting Quality = 10% (layout formatting, sections)\n";

        String userPrompt = "Resume Text:\n" + resumeText + "\n\nJob Description:\n" + jobDescription;

        // Build Gemini REST payload structure
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", systemInstructions + "\n\n" + userPrompt);

        Map<String, Object> parts = new HashMap<>();
        parts.put("parts", Collections.singletonList(textPart));

        Map<String, Object> contents = new HashMap<>();
        contents.put("contents", Collections.singletonList(parts));

        // Enforce JSON configuration response schema
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("responseMimeType", "application/json");
        contents.put("generationConfig", generationConfig);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(contents), headers);
        String responseStr = restTemplate.postForObject(url, entity, String.class);

        // Parse response content payload
        JsonNode responseNode = objectMapper.readTree(responseStr);
        String jsonText = responseNode.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text")
                .asText();

        // Convert parsed text back into Result DTO mappings
        return objectMapper.readValue(jsonText, AtsAnalysisResult.class);
    }

    private AtsAnalysisResult calculateAtsScoreLocally(String resumeText, String jobDescription) {
        String normalizedResume = normalizeText(resumeText);
        String normalizedJd = normalizeText(jobDescription);

        // 1. Skills Matching (40% Weight)
        Set<String> jdSkills = extractSkills(normalizedJd);
        Set<String> resumeSkills = extractSkills(normalizedResume);

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        if (jdSkills.isEmpty()) {
            // Default to dictionary intersection if no JD provided or no skills found in JD
            jdSkills = new HashSet<>(TECH_DICTIONARY);
        }

        for (String skill : jdSkills) {
            if (containsSkill(normalizedResume, skill)) {
                matchedSkills.add(skill);
            } else {
                missingSkills.add(skill);
            }
        }

        int skillsScore = jdSkills.isEmpty() ? 40 : (int) (((double) matchedSkills.size() / jdSkills.size()) * 40);

        // 2. Projects Matching (20% Weight)
        int projectsScore = evaluateProjects(normalizedResume);

        // 3. Experience Match (20% Weight)
        int experienceScore = evaluateExperience(normalizedResume);

        // 4. Education Match (10% Weight)
        int educationScore = evaluateEducation(normalizedResume);

        // 5. Formatting Quality (10% Weight)
        int formattingScore = evaluateFormatting(resumeText, normalizedResume);

        // Calculate Overall Score
        int atsScore = skillsScore + projectsScore + experienceScore + educationScore + formattingScore;
        atsScore = Math.min(100, Math.max(0, atsScore));

        // Generate Recommendations
        List<String> recommendations = generateRecommendations(missingSkills, projectsScore, experienceScore, educationScore, formattingScore);

        return AtsAnalysisResult.builder()
                .atsScore(atsScore)
                .skillsScore(skillsScore)
                .projectsScore(projectsScore)
                .experienceScore(experienceScore)
                .educationScore(educationScore)
                .formattingScore(formattingScore)
                .matchedSkills(matchedSkills)
                .missingSkills(missingSkills)
                .recommendations(recommendations)
                .build();
    }

    private String normalizeText(String text) {
        if (text == null) return "";
        return text.toLowerCase()
                .replaceAll("[^a-zA-Z0-9\\s+#\\-.]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Set<String> extractSkills(String normalizedText) {
        Set<String> extracted = new HashSet<>();
        if (normalizedText.isEmpty()) {
            return extracted;
        }

        for (String skill : TECH_DICTIONARY) {
            if (containsSkill(normalizedText, skill)) {
                extracted.add(skill);
            }
        }
        return extracted;
    }

    private boolean containsSkill(String text, String skill) {
        String escapedSkill = Pattern.quote(skill);
        String regex = "\\b" + escapedSkill + "\\b";
        if (skill.endsWith("+") || skill.endsWith("#")) {
            regex = "\\b" + escapedSkill + "(?!\\w)";
        }
        Pattern pattern = Pattern.compile(regex);
        return pattern.matcher(text).find();
    }

    private int evaluateProjects(String text) {
        int score = 0;
        if (text.contains("project") || text.contains("projects") || text.contains("capstone")) {
            score += 8;
        }
        if (text.contains("built") || text.contains("developed") || text.contains("designed") || 
            text.contains("implemented") || text.contains("created") || text.contains("architected")) {
            score += 8;
        }
        if (text.contains("github") || text.contains("gitlab") || text.contains("portfolio") || text.contains("http")) {
            score += 4;
        }
        return Math.min(20, score);
    }

    private int evaluateExperience(String text) {
        int score = 0;
        if (text.contains("experience") || text.contains("employment") || text.contains("work history") || text.contains("professional history")) {
            score += 8;
        }
        Pattern metricPattern = Pattern.compile("(\\d+%|\\$\\d+|increased|reduced|saved|improved|managed)");
        Matcher matcher = metricPattern.matcher(text);
        int matches = 0;
        while (matcher.find() && matches < 4) {
            matches++;
        }
        score += matches * 2;

        if (text.contains("years") || text.contains("yr") || text.contains("months")) {
            score += 4;
        }
        return Math.min(20, score);
    }

    private int evaluateEducation(String text) {
        int score = 0;
        if (text.contains("bachelor") || text.contains("master") || text.contains("phd") || 
            text.contains("degree") || text.contains("bs") || text.contains("ms") || 
            text.contains("computer science") || text.contains("b.tech") || text.contains("b.s") || text.contains("m.s")) {
            score += 6;
        }
        if (text.contains("university") || text.contains("college") || text.contains("school") || text.contains("education")) {
            score += 4;
        }
        return Math.min(10, score);
    }

    private int evaluateFormatting(String rawText, String normalizedText) {
        int score = 0;
        if (normalizedText.contains("skills")) score += 2;
        if (normalizedText.contains("experience") || normalizedText.contains("work")) score += 2;
        if (normalizedText.contains("education")) score += 2;
        if (normalizedText.contains("project") || normalizedText.contains("projects")) score += 2;

        String[] words = rawText.split("\\s+");
        if (words.length >= 150 && words.length <= 1500) {
            score += 2;
        }
        return Math.min(10, score);
    }

    private List<String> generateRecommendations(List<String> missingSkills, int projectsScore, int experienceScore, int educationScore, int formattingScore) {
        List<String> recommendations = new ArrayList<>();

        if (!missingSkills.isEmpty()) {
            List<String> limitSkills = missingSkills.stream().limit(5).collect(Collectors.toList());
            recommendations.add("Incorporate missing core skills: " + String.join(", ", limitSkills) + " into your profile.");
        }

        if (projectsScore < 15) {
            recommendations.add("Enhance your Projects section by detailing action verbs (e.g. 'designed', 'developed') and adding portfolio/GitHub link references.");
        }

        if (experienceScore < 15) {
            recommendations.add("Quantify your professional achievements under Work Experience. Use metrics like percentages (%), dollar amounts ($), or team size identifiers to show impact.");
        }

        if (educationScore < 8) {
            recommendations.add("Clearly state your education credentials, academic degrees (e.g., BS, MS, Bachelor's), major field of study, and institution name.");
        }

        if (formattingScore < 8) {
            recommendations.add("Organize your resume format with clearly defined, standard headers (Skills, Work Experience, Projects, Education) and keep length between 1-2 pages.");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("Your resume matches highly with the criteria. Review details to ensure bullet points are concise.");
        }

        return recommendations;
    }

    private AtsAnalysisResult buildEmptyResult() {
        return AtsAnalysisResult.builder()
                .atsScore(0)
                .skillsScore(0)
                .projectsScore(0)
                .experienceScore(0)
                .educationScore(0)
                .formattingScore(0)
                .matchedSkills(Collections.emptyList())
                .missingSkills(Collections.emptyList())
                .recommendations(Collections.singletonList("No text found. Upload a valid, text-rich PDF resume to begin."))
                .build();
    }
}
