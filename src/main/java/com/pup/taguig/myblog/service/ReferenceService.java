package com.pup.taguig.myblog.service;

import java.util.List;

import com.pup.taguig.myblog.dto.CategoryResponseDTO;
import com.pup.taguig.myblog.dto.StatusResponseDTO;
import com.pup.taguig.myblog.dto.TagResponseDTO;

public interface ReferenceService {

    List<StatusResponseDTO> getStatuses();

    List<CategoryResponseDTO> getCategories();

    List<TagResponseDTO> getTags();
}
