package com.pup.taguig.myblog.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pup.taguig.myblog.dto.BlogDetailResponseDTO;
import com.pup.taguig.myblog.dto.NamedRefResponseDTO;
import com.pup.taguig.myblog.dto.TrashBlogResponseDTO;
import com.pup.taguig.myblog.dto.TrashUserResponseDTO;
import com.pup.taguig.myblog.dto.UserResponseDTO;
import com.pup.taguig.myblog.repository.BlogMapper;
import com.pup.taguig.myblog.repository.UserMapper;
import com.pup.taguig.myblog.service.BlogService;
import com.pup.taguig.myblog.service.TrashService;
import com.pup.taguig.myblog.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrashServiceImpl implements TrashService {

    private static final String USER_NOT_IN_TRASH = "User not found in Trash.";
    private static final String BLOG_NOT_IN_TRASH = "Blog not found in Trash.";

    private final UserMapper userMapper;
    private final BlogMapper blogMapper;
    private final UserService userService;
    private final BlogService blogService;

    public static class TrashItemNotFoundException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TrashItemNotFoundException(String message) {
            super(message);
        }
    }

    @Override
    public List<TrashUserResponseDTO> listTrashUsers() {
        return userMapper.findDeleted().stream()
                                       .map(user -> new TrashUserResponseDTO(user.getId(), user.getName(), user.getDeletedAt()))
                                       .toList();
    }

    @Override
    public List<TrashBlogResponseDTO> listTrashBlogs() {
        return blogMapper.findDeleted().stream()
                                       .map(row -> new TrashBlogResponseDTO(
                                               row.getId(),
                                               row.getTitle(),
                                               new NamedRefResponseDTO(row.getAuthorId(), row.getAuthorName()),
                                               row.getDeletedAt()))
                                       .toList();
    }

    @Override
    @Transactional
    public UserResponseDTO restoreUser(Long id) {
        int rows = userMapper.restore(id);
        if (rows == 0) {
            throw new TrashItemNotFoundException(USER_NOT_IN_TRASH);
        }
        return userService.getById(id);
    }

    @Override
    @Transactional
    public BlogDetailResponseDTO restoreBlog(Long id) {
        int rows = blogMapper.restore(id);
        if (rows == 0) {
            throw new TrashItemNotFoundException(BLOG_NOT_IN_TRASH);
        }
        return blogService.getById(id);
    }

    @Override
    @Transactional
    public void deleteUserPermanently(Long id) {
        int rows = userMapper.deletePermanently(id);
        if (rows == 0) {
            throw new TrashItemNotFoundException(USER_NOT_IN_TRASH);
        }
    }

    @Override
    @Transactional
    public void deleteBlogPermanently(Long id) {
        int rows = blogMapper.deletePermanently(id);
        if (rows == 0) {
            throw new TrashItemNotFoundException(BLOG_NOT_IN_TRASH);
        }
    }
}
