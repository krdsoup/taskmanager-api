package com.taskmanager.api.task;

import com.taskmanager.api.common.BaseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TaskDTO extends BaseDTO {

    private Long taskId;
    private Long projectId;
    private String taskKey;
    private String title;
    private String description;
    private String taskType;
    private String status;
    private String priority;
    private Long assigneeId;
    private String assigneeName;
    private Long reporterId;
    private String reporterName;
    private LocalDate dueDate;
    private Integer sortOrder;
    private Integer checklistTotal;
    private Integer checklistChecked;
}
