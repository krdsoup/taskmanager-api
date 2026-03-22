package com.taskmanager.api.checklist;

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
public class ChecklistService extends BaseService {

    private final ChecklistMapper checklistMapper;

    public List<ChecklistDTO> getChecklistByTaskId(Long taskId) {
        return checklistMapper.findByTaskId(taskId);
    }

    public ChecklistDTO createItem(Long taskId, ChecklistDTO item) {
        if (item.getContent() == null || item.getContent().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Checklist content is required.");
        }
        item.setTaskId(taskId);
        if (item.getChecked() == null) {
            item.setChecked("N");
        }
        int maxOrder = checklistMapper.getMaxSortOrder(taskId);
        item.setSortOrder(maxOrder + 1);
        checklistMapper.insert(item);
        log.info("Checklist item created on task {}: {}", taskId, item.getItemId());

        List<ChecklistDTO> items = checklistMapper.findByTaskId(taskId);
        return items.stream()
                .filter(i -> i.getItemId().equals(item.getItemId()))
                .findFirst()
                .orElse(item);
    }

    public ChecklistDTO updateItem(Long itemId, ChecklistDTO item) {
        if (item.getContent() == null || item.getContent().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Checklist content is required.");
        }
        item.setItemId(itemId);
        checklistMapper.update(item);
        log.info("Checklist item updated: {}", itemId);
        return item;
    }

    public void toggleChecked(Long itemId, String checked) {
        String value = "Y".equals(checked) ? "Y" : "N";
        checklistMapper.updateChecked(itemId, value);
        log.info("Checklist item {} checked: {}", itemId, value);
    }

    public void deleteItem(Long itemId) {
        checklistMapper.delete(itemId);
        log.info("Checklist item deleted: {}", itemId);
    }
}
