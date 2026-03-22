package com.taskmanager.api.dashboard;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController extends BaseController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DashboardDTO>>> getAllSummaries() {
        List<DashboardDTO> summaries = dashboardService.getAllProjectSummaries();
        return success(summaries);
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ApiResponse<DashboardDTO>> getProjectSummary(@PathVariable("projectId") Long projectId) {
        DashboardDTO summary = dashboardService.getProjectSummary(projectId);
        return success(summary);
    }
}
