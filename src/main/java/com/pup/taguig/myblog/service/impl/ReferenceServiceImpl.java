package com.pup.taguig.myblog.service.impl;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.pup.taguig.myblog.dto.CategoryResponseDTO;
import com.pup.taguig.myblog.dto.StatusResponseDTO;
import com.pup.taguig.myblog.dto.TagResponseDTO;
import com.pup.taguig.myblog.repository.CategoryMapper;
import com.pup.taguig.myblog.repository.StatusMapper;
import com.pup.taguig.myblog.repository.TagMapper;
import com.pup.taguig.myblog.service.ReferenceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReferenceServiceImpl implements ReferenceService {

    private final StatusMapper statusMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    @Override
    public List<StatusResponseDTO> getStatuses() {
        return statusMapper.findAll().stream()
                                     .map(status -> new StatusResponseDTO(status.getId(), status.getName()))
                                     .toList();
    }

    @Override
    public List<CategoryResponseDTO> getCategories() {
        Comparator<CategoryResponseDTO> byNameThenId = Comparator
                .comparing(CategoryResponseDTO::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(CategoryResponseDTO::getId);

        return categoryMapper.findAll().stream()
                                       .map(category -> new CategoryResponseDTO(category.getId(), category.getName()))
                                       .sorted(byNameThenId)
                                       .toList();
    }

    @Override
    public List<TagResponseDTO> getTags() {
        Comparator<TagResponseDTO> byNameThenId = Comparator
                .comparing(TagResponseDTO::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(TagResponseDTO::getId);

        return tagMapper.findAll().stream()
                                  .map(tag -> new TagResponseDTO(tag.getId(), tag.getName()))
                                  .sorted(byNameThenId)
                                  .toList();
    }
}
