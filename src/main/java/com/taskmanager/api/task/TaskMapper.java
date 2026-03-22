package com.taskmanager.api.task;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TaskMapper {

    List<TaskDTO> findByProjectId(@Param("projectId") Long projectId);

    TaskDTO findById(@Param("taskId") Long taskId);

    void insert(TaskDTO task);

    void update(TaskDTO task);

    void delete(@Param("taskId") Long taskId);

    void updateStatus(@Param("taskId") Long taskId, @Param("status") String status);

    void updateSortOrder(@Param("taskId") Long taskId, @Param("sortOrder") Integer sortOrder);

    Integer getNextSequence(@Param("projectId") Long projectId);

    void incrementSequence(@Param("projectId") Long projectId);
}
