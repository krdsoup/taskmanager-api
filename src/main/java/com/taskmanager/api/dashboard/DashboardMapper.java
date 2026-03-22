package com.taskmanager.api.dashboard;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DashboardMapper {

    DashboardDTO getProjectSummary(@Param("projectId") Long projectId);

    List<DashboardDTO> getAllProjectSummaries();
}
