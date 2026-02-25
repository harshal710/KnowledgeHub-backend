package com.knowledge.platform.controller;

import com.knowledge.platform.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/improve")
    public ResponseEntity<Map<String, String>> improveContent(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String content = request.get("content");
        String mode = request.getOrDefault("mode", "clarity");

        if (content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Content is required"));
        }

        String improved = aiService.improveContent(content, mode);
        return ResponseEntity.ok(Map.of("improvedContent", improved));
    }

    @PostMapping("/suggest-title")
    public ResponseEntity<Map<String, String>> suggestTitle(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String content = request.get("content");
        if (content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Content is required"));
        }

        String title = aiService.suggestTitle(content);
        return ResponseEntity.ok(Map.of("suggestedTitle", title));
    }

    @PostMapping("/generate-summary")
    public ResponseEntity<Map<String, String>> generateSummary(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String content = request.get("content");
        String title = request.getOrDefault("title", "");

        if (content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Content is required"));
        }

        String summary = aiService.generateSummary(content, title);
        return ResponseEntity.ok(Map.of("summary", summary));
    }

    @PostMapping("/suggest-tags")
    public ResponseEntity<Map<String, Object>> suggestTags(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String content = request.getOrDefault("content", "");
        String category = request.getOrDefault("category", "TECH");

        List<String> tags = aiService.suggestTags(content, category);
        return ResponseEntity.ok(Map.of("suggestedTags", tags));
    }
}
