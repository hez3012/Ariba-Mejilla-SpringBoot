package com.pup.taguig.myblog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.myblog.dto.CommentRequestDTO;
import com.pup.taguig.myblog.dto.CommentResponseDTO;
import com.pup.taguig.myblog.service.CommentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/api/blogs/{blogId}/comments")
    public List<CommentResponseDTO> list(@PathVariable Long blogId) {
        return commentService.listByBlogId(blogId);
    }

    @PostMapping("/api/blogs/{blogId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDTO create(@PathVariable Long blogId, @Valid @RequestBody CommentRequestDTO request) {
        return commentService.create(blogId, request);
    }

    @DeleteMapping("/api/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        commentService.delete(id);
    }
}
