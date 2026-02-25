package com.knowledge.platform.service;

import com.knowledge.platform.dto.ArticleCreateRequest;
import com.knowledge.platform.dto.ArticleResponse;
import com.knowledge.platform.dto.ArticleUpdateRequest;
import com.knowledge.platform.dto.AuthorInfo;
import com.knowledge.platform.exception.ResourceNotFoundException;
import com.knowledge.platform.exception.UnauthorizedException;
import com.knowledge.platform.model.Article;
import com.knowledge.platform.model.Article.Category;
import com.knowledge.platform.model.Article.Status;
import com.knowledge.platform.model.User;
import com.knowledge.platform.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;

    @Transactional
    public ArticleResponse createArticle(ArticleCreateRequest request, User author) {
        Article article = Article.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .summary(request.getSummary())
                .category(request.getCategory() != null ? request.getCategory() : Category.TECH)
                .tags(request.getTags())
                .status(request.getStatus() != null ? request.getStatus() : Status.PUBLISHED)
                .author(author)
                .build();

        Article saved = articleRepository.save(article);
        log.info("Article created with id: {} by user: {}", saved.getId(), author.getEmail());
        return mapToResponse(saved);
    }

    @Transactional
    public ArticleResponse updateArticle(Long id, ArticleUpdateRequest request, User currentUser) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with id: " + id));

        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to edit this article");
        }

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        if (request.getCategory() != null)
            article.setCategory(request.getCategory());
        article.setTags(request.getTags());
        if (request.getStatus() != null)
            article.setStatus(request.getStatus());

        Article saved = articleRepository.save(article);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteArticle(Long id, User currentUser) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with id: " + id));

        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to delete this article");
        }

        articleRepository.delete(article);
        log.info("Article deleted: {} by user: {}", id, currentUser.getEmail());
    }

    public ArticleResponse getArticleById(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with id: " + id));
        return mapToResponse(article);
    }

    public Page<ArticleResponse> getPublishedArticles(int page, int size, String category, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (search != null && !search.isBlank() && category != null && !category.isBlank()) {
            Category cat = Category.valueOf(category.toUpperCase());
            return articleRepository.searchArticlesByCategory(search, cat, pageable).map(this::mapToResponse);
        } else if (search != null && !search.isBlank()) {
            return articleRepository.searchArticles(search, pageable).map(this::mapToResponse);
        } else if (category != null && !category.isBlank()) {
            Category cat = Category.valueOf(category.toUpperCase());
            return articleRepository.findByStatusAndCategory(Status.PUBLISHED, cat, pageable).map(this::mapToResponse);
        } else {
            return articleRepository.findByStatus(Status.PUBLISHED, pageable).map(this::mapToResponse);
        }
    }

    public List<ArticleResponse> getUserArticles(Long userId) {
        return articleRepository.findByAuthorIdOrderByCreatedAtDesc(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private ArticleResponse mapToResponse(Article article) {
        return ArticleResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .summary(article.getSummary())
                .category(article.getCategory())
                .tags(article.getTags())
                .status(article.getStatus())
                .author(AuthorInfo.builder()
                        .id(article.getAuthor().getId())
                        .username(article.getAuthor().getUsername())
                        .email(article.getAuthor().getEmail())
                        .build())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }
}
