package com.knowledge.platform.dto;

import com.knowledge.platform.model.Article.Category;
import com.knowledge.platform.model.Article.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleUpdateRequest {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;

    private String summary;
    private Category category;
    private String tags;
    private Status status;
}
