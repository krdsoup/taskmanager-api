package com.taskmanager.api.checklist;

import com.taskmanager.api.common.BaseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ChecklistDTO extends BaseDTO {

    private Long itemId;
    private Long taskId;
    private String content;
    private String checked;
    private Integer sortOrder;
    private Long createdBy;
    private String createdByName;
}
