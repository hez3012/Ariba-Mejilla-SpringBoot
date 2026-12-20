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
public class BlogSummaryResponseDTO {

    private Long id;
    private String title;
    private String description;
    private CategoryResponseDTO category;
    private NamedRefResponseDTO author;
    private LocalDateTime createdAt;
}
