package com.taskmanager.api.project;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProjectMapper {

    List<ProjectDTO> findAll();

    ProjectDTO findById(@Param("projectId") Long projectId);

    void insert(ProjectDTO project);

    void update(ProjectDTO project);

    void delete(@Param("projectId") Long projectId);

    List<ProjectMemberDTO> findMembersByProjectId(@Param("projectId") Long projectId);

    void insertMember(ProjectMemberDTO member);

    void deleteMember(@Param("memberId") Long memberId);
}
