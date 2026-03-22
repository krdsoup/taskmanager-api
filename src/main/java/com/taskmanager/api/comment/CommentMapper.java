package com.taskmanager.api.comment;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    List<CommentDTO> findByTaskId(@Param("taskId") Long taskId);

    void insert(CommentDTO comment);

    void update(CommentDTO comment);

    void delete(@Param("commentId") Long commentId);
}
