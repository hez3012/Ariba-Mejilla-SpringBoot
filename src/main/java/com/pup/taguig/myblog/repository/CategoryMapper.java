package com.pup.taguig.myblog.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.pup.taguig.myblog.model.Category;

@Mapper
public interface CategoryMapper {

    List<Category> findAll();

    int countById(@Param("id") Long id);
}
