package com.pup.taguig.myblog.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BlogDetailResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String body;
    private CategoryResponseDTO category;
    private NamedRefResponseDTO author;
    private List<TagResponseDTO> tags;
    private LocalDateTime createdAt;
}
