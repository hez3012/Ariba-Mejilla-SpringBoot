package com.pup.taguig.myblog.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pup.taguig.myblog.dto.PageResponseDTO;
import com.pup.taguig.myblog.dto.StatusResponseDTO;
import com.pup.taguig.myblog.dto.UserOptionResponseDTO;
import com.pup.taguig.myblog.dto.UserRequestDTO;
import com.pup.taguig.myblog.dto.UserResponseDTO;
import com.pup.taguig.myblog.model.User;
import com.pup.taguig.myblog.model.UserListRow;
import com.pup.taguig.myblog.repository.StatusMapper;
import com.pup.taguig.myblog.repository.UserMapper;
import com.pup.taguig.myblog.service.UserService;
import com.pup.taguig.myblog.service.support.DtoMapper;
import com.pup.taguig.myblog.service.support.QuerySupport;
import com.pup.taguig.myblog.service.support.QuerySupport.FieldValidationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final int PAGE_SIZE = 10;
    private static final String EMAIL_TAKEN = "That email is already used.";
    private static final String USER_NOT_FOUND = "User not found.";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserMapper userMapper;
    private final StatusMapper statusMapper;

    private final DtoMapper<UserListRow, UserResponseDTO> toUserResponse = this::convertToResponse;

    public static class UserNotFoundException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public UserNotFoundException(String message) {
            super(message);
        }
    }

    public static class DuplicateEmailException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public DuplicateEmailException(String message) {
            super(message);
        }
    }

    @Override
    public PageResponseDTO<UserResponseDTO> list(String q, Long statusId, Integer page) {
        int resolvedPage = QuerySupport.resolvePage(page);
        String pattern = QuerySupport.escapeLike(QuerySupport.normalizeSearch(q));
        QuerySupport.requirePositiveFilter(statusId, "status_id", "Status filter");

        long totalItems = userMapper.countActive(pattern, statusId);
        if (totalItems == 0) {
            return PageResponseDTO.of(List.of(), resolvedPage, PAGE_SIZE, 0);
        }

        List<UserResponseDTO> items = userMapper
                .findActive(pattern, statusId, PAGE_SIZE, QuerySupport.offset(resolvedPage, PAGE_SIZE))
                .stream()
                .map(toUserResponse)
                .toList();

        return PageResponseDTO.of(items, resolvedPage, PAGE_SIZE, totalItems);
    }

    @Override
    public UserResponseDTO getById(Long id) {
        UserListRow row = userMapper.findActiveById(id);
        if (row == null) {
            throw new UserNotFoundException(USER_NOT_FOUND);
        }
        return convertToResponse(row);
    }

    @Override
    @Transactional
    public UserResponseDTO create(UserRequestDTO request) {
        String name = QuerySupport.requireText(request.getName(), "name", "Name", 255);
        String email = normalizeEmail(request.getEmail());
        validateStatus(request.getStatusId());

        if (userMapper.countByEmailExcludingId(email, null) > 0) {
            throw new DuplicateEmailException(EMAIL_TAKEN);
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setStatusId(request.getStatusId());

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new DuplicateEmailException(EMAIL_TAKEN);
        }

        return getById(user.getId());
    }

    @Override
    @Transactional
    public UserResponseDTO update(Long id, UserRequestDTO request) {
        User existing = userMapper.findById(id);
        if (existing == null) {
            throw new UserNotFoundException(USER_NOT_FOUND);
        }

        String name = QuerySupport.requireText(request.getName(), "name", "Name", 255);
        String email = normalizeEmail(request.getEmail());
        validateStatus(request.getStatusId());

        if (userMapper.countByEmailExcludingId(email, id) > 0) {
            throw new DuplicateEmailException(EMAIL_TAKEN);
        }

        existing.setName(name);
        existing.setEmail(email);
        existing.setStatusId(request.getStatusId());

        try {
            int rows = userMapper.update(existing);
            if (rows == 0) {
                throw new UserNotFoundException(USER_NOT_FOUND);
            }
        } catch (DuplicateKeyException ex) {
            throw new DuplicateEmailException(EMAIL_TAKEN);
        }

        return getById(id);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        int rows = userMapper.softDelete(id);
        if (rows == 0) {
            throw new UserNotFoundException(USER_NOT_FOUND);
        }
    }

    @Override
    public List<UserOptionResponseDTO> listOptions() {
        Comparator<UserOptionResponseDTO> byNameThenId = Comparator
                .comparing(UserOptionResponseDTO::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(UserOptionResponseDTO::getId);

        return userMapper.findActiveOptions().stream()
                                             .map(user -> new UserOptionResponseDTO(user.getId(), user.getName()))
                                             .sorted(byNameThenId)
                                             .toList();
    }

    private String normalizeEmail(String rawEmail) {
        String email = rawEmail == null ? "" : rawEmail.trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty()) {
            throw new FieldValidationException("email", "Email is required.");
        }
        if (email.length() > 255) {
            throw new FieldValidationException("email", "Email must be at most 255 characters.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new FieldValidationException("email", "Email must be a valid email address.");
        }
        return email;
    }

    private void validateStatus(Long statusId) {
        if (statusId != null && statusMapper.countById(statusId) == 0) {
            throw new FieldValidationException("statusId", "Selected status does not exist.");
        }
    }

    private UserResponseDTO convertToResponse(UserListRow row) {
        StatusResponseDTO status = row.getStatusId() == null
                ? null
                : new StatusResponseDTO(row.getStatusId(), row.getStatusName());
        int blogCount = row.getBlogCount() == null ? 0 : row.getBlogCount();
        return new UserResponseDTO(
                row.getId(),
                row.getName(),
                row.getEmail(),
                status,
                blogCount,
                row.getCreatedAt()
        );
    }
}
