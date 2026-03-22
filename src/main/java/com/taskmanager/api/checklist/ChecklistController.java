package com.taskmanager.api.checklist;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/checklist")
@RequiredArgsConstructor
public class ChecklistController extends BaseController {

    private final ChecklistService checklistService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChecklistDTO>>> getChecklist(@PathVariable("taskId") Long taskId) {
        List<ChecklistDTO> items = checklistService.getChecklistByTaskId(taskId);
        return success(items);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChecklistDTO>> createItem(@PathVariable("taskId") Long taskId,
                                                                  @RequestBody ChecklistDTO item) {
        item.setCreatedBy(getCurrentUserId());
        ChecklistDTO created = checklistService.createItem(taskId, item);
        return success(created);
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<ApiResponse<ChecklistDTO>> updateItem(@PathVariable("taskId") Long taskId,
                                                                  @PathVariable("itemId") Long itemId,
                                                                  @RequestBody ChecklistDTO item) {
        ChecklistDTO updated = checklistService.updateItem(itemId, item);
        return success(updated);
    }

    @PatchMapping("/{itemId}/checked")
    public ResponseEntity<ApiResponse<Void>> toggleChecked(@PathVariable("taskId") Long taskId,
                                                            @PathVariable("itemId") Long itemId,
                                                            @RequestBody ChecklistDTO item) {
        checklistService.toggleChecked(itemId, item.getChecked());
        return success("Checked updated.", null);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(@PathVariable("taskId") Long taskId,
                                                         @PathVariable("itemId") Long itemId) {
        checklistService.deleteItem(itemId);
        return success("Checklist item deleted.", null);
    }
}
