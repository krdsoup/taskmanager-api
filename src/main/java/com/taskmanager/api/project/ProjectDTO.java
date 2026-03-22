package com.taskmanager.api.project;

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
public class ProjectDTO extends BaseDTO {

    private Long projectId;
    private String projectKey;
    private String projectName;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String useYn;
}
