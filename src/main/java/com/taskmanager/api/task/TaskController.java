package com.taskmanager.api.task;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
@RequiredArgsConstructor
public class TaskController extends BaseController {

    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasksByProject(@PathVariable("projectId") Long projectId) {
        List<TaskDTO> tasks = taskService.getTasksByProjectId(projectId);
        return success(tasks);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskDTO>> getTask(@PathVariable("projectId") Long projectId,
                                                         @PathVariable("taskId") Long taskId) {
        TaskDTO task = taskService.getTaskById(taskId);
        return success(task);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TaskDTO>> createTask(@PathVariable("projectId") Long projectId,
                                                            @RequestBody TaskDTO task) {
        task.setReporterId(getCurrentUserId());
        taskService.createTask(projectId, task);
        TaskDTO created = taskService.getTaskById(task.getTaskId());
        return success("Task created.", created);
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskDTO>> updateTask(@PathVariable("projectId") Long projectId,
                                                            @PathVariable("taskId") Long taskId,
                                                            @RequestBody TaskDTO task) {
        taskService.updateTask(taskId, task);
        TaskDTO updated = taskService.getTaskById(taskId);
        return success("Task updated.", updated);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable("projectId") Long projectId,
                                                         @PathVariable("taskId") Long taskId) {
        taskService.deleteTask(taskId);
        return success("Task deleted.", null);
    }

    @PutMapping("/{taskId}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(@PathVariable("projectId") Long projectId,
                                                           @PathVariable("taskId") Long taskId,
                                                           @RequestBody Map<String, String> request) {
        String status = request.get("status");
        taskService.updateStatus(taskId, status);
        return success("Status updated.", null);
    }

    @PutMapping("/reorder")
    public ResponseEntity<ApiResponse<Void>> reorderTasks(@PathVariable("projectId") Long projectId,
                                                           @RequestBody List<TaskDTO> tasks) {
        taskService.reorderTasks(tasks);
        return success("Tasks reordered.", null);
    }
}
