package com.pup.taguig.myblog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentRequestDTO {

    @NotNull(message = "Commenter is required.")
    private Long userId;

    @NotBlank(message = "Comment is required.")
    @Size(max = 1000, message = "Comment must be at most 1000 characters.")
    private String body;
}
