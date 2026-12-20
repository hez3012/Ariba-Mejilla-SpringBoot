package com.pup.taguig.myblog.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.pup.taguig.myblog.model.Tag;

@Mapper
public interface TagMapper {

    List<Tag> findAll();

    List<Tag> findByBlogId(@Param("blogId") Long blogId);

    int countByIds(@Param("ids") List<Long> ids);
}
