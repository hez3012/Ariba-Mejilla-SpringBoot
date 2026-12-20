package com.pup.taguig.myblog.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.myblog.dto.BlogDetailResponseDTO;
import com.pup.taguig.myblog.dto.BlogRequestDTO;
import com.pup.taguig.myblog.dto.BlogSummaryResponseDTO;
import com.pup.taguig.myblog.dto.PageResponseDTO;
import com.pup.taguig.myblog.service.BlogService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @GetMapping
    public PageResponseDTO<BlogSummaryResponseDTO> list(
            @RequestParam(required = false) String q,
            @RequestParam(name = "author_id", required = false) Long authorId,
            @RequestParam(name = "category_id", required = false) Long categoryId,
            @RequestParam(name = "tag_id", required = false) Long tagId,
            @RequestParam(required = false) Integer page) {
        return blogService.list(q, authorId, categoryId, tagId, page);
    }

    @GetMapping("/{id}")
    public BlogDetailResponseDTO get(@PathVariable Long id) {
        return blogService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BlogDetailResponseDTO create(@Valid @RequestBody BlogRequestDTO request) {
        return blogService.create(request);
    }

    @PutMapping("/{id}")
    public BlogDetailResponseDTO update(@PathVariable Long id, @Valid @RequestBody BlogRequestDTO request) {
        return blogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        blogService.softDelete(id);
    }
}
