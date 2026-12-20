package com.pup.taguig.myblog.service;

import java.util.List;

import com.pup.taguig.myblog.dto.BlogDetailResponseDTO;
import com.pup.taguig.myblog.dto.TrashBlogResponseDTO;
import com.pup.taguig.myblog.dto.TrashUserResponseDTO;
import com.pup.taguig.myblog.dto.UserResponseDTO;

public interface TrashService {

    List<TrashUserResponseDTO> listTrashUsers();

    List<TrashBlogResponseDTO> listTrashBlogs();

    UserResponseDTO restoreUser(Long id);

    BlogDetailResponseDTO restoreBlog(Long id);

    void deleteUserPermanently(Long id);

    void deleteBlogPermanently(Long id);
}
