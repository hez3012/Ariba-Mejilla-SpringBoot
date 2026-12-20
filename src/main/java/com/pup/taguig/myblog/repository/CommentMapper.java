package com.pup.taguig.myblog.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.pup.taguig.myblog.model.Comment;
import com.pup.taguig.myblog.model.CommentRow;

@Mapper
public interface CommentMapper {

    List<CommentRow> findByBlogId(@Param("blogId") Long blogId);

    CommentRow findById(@Param("id") Long id);

    int insert(Comment comment);

    int deleteById(@Param("id") Long id);
}
