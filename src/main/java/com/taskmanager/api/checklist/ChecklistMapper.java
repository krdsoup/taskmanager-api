package com.taskmanager.api.checklist;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChecklistMapper {

    List<ChecklistDTO> findByTaskId(@Param("taskId") Long taskId);

    void insert(ChecklistDTO item);

    void update(ChecklistDTO item);

    void updateChecked(@Param("itemId") Long itemId, @Param("checked") String checked);

    void delete(@Param("itemId") Long itemId);

    void deleteByTaskId(@Param("taskId") Long taskId);

    int getMaxSortOrder(@Param("taskId") Long taskId);
}
