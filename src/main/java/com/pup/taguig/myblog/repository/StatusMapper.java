package com.pup.taguig.myblog.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.pup.taguig.myblog.model.Status;

@Mapper
public interface StatusMapper {

    List<Status> findAll();

    int countById(@Param("id") Long id);
}
