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
public class Blog {

    private Long id;
    private Long userId;
    private Long categoryId;
    private String title;
    private String description;
    private String body;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}
