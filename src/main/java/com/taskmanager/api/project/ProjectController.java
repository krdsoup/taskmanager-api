package com.taskmanager.api.project;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController extends BaseController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectDTO>>> getAllProjects() {
        List<ProjectDTO> projects = projectService.getAllProjects();
        return success(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectDTO>> getProjectById(@PathVariable("id") Long id) {
        ProjectDTO project = projectService.getProjectById(id);
        return success(project);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDTO>> createProject(@RequestBody ProjectDTO project) {
        project.setOwnerId(getCurrentUserId());
        projectService.createProject(project);
        return success("Project created.", project);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateProject(@PathVariable("id") Long id,
                                                            @RequestBody ProjectDTO project) {
        projectService.updateProject(id, project);
        return success("Project updated.", null);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable("id") Long id) {
        projectService.deleteProject(id);
        return success("Project deleted.", null);
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<ApiResponse<List<ProjectMemberDTO>>> getMembers(@PathVariable("id") Long id) {
        List<ProjectMemberDTO> members = projectService.getProjectMembers(id);
        return success(members);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse<Void>> addMember(@PathVariable("id") Long id,
                                                        @RequestBody ProjectMemberDTO member) {
        member.setProjectId(id);
        projectService.addMember(member);
        return success("Member added.", null);
    }

    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<ApiResponse<Void>> removeMember(@PathVariable("id") Long id,
                                                           @PathVariable("memberId") Long memberId) {
        projectService.removeMember(id, memberId);
        return success("Member removed.", null);
    }
}
