package com.taskmanager.api.project;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long memberId;
    private Long projectId;
    private Long userId;
    private String userName;
    private String role;
}
