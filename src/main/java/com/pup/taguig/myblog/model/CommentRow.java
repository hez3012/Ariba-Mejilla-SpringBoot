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
public class CommentRow {

    private Long id;
    private Long blogId;
    private Long userId;
    private String userName;
    private String body;
    private LocalDateTime createdAt;
}
