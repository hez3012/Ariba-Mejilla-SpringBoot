package com.pup.taguig.myblog.service;

import com.pup.taguig.myblog.dto.BlogDetailResponseDTO;
import com.pup.taguig.myblog.dto.BlogRequestDTO;
import com.pup.taguig.myblog.dto.BlogSummaryResponseDTO;
import com.pup.taguig.myblog.dto.PageResponseDTO;

public interface BlogService {

    PageResponseDTO<BlogSummaryResponseDTO> list(String q, Long authorId, Long categoryId, Long tagId, Integer page);

    BlogDetailResponseDTO getById(Long id);

    BlogDetailResponseDTO create(BlogRequestDTO request);

    BlogDetailResponseDTO update(Long id, BlogRequestDTO request);

    void softDelete(Long id);
}
