package com.pup.taguig.myblog.service;

import java.util.List;

import com.pup.taguig.myblog.dto.CommentRequestDTO;
import com.pup.taguig.myblog.dto.CommentResponseDTO;

public interface CommentService {

    List<CommentResponseDTO> listByBlogId(Long blogId);

    CommentResponseDTO create(Long blogId, CommentRequestDTO request);

    void delete(Long commentId);
}
