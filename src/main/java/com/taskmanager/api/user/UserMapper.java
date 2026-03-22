package com.taskmanager.api.user;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    UserDTO findByLoginId(@Param("loginId") String loginId);

    UserDTO findById(@Param("userId") Long userId);

    void insertUser(UserDTO user);

    List<UserDTO> findAll();

    List<UserDTO> searchUsers(@Param("keyword") String keyword);

    List<UserDTO> searchUsersExcludingProject(@Param("keyword") String keyword,
                                              @Param("projectId") Long projectId);
}
