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
public class TrashBlogRow {

    private Long id;
    private String title;
    private Long authorId;
    private String authorName;
    private LocalDateTime deletedAt;
}
