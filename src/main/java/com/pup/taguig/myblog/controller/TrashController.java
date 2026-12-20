package com.pup.taguig.myblog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.myblog.dto.BlogDetailResponseDTO;
import com.pup.taguig.myblog.dto.TrashBlogResponseDTO;
import com.pup.taguig.myblog.dto.TrashUserResponseDTO;
import com.pup.taguig.myblog.dto.UserResponseDTO;
import com.pup.taguig.myblog.service.TrashService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/trash")
@RequiredArgsConstructor
public class TrashController {

    private final TrashService trashService;

    @GetMapping("/users")
    public List<TrashUserResponseDTO> users() {
        return trashService.listTrashUsers();
    }

    @GetMapping("/blogs")
    public List<TrashBlogResponseDTO> blogs() {
        return trashService.listTrashBlogs();
    }

    @PostMapping("/users/{id}/restore")
    public UserResponseDTO restoreUser(@PathVariable Long id) {
        return trashService.restoreUser(id);
    }

    @PostMapping("/blogs/{id}/restore")
    public BlogDetailResponseDTO restoreBlog(@PathVariable Long id) {
        return trashService.restoreBlog(id);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        trashService.deleteUserPermanently(id);
    }

    @DeleteMapping("/blogs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBlog(@PathVariable Long id) {
        trashService.deleteBlogPermanently(id);
    }
}
