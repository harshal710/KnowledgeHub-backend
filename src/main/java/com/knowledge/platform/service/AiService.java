package com.knowledge.platform.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * AI Service - Mock implementation with real API-ready structure.
 * To integrate real AI: replace mock methods with OpenAI/Claude API calls.
 * The service contracts (method signatures, return types) remain the same.
 */
@Slf4j
@Service
public class AiService {

    private final Random random = new Random();

    /**
     * Improves article content using AI.
     * TODO: Replace with real OpenAI/Claude API call when API key is available.
     */
    public String improveContent(String content, String mode) {
        log.info("AI improve content called with mode: {}", mode);
        // Mock implementation - structured for real API integration
        return switch (mode) {
            case "clarity" -> improveClarity(content);
            case "grammar" -> improveGrammar(content);
            case "concise" -> makeConcise(content);
            default -> improveClarity(content);
        };
    }

    /**
     * Generates a title suggestion based on content.
     */
    public String suggestTitle(String content) {
        log.info("AI suggest title called");
        // Extract first meaningful sentence and create a title from it
        String[] sentences = content.replaceAll("<[^>]*>", "").split("[.!?]");
        if (sentences.length > 0 && !sentences[0].isBlank()) {
            String firstSentence = sentences[0].trim();
            if (firstSentence.length() > 60) {
                firstSentence = firstSentence.substring(0, 57) + "...";
            }
            return firstSentence;
        }
        return "Understanding Modern Software Development";
    }

    /**
     * Generates a short summary for an article.
     * This is called when creating/editing articles for home page cards.
     */
    public String generateSummary(String content, String title) {
        log.info("AI generate summary called");
        // Strip HTML tags and create summary
        String plainText = content.replaceAll("<[^>]*>", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (plainText.length() > 200) {
            return plainText.substring(0, 197) + "...";
        }
        return plainText.isEmpty() ? "An insightful article about " + title : plainText;
    }

    /**
     * Suggests relevant tags based on content.
     * Returns comma-separated tags.
     */
    public List<String> suggestTags(String content, String category) {
        log.info("AI suggest tags called for category: {}", category);
        // Mock tag suggestions based on category
        return switch (category) {
            case "AI" -> List.of("machine-learning", "neural-networks", "deep-learning", "python", "tensorflow");
            case "BACKEND" -> List.of("api", "rest", "microservices", "spring-boot", "database");
            case "FRONTEND" -> List.of("react", "javascript", "css", "ui-ux", "web-design");
            case "DEVOPS" -> List.of("docker", "kubernetes", "ci-cd", "jenkins", "aws");
            case "DATABASE" -> List.of("sql", "mysql", "postgresql", "nosql", "optimization");
            case "SECURITY" -> List.of("authentication", "authorization", "jwt", "oauth", "encryption");
            case "CLOUD" -> List.of("aws", "azure", "gcp", "serverless", "cloud-native");
            default -> List.of("programming", "software-engineering", "best-practices", "tutorial", "guide");
        };
    }

    // ===== Mock AI Implementations =====

    private String improveClarity(String content) {
        String plain = content.replaceAll("<[^>]*>", "");
        String improved = plain
                .replaceAll("utilize", "use")
                .replaceAll("in order to", "to")
                .replaceAll("it is important to note that", "note that")
                .replaceAll("due to the fact that", "because")
                .replaceAll("a large number of", "many")
                .replaceAll("at the present time", "now");

        return "<p>" + improved.replace("\n", "</p><p>") + "</p>" +
                "\n\n<!-- AI Enhanced: Improved for clarity and readability -->";
    }

    private String improveGrammar(String content) {
        String plain = content.replaceAll("<[^>]*>", "");
        // Basic grammar improvements simulation
        String improved = plain
                .replaceAll("dont", "don't")
                .replaceAll("cant", "can't")
                .replaceAll("wont", "won't")
                .replaceAll("its a", "it's a")
                .trim();

        return "<p>" + improved.replace("\n", "</p><p>") + "</p>" +
                "\n\n<!-- AI Enhanced: Grammar and punctuation checked -->";
    }

    private String makeConcise(String content) {
        String plain = content.replaceAll("<[^>]*>", "").trim();
        // Simulate conciseness by taking key sentences
        String[] sentences = plain.split("[.!?]+");
        StringBuilder concise = new StringBuilder();
        int maxSentences = Math.min(sentences.length, Math.max(2, sentences.length / 2));
        for (int i = 0; i < maxSentences; i++) {
            if (!sentences[i].isBlank()) {
                concise.append(sentences[i].trim()).append(". ");
            }
        }

        return "<p>" + concise.toString().trim() + "</p>" +
                "\n\n<!-- AI Enhanced: Made more concise -->";
    }
}
