package com.pup.taguig.myblog.service.impl;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pup.taguig.myblog.dto.BlogDetailResponseDTO;
import com.pup.taguig.myblog.dto.BlogRequestDTO;
import com.pup.taguig.myblog.dto.BlogSummaryResponseDTO;
import com.pup.taguig.myblog.dto.CategoryResponseDTO;
import com.pup.taguig.myblog.dto.NamedRefResponseDTO;
import com.pup.taguig.myblog.dto.PageResponseDTO;
import com.pup.taguig.myblog.dto.TagResponseDTO;
import com.pup.taguig.myblog.model.Blog;
import com.pup.taguig.myblog.model.BlogDetailRow;
import com.pup.taguig.myblog.model.BlogListRow;
import com.pup.taguig.myblog.model.Tag;
import com.pup.taguig.myblog.repository.BlogMapper;
import com.pup.taguig.myblog.repository.CategoryMapper;
import com.pup.taguig.myblog.repository.TagMapper;
import com.pup.taguig.myblog.repository.UserMapper;
import com.pup.taguig.myblog.service.BlogService;
import com.pup.taguig.myblog.service.HtmlSanitizer;
import com.pup.taguig.myblog.service.support.DtoMapper;
import com.pup.taguig.myblog.service.support.QuerySupport;
import com.pup.taguig.myblog.service.support.QuerySupport.FieldValidationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BlogServiceImpl implements BlogService {

    private static final int PAGE_SIZE = 9;
    private static final int MAX_BODY_LENGTH = 200000;
    private static final String BLOG_NOT_FOUND = "Blog not found.";

    private final BlogMapper blogMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final HtmlSanitizer htmlSanitizer;

    private final DtoMapper<BlogListRow, BlogSummaryResponseDTO> toSummary = this::convertToSummary;

    public static class BlogNotFoundException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public BlogNotFoundException(String message) {
            super(message);
        }
    }

    @Override
    public PageResponseDTO<BlogSummaryResponseDTO> list(String q, Long authorId, Long categoryId, Long tagId, Integer page) {
        int resolvedPage = QuerySupport.resolvePage(page);
        String pattern = QuerySupport.escapeLike(QuerySupport.normalizeSearch(q));
        QuerySupport.requirePositiveFilter(authorId, "author_id", "Author filter");
        QuerySupport.requirePositiveFilter(categoryId, "category_id", "Category filter");
        QuerySupport.requirePositiveFilter(tagId, "tag_id", "Tag filter");

        long totalItems = blogMapper.countActive(pattern, authorId, categoryId, tagId);
        if (totalItems == 0) {
            return PageResponseDTO.of(List.of(), resolvedPage, PAGE_SIZE, 0);
        }

        List<BlogSummaryResponseDTO> items = blogMapper
                .findActive(pattern, authorId, categoryId, tagId, PAGE_SIZE, QuerySupport.offset(resolvedPage, PAGE_SIZE))
                .stream()
                .map(toSummary)
                .toList();

        return PageResponseDTO.of(items, resolvedPage, PAGE_SIZE, totalItems);
    }

    @Override
    public BlogDetailResponseDTO getById(Long id) {
        BlogDetailRow row = blogMapper.findActiveDetailById(id);
        if (row == null) {
            throw new BlogNotFoundException(BLOG_NOT_FOUND);
        }
        List<Tag> tags = tagMapper.findByBlogId(id);
        return convertToDetail(row, tags);
    }

    @Override
    @Transactional
    public BlogDetailResponseDTO create(BlogRequestDTO request) {
        Blog blog = new Blog();
        blog.setUserId(requireActiveAuthor(request.getUserId()));
        blog.setCategoryId(requireExistingCategory(request.getCategoryId()));
        blog.setTitle(QuerySupport.requireText(request.getTitle(), "title", "Title", 255));
        blog.setDescription(QuerySupport.optionalText(request.getDescription(), "description", "Description", 255));
        blog.setBody(sanitizeBody(request.getBody()));
        List<Long> tagIds = normalizeTagIds(request.getTagIds());

        blogMapper.insert(blog);
        if (!tagIds.isEmpty()) {
            blogMapper.insertBlogTags(blog.getId(), tagIds);
        }

        return getById(blog.getId());
    }

    @Override
    @Transactional
    public BlogDetailResponseDTO update(Long id, BlogRequestDTO request) {
        Blog existing = blogMapper.findActiveById(id);
        if (existing == null) {
            throw new BlogNotFoundException(BLOG_NOT_FOUND);
        }

        existing.setUserId(requireActiveAuthor(request.getUserId()));
        existing.setCategoryId(requireExistingCategory(request.getCategoryId()));
        existing.setTitle(QuerySupport.requireText(request.getTitle(), "title", "Title", 255));
        existing.setDescription(QuerySupport.optionalText(request.getDescription(), "description", "Description", 255));
        existing.setBody(sanitizeBody(request.getBody()));
        List<Long> tagIds = normalizeTagIds(request.getTagIds());

        int rows = blogMapper.update(existing);
        if (rows == 0) {
            throw new BlogNotFoundException(BLOG_NOT_FOUND);
        }

        blogMapper.deleteBlogTags(id);
        if (!tagIds.isEmpty()) {
            blogMapper.insertBlogTags(id, tagIds);
        }

        return getById(id);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        int rows = blogMapper.softDelete(id);
        if (rows == 0) {
            throw new BlogNotFoundException(BLOG_NOT_FOUND);
        }
    }

    private Long requireActiveAuthor(Long userId) {
        if (userId == null || userMapper.countActiveById(userId) == 0) {
            throw new FieldValidationException("userId", "Selected author is not available.");
        }
        return userId;
    }

    private Long requireExistingCategory(Long categoryId) {
        if (categoryId != null && categoryMapper.countById(categoryId) == 0) {
            throw new FieldValidationException("categoryId", "Selected category does not exist.");
        }
        return categoryId;
    }

    private List<Long> normalizeTagIds(List<Long> rawTagIds) {
        if (rawTagIds == null || rawTagIds.isEmpty()) {
            return List.of();
        }
        boolean hasInvalidId = rawTagIds.stream().anyMatch(tagId -> tagId == null || tagId < 1);
        if (hasInvalidId) {
            throw new FieldValidationException("tagIds", "One or more selected tags do not exist.");
        }
        List<Long> tagIds = rawTagIds.stream().distinct().sorted().toList();
        if (tagMapper.countByIds(tagIds) != tagIds.size()) {
            throw new FieldValidationException("tagIds", "One or more selected tags do not exist.");
        }
        return tagIds;
    }

    private String sanitizeBody(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            throw new FieldValidationException("body", "Body is required.");
        }
        if (rawBody.length() > MAX_BODY_LENGTH) {
            throw new FieldValidationException("body", "Body must be at most 200,000 characters.");
        }
        String cleaned = htmlSanitizer.sanitize(rawBody);
        if (!htmlSanitizer.hasText(cleaned)) {
            throw new FieldValidationException("body", "Body is required.");
        }
        return cleaned;
    }

    private BlogSummaryResponseDTO convertToSummary(BlogListRow row) {
        CategoryResponseDTO category = row.getCategoryId() == null
                ? null
                : new CategoryResponseDTO(row.getCategoryId(), row.getCategoryName());
        return new BlogSummaryResponseDTO(
                row.getId(),
                row.getTitle(),
                row.getDescription(),
                category,
                new NamedRefResponseDTO(row.getAuthorId(), row.getAuthorName()),
                row.getCreatedAt()
        );
    }

    private BlogDetailResponseDTO convertToDetail(BlogDetailRow row, List<Tag> tags) {
        CategoryResponseDTO category = row.getCategoryId() == null
                ? null
                : new CategoryResponseDTO(row.getCategoryId(), row.getCategoryName());
        Comparator<Tag> byNameThenId = Comparator
                .comparing(Tag::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Tag::getId);
        List<TagResponseDTO> tagResponses = tags.stream()
                                                .sorted(byNameThenId)
                                                .map(tag -> new TagResponseDTO(tag.getId(), tag.getName()))
                                                .toList();
        return new BlogDetailResponseDTO(
                row.getId(),
                row.getTitle(),
                row.getDescription(),
                row.getBody(),
                category,
                new NamedRefResponseDTO(row.getUserId(), row.getAuthorName()),
                tagResponses,
                row.getCreatedAt()
        );
    }
}
