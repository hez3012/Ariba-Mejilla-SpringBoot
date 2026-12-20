package com.pup.taguig.myblog.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pup.taguig.myblog.dto.CommentRequestDTO;
import com.pup.taguig.myblog.dto.CommentResponseDTO;
import com.pup.taguig.myblog.dto.NamedRefResponseDTO;
import com.pup.taguig.myblog.model.Comment;
import com.pup.taguig.myblog.model.CommentRow;
import com.pup.taguig.myblog.repository.BlogMapper;
import com.pup.taguig.myblog.repository.CommentMapper;
import com.pup.taguig.myblog.repository.UserMapper;
import com.pup.taguig.myblog.service.CommentService;
import com.pup.taguig.myblog.service.support.DtoMapper;
import com.pup.taguig.myblog.service.support.QuerySupport;
import com.pup.taguig.myblog.service.support.QuerySupport.FieldValidationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private static final String BLOG_NOT_FOUND = "Blog not found.";
    private static final String COMMENT_NOT_FOUND = "Comment not found.";

    private final CommentMapper commentMapper;
    private final BlogMapper blogMapper;
    private final UserMapper userMapper;

    private final DtoMapper<CommentRow, CommentResponseDTO> toResponse = this::convertToResponse;

    public static class BlogNotFoundException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public BlogNotFoundException(String message) {
            super(message);
        }
    }

    public static class CommentNotFoundException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public CommentNotFoundException(String message) {
            super(message);
        }
    }

    @Override
    public List<CommentResponseDTO> listByBlogId(Long blogId) {
        if (blogMapper.findActiveById(blogId) == null) {
            throw new BlogNotFoundException(BLOG_NOT_FOUND);
        }
        return commentMapper.findByBlogId(blogId).stream()
                                                 .map(toResponse)
                                                 .toList();
    }

    @Override
    @Transactional
    public CommentResponseDTO create(Long blogId, CommentRequestDTO request) {
        if (blogMapper.findActiveById(blogId) == null) {
            throw new BlogNotFoundException(BLOG_NOT_FOUND);
        }
        if (request.getUserId() == null || userMapper.countActiveById(request.getUserId()) == 0) {
            throw new FieldValidationException("userId", "Selected commenter is not available.");
        }
        String body = QuerySupport.requireText(request.getBody(), "body", "Comment", 1000);

        Comment comment = new Comment();
        comment.setBlogId(blogId);
        comment.setUserId(request.getUserId());
        comment.setBody(body);
        commentMapper.insert(comment);

        CommentRow row = commentMapper.findById(comment.getId());
        if (row == null) {
            throw new CommentNotFoundException(COMMENT_NOT_FOUND);
        }
        return convertToResponse(row);
    }

    @Override
    @Transactional
    public void delete(Long commentId) {
        int rows = commentMapper.deleteById(commentId);
        if (rows == 0) {
            throw new CommentNotFoundException(COMMENT_NOT_FOUND);
        }
    }

    private CommentResponseDTO convertToResponse(CommentRow row) {
        return new CommentResponseDTO(
                row.getId(),
                row.getBlogId(),
                new NamedRefResponseDTO(row.getUserId(), row.getUserName()),
                row.getBody(),
                row.getCreatedAt()
        );
    }
}
