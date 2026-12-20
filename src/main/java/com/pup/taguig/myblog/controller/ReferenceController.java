package com.pup.taguig.myblog.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.myblog.dto.CategoryResponseDTO;
import com.pup.taguig.myblog.dto.StatusResponseDTO;
import com.pup.taguig.myblog.dto.TagResponseDTO;
import com.pup.taguig.myblog.service.ReferenceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferenceController {

    private final ReferenceService referenceService;

    @GetMapping("/statuses")
    public List<StatusResponseDTO> statuses() {
        return referenceService.getStatuses();
    }

    @GetMapping("/categories")
    public List<CategoryResponseDTO> categories() {
        return referenceService.getCategories();
    }

    @GetMapping("/tags")
    public List<TagResponseDTO> tags() {
        return referenceService.getTags();
    }
}
