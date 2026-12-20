package com.pup.taguig.myblog.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponseDTO {

    private Long id;
    private Long blogId;
    private NamedRefResponseDTO user;
    private String body;
    private LocalDateTime createdAt;
}
