package com.pup.taguig.myblog.dto;

import java.util.List;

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
public class BlogRequestDTO {

    @NotNull(message = "Author is required.")
    private Long userId;

    private Long categoryId;

    @NotBlank(message = "Title is required.")
    @Size(max = 255, message = "Title must be at most 255 characters.")
    private String title;

    @Size(max = 255, message = "Description must be at most 255 characters.")
    private String description;

    @NotBlank(message = "Body is required.")
    @Size(max = 200000, message = "Body must be at most 200,000 characters.")
    private String body;

    private List<Long> tagIds;
}
