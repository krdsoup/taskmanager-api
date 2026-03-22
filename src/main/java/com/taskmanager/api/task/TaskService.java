package com.taskmanager.api.task;

import com.taskmanager.api.common.BaseService;
import com.taskmanager.api.common.TaskManagerException;
import com.taskmanager.api.project.ProjectDTO;
import com.taskmanager.api.project.ProjectMapper;
import com.taskmanager.api.webhook.WebhookDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService extends BaseService {

    private final TaskMapper taskMapper;
    private final ProjectMapper projectMapper;
    private final WebhookDispatcher webhookDispatcher;

    public List<TaskDTO> getTasksByProjectId(Long projectId) {
        return taskMapper.findByProjectId(projectId);
    }

    public TaskDTO getTaskById(Long taskId) {
        TaskDTO task = taskMapper.findById(taskId);
        if (task == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Task not found.");
        }
        return task;
    }

    @Transactional
    public void createTask(Long projectId, TaskDTO task) {
        ProjectDTO project = projectMapper.findById(projectId);
        if (project == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Project not found.");
        }
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Task title is required.");
        }

        // Generate task key from project key + sequence
        Integer nextSeq = taskMapper.getNextSequence(projectId);
        if (nextSeq == null) {
            nextSeq = 1;
        }
        task.setProjectId(projectId);
        task.setTaskKey(project.getProjectKey() + "-" + nextSeq);

        if (task.getStatus() == null) {
            task.setStatus("TODO");
        }
        if (task.getPriority() == null) {
            task.setPriority("MEDIUM");
        }
        if (task.getTaskType() == null) {
            task.setTaskType("TASK");
        }
        if (task.getSortOrder() == null) {
            task.setSortOrder(nextSeq);
        }

        taskMapper.insert(task);
        log.info("Task created: {} in project {}", task.getTaskKey(), projectId);
        webhookDispatcher.dispatch(projectId, "TASK_CREATED", Map.of(
                "taskId", task.getTaskId(), "taskKey", task.getTaskKey(), "title", task.getTitle()));
    }

    public void updateTask(Long taskId, TaskDTO task) {
        TaskDTO existing = taskMapper.findById(taskId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Task not found.");
        }
        task.setTaskId(taskId);
        task.setProjectId(existing.getProjectId());
        task.setTaskKey(existing.getTaskKey());
        taskMapper.update(task);
        log.info("Task updated: {}", taskId);
        webhookDispatcher.dispatch(task.getProjectId(), "TASK_UPDATED", Map.of(
                "taskId", taskId, "taskKey", task.getTaskKey(), "title", task.getTitle() != null ? task.getTitle() : ""));
    }

    public void deleteTask(Long taskId) {
        TaskDTO existing = taskMapper.findById(taskId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Task not found.");
        }
        taskMapper.delete(taskId);
        log.info("Task deleted: {}", taskId);
        webhookDispatcher.dispatch(existing.getProjectId(), "TASK_DELETED", Map.of(
                "taskId", taskId, "taskKey", existing.getTaskKey(), "title", existing.getTitle()));
    }

    public void updateStatus(Long taskId, String status) {
        if (status == null || status.isBlank()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Status is required.");
        }
        TaskDTO existing = taskMapper.findById(taskId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Task not found.");
        }
        taskMapper.updateStatus(taskId, status);
        log.info("Task {} status changed to {}", taskId, status);
        webhookDispatcher.dispatch(existing.getProjectId(), "TASK_STATUS_CHANGED", Map.of(
                "taskId", taskId, "taskKey", existing.getTaskKey(),
                "oldStatus", existing.getStatus(), "newStatus", status));
    }

    @Transactional
    public void reorderTasks(List<TaskDTO> tasks) {
        for (TaskDTO task : tasks) {
            if (task.getTaskId() != null && task.getSortOrder() != null) {
                taskMapper.updateSortOrder(task.getTaskId(), task.getSortOrder());
                if (task.getStatus() != null) {
                    taskMapper.updateStatus(task.getTaskId(), task.getStatus());
                }
            }
        }
        log.info("Tasks reordered: {} tasks", tasks.size());
    }
}
