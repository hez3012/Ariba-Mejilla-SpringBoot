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
public class TrashUserResponseDTO {

    private Long id;
    private String name;
    private LocalDateTime deletedAt;
}
