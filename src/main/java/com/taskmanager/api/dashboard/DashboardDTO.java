package com.taskmanager.api.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long projectId;
    private String projectName;
    private Integer todoCount;
    private Integer inProgressCount;
    private Integer inReviewCount;
    private Integer doneCount;
    private Integer totalCount;
}
