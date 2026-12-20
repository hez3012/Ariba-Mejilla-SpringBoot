package com.pup.taguig.myblog.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.pup.taguig.myblog.model.User;
import com.pup.taguig.myblog.model.UserListRow;

@Mapper
public interface UserMapper {

    long countActive(@Param("q") String q, @Param("statusId") Long statusId);

    List<UserListRow> findActive(@Param("q") String q,
                                 @Param("statusId") Long statusId,
                                 @Param("limit") int limit,
                                 @Param("offset") long offset);

    UserListRow findActiveById(@Param("id") Long id);

    User findById(@Param("id") Long id);

    int countActiveById(@Param("id") Long id);

    int countByEmailExcludingId(@Param("email") String email, @Param("excludeId") Long excludeId);

    int insert(User user);

    int update(User user);

    int softDelete(@Param("id") Long id);

    int restore(@Param("id") Long id);

    int deletePermanently(@Param("id") Long id);

    List<User> findActiveOptions();

    List<User> findDeleted();
}
