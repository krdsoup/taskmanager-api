package com.taskmanager.api.dashboard;

import com.taskmanager.api.common.BaseService;
import com.taskmanager.api.common.TaskManagerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService extends BaseService {

    private final DashboardMapper dashboardMapper;

    public List<DashboardDTO> getAllProjectSummaries() {
        return dashboardMapper.getAllProjectSummaries();
    }

    public DashboardDTO getProjectSummary(Long projectId) {
        DashboardDTO summary = dashboardMapper.getProjectSummary(projectId);
        if (summary == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Project not found.");
        }
        return summary;
    }
}
