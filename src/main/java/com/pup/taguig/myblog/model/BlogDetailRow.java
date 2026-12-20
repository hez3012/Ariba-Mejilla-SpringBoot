package com.pup.taguig.myblog.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BlogDetailRow {

    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String body;
    private Long categoryId;
    private String categoryName;
    private String authorName;
    private LocalDateTime createdAt;
}
