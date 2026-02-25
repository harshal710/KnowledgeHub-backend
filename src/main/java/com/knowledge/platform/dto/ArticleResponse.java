package com.knowledge.platform.dto;

import com.knowledge.platform.model.Article.Category;
import com.knowledge.platform.model.Article.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleResponse {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private Category category;
    private String tags;
    private Status status;
    private AuthorInfo author;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
