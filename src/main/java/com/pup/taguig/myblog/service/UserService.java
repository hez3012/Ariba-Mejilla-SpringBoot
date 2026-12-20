package com.pup.taguig.myblog.service;

import java.util.List;

import com.pup.taguig.myblog.dto.PageResponseDTO;
import com.pup.taguig.myblog.dto.UserOptionResponseDTO;
import com.pup.taguig.myblog.dto.UserRequestDTO;
import com.pup.taguig.myblog.dto.UserResponseDTO;

public interface UserService {

    PageResponseDTO<UserResponseDTO> list(String q, Long statusId, Integer page);

    UserResponseDTO getById(Long id);

    UserResponseDTO create(UserRequestDTO request);

    UserResponseDTO update(Long id, UserRequestDTO request);

    void softDelete(Long id);

    List<UserOptionResponseDTO> listOptions();
}
