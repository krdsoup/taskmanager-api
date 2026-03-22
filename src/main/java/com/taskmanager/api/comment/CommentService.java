package com.taskmanager.api.comment;

import com.taskmanager.api.common.BaseService;
import com.taskmanager.api.common.TaskManagerException;
import com.taskmanager.api.task.TaskDTO;
import com.taskmanager.api.task.TaskMapper;
import com.taskmanager.api.webhook.WebhookDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService extends BaseService {

    private final CommentMapper commentMapper;
    private final TaskMapper taskMapper;
    private final WebhookDispatcher webhookDispatcher;

    public List<CommentDTO> getCommentsByTaskId(Long taskId) {
        return commentMapper.findByTaskId(taskId);
    }

    public void createComment(Long taskId, CommentDTO comment) {
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Comment content is required.");
        }
        comment.setTaskId(taskId);
        commentMapper.insert(comment);
        log.info("Comment created on task {}", taskId);

        TaskDTO task = taskMapper.findById(taskId);
        if (task != null) {
            webhookDispatcher.dispatch(task.getProjectId(), "COMMENT_ADDED", Map.of(
                    "taskId", taskId, "taskKey", task.getTaskKey(),
                    "commentId", comment.getCommentId(), "content", comment.getContent()));
        }
    }

    public void updateComment(Long commentId, CommentDTO comment) {
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Comment content is required.");
        }
        comment.setCommentId(commentId);
        commentMapper.update(comment);
        log.info("Comment updated: {}", commentId);
    }

    public void deleteComment(Long commentId) {
        commentMapper.delete(commentId);
        log.info("Comment deleted: {}", commentId);
    }
}
