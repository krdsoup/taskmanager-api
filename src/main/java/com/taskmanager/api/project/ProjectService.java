package com.taskmanager.api.project;

import com.taskmanager.api.common.BaseService;
import com.taskmanager.api.common.TaskManagerException;
import com.taskmanager.api.notification.NotificationService;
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
public class ProjectService extends BaseService {

    private final ProjectMapper projectMapper;
    private final NotificationService notificationService;
    private final WebhookDispatcher webhookDispatcher;

    public List<ProjectDTO> getAllProjects() {
        return projectMapper.findAll();
    }

    public ProjectDTO getProjectById(Long projectId) {
        ProjectDTO project = projectMapper.findById(projectId);
        if (project == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Project not found.");
        }
        return project;
    }

    public void createProject(ProjectDTO project) {
        if (project.getProjectName() == null || project.getProjectName().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Project name is required.");
        }
        if (project.getProjectKey() == null || project.getProjectKey().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Project key is required.");
        }
        project.setUseYn("Y");
        projectMapper.insert(project);
        log.info("Project created: {} ({})", project.getProjectName(), project.getProjectKey());
    }

    public void updateProject(Long projectId, ProjectDTO project) {
        ProjectDTO existing = projectMapper.findById(projectId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Project not found.");
        }
        project.setProjectId(projectId);
        if (project.getOwnerId() == null) {
            project.setOwnerId(existing.getOwnerId());
        }
        projectMapper.update(project);
        log.info("Project updated: {}", projectId);
    }

    public void deleteProject(Long projectId) {
        ProjectDTO existing = projectMapper.findById(projectId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Project not found.");
        }
        projectMapper.delete(projectId);
        log.info("Project deleted: {}", projectId);
    }

    public List<ProjectMemberDTO> getProjectMembers(Long projectId) {
        return projectMapper.findMembersByProjectId(projectId);
    }

    public void addMember(ProjectMemberDTO member) {
        ProjectDTO project = projectMapper.findById(member.getProjectId());
        if (project == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Project not found.");
        }
        if (member.getRole() == null || member.getRole().isBlank()) {
            member.setRole("MEMBER");
        }
        projectMapper.insertMember(member);
        log.info("Member added to project {}: userId={}", member.getProjectId(), member.getUserId());
        webhookDispatcher.dispatch(member.getProjectId(), "MEMBER_ADDED", Map.of(
                "userId", member.getUserId(), "role", member.getRole()));

        // 추가된 사용자에게 알림 발송
        notificationService.createNotification(
                member.getUserId(),
                "PROJECT_INVITE",
                project.getProjectName() + " 프로젝트에 추가되었습니다",
                project.getProjectName() + " 프로젝트의 멤버로 초대되었습니다.",
                project.getProjectId()
        );
    }

    public void removeMember(Long projectId, Long memberId) {
        projectMapper.deleteMember(memberId);
        log.info("Member removed: {}", memberId);
        webhookDispatcher.dispatch(projectId, "MEMBER_REMOVED", Map.of("memberId", memberId));
    }
}
