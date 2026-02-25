package com.knowledge.platform.controller;

import com.knowledge.platform.dto.ArticleCreateRequest;
import com.knowledge.platform.dto.ArticleResponse;
import com.knowledge.platform.dto.ArticleUpdateRequest;
import com.knowledge.platform.model.User;
import com.knowledge.platform.service.ArticleService;
import com.knowledge.platform.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        Page<ArticleResponse> articles = articleService.getPublishedArticles(page, size, category, search);
        return ResponseEntity.ok(Map.of(
                "articles", articles.getContent(),
                "currentPage", articles.getNumber(),
                "totalPages", articles.getTotalPages(),
                "totalElements", articles.getTotalElements(),
                "hasNext", articles.hasNext(),
                "hasPrevious", articles.hasPrevious()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getArticle(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.getArticleById(id));
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(
            @Valid @RequestBody ArticleCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(request, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody ArticleUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(articleService.updateArticle(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        articleService.deleteArticle(id, user);
        return ResponseEntity.ok(Map.of("message", "Article deleted successfully"));
    }

    @GetMapping("/my-articles")
    public ResponseEntity<List<ArticleResponse>> getMyArticles(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(articleService.getUserArticles(user.getId()));
    }
}
