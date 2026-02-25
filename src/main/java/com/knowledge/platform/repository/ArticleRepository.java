package com.knowledge.platform.repository;

import com.knowledge.platform.model.Article;
import com.knowledge.platform.model.Article.Category;
import com.knowledge.platform.model.Article.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

        Page<Article> findByStatus(Status status, Pageable pageable);

        Page<Article> findByStatusAndCategory(Status status, Category category, Pageable pageable);

        @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND " +
                        "(LOWER(CAST(a.title AS string)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                        "LOWER(CAST(a.content AS string)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                        "LOWER(CAST(a.tags AS string)) LIKE LOWER(CONCAT('%', :query, '%')))")
        Page<Article> searchArticles(@Param("query") String query, Pageable pageable);

        @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND a.category = :category AND " +
                        "(LOWER(CAST(a.title AS string)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                        "LOWER(CAST(a.content AS string)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                        "LOWER(CAST(a.tags AS string)) LIKE LOWER(CONCAT('%', :query, '%')))")
        Page<Article> searchArticlesByCategory(@Param("query") String query, @Param("category") Category category,
                        Pageable pageable);

        List<Article> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

        long countByAuthorId(Long authorId);
}
