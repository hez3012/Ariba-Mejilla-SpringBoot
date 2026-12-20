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
public class UserListRow {

    private Long id;
    private String name;
    private String email;
    private Long statusId;
    private String statusName;
    private Integer blogCount;
    private LocalDateTime createdAt;
}
