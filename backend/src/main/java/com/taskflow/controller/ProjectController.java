package com.taskflow.controller;

import com.taskflow.model.dto.ProjectRequest;
import com.taskflow.model.dto.TaskRequest;
import com.taskflow.model.entity.Project;
import com.taskflow.model.entity.Task;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserRepository userRepository;
    
    private UUID getUserId(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername()).orElseThrow().getId();
    }

    @GetMapping
    public ResponseEntity<?> getProjects(Authentication authentication) {
        UUID userId = getUserId(authentication);
        return ResponseEntity.ok(projectService.getProjectsForUser(userId));
    }

    @PostMapping
    public ResponseEntity<?> createProject(@Valid @RequestBody ProjectRequest request, Authentication authentication) {
        UUID userId = getUserId(authentication);
        Project project = projectService.createProject(request, userId);
        return new ResponseEntity<>(project, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProject(@PathVariable UUID id, Authentication authentication) {
        UUID userId = getUserId(authentication);
        return ResponseEntity.ok(projectService.getProjectDetails(id, userId));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable UUID id, @RequestBody ProjectRequest request, Authentication authentication) {
        UUID userId = getUserId(authentication);
        return ResponseEntity.ok(projectService.updateProject(id, request, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable UUID id, Authentication authentication) {
        UUID userId = getUserId(authentication);
        projectService.deleteProject(id, userId);
        return ResponseEntity.noContent().build();
    }

    // Task inner routes
    @GetMapping("/{id}/tasks")
    public ResponseEntity<?> getProjectTasks(
            @PathVariable("id") UUID projectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID assignee) {
        return ResponseEntity.ok(taskService.getTasks(projectId, status, assignee));
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<?> createTask(
            @PathVariable("id") UUID projectId,
            @Valid @RequestBody TaskRequest request) {
        Task task = taskService.createTask(projectId, request);
        return new ResponseEntity<>(task, HttpStatus.CREATED);
    }
}
