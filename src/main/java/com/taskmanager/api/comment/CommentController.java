package com.taskmanager.api.comment;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class CommentController extends BaseController {

    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentDTO>>> getComments(@PathVariable("taskId") Long taskId) {
        List<CommentDTO> comments = commentService.getCommentsByTaskId(taskId);
        return success(comments);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createComment(@PathVariable("taskId") Long taskId,
                                                            @RequestBody CommentDTO comment) {
        comment.setUserId(getCurrentUserId());
        commentService.createComment(taskId, comment);
        return success("Comment created.", null);
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>> updateComment(@PathVariable("taskId") Long taskId,
                                                            @PathVariable("commentId") Long commentId,
                                                            @RequestBody CommentDTO comment) {
        commentService.updateComment(commentId, comment);
        return success("Comment updated.", null);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable("taskId") Long taskId,
                                                            @PathVariable("commentId") Long commentId) {
        commentService.deleteComment(commentId);
        return success("Comment deleted.", null);
    }
}
