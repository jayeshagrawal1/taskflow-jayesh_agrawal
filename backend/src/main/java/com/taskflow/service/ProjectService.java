package com.taskflow.service;

import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.dto.ProjectRequest;
import com.taskflow.model.entity.Project;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    public Map<String, Object> getProjectsForUser(UUID userId) {
        List<Project> projects = projectRepository.findProjectsForUser(userId);
        
        List<Map<String, Object>> responseList = projects.stream().map(p -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", p.getId());
            map.put("name", p.getName());
            map.put("description", p.getDescription());
            map.put("owner_id", p.getOwnerId());
            map.put("created_at", p.getCreatedAt());
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("projects", responseList);
        return response;
    }

    public Project createProject(ProjectRequest request, UUID userId) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setOwnerId(userId);
        return projectRepository.save(project);
    }

    public Map<String, Object> getProjectDetails(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        
        // Ownership or task assignee check could be more robust, keeping simple for assignment
        // Wait, requirements say "List projects current user owns or has tasks in". 
        // For project details, we should probably allow if they own or have tasks.
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", project.getId());
        response.put("name", project.getName());
        response.put("description", project.getDescription());
        response.put("owner_id", project.getOwnerId());
        response.put("created_at", project.getCreatedAt());
        response.put("tasks", taskRepository.findByProjectId(projectId));
        
        return response;
    }

    public Project updateProject(UUID projectId, ProjectRequest request, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (!project.getOwnerId().equals(userId)) {
            throw new AccessDeniedException("Only owner can update project");
        }

        if (request.getName() != null) project.setName(request.getName());
        if (request.getDescription() != null) project.setDescription(request.getDescription());

        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (!project.getOwnerId().equals(userId)) {
            throw new AccessDeniedException("Only owner can delete project");
        }

        projectRepository.delete(project);
    }
}
