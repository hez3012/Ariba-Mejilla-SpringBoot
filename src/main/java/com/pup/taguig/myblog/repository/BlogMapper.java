package com.pup.taguig.myblog.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.pup.taguig.myblog.model.Blog;
import com.pup.taguig.myblog.model.BlogDetailRow;
import com.pup.taguig.myblog.model.BlogListRow;
import com.pup.taguig.myblog.model.TrashBlogRow;

@Mapper
public interface BlogMapper {

    long countActive(@Param("q") String q,
                     @Param("authorId") Long authorId,
                     @Param("categoryId") Long categoryId,
                     @Param("tagId") Long tagId);

    List<BlogListRow> findActive(@Param("q") String q,
                                 @Param("authorId") Long authorId,
                                 @Param("categoryId") Long categoryId,
                                 @Param("tagId") Long tagId,
                                 @Param("limit") int limit,
                                 @Param("offset") long offset);

    BlogDetailRow findActiveDetailById(@Param("id") Long id);

    Blog findActiveById(@Param("id") Long id);

    int insert(Blog blog);

    int update(Blog blog);

    int softDelete(@Param("id") Long id);

    int restore(@Param("id") Long id);

    int deletePermanently(@Param("id") Long id);

    int deleteBlogTags(@Param("blogId") Long blogId);

    int insertBlogTags(@Param("blogId") Long blogId, @Param("tagIds") List<Long> tagIds);

    List<TrashBlogRow> findDeleted();
}
