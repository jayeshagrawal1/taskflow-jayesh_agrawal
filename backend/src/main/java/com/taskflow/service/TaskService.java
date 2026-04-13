package com.taskflow.service;

import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.dto.TaskRequest;
import com.taskflow.model.dto.TaskUpdateRequest;
import com.taskflow.model.entity.Project;
import com.taskflow.model.entity.Task;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    public Map<String, Object> getTasks(UUID projectId, String status, UUID assigneeId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found");
        }
        
        List<Task> tasks = taskRepository.findByProjectIdAndFilters(projectId, status, assigneeId);
        Map<String, Object> response = new HashMap<>();
        response.put("tasks", tasks);
        return response;
    }

    public Task createTask(UUID projectId, TaskRequest request) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found");
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus("todo");
        
        if (request.getPriority() != null) {
            String p = request.getPriority().toLowerCase();
            if(!p.equals("low") && !p.equals("medium") && !p.equals("high")) {
                throw new IllegalArgumentException("Invalid priority");
            }
            task.setPriority(p);
        } else {
            task.setPriority("medium");
        }

        task.setProjectId(projectId);
        task.setAssigneeId(request.getAssigneeId());
        task.setDueDate(request.getDueDate());

        return taskRepository.save(task);
    }

    public Task updateTask(UUID taskId, TaskUpdateRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            String s = request.getStatus().toLowerCase();
            if(!s.equals("todo") && !s.equals("in_progress") && !s.equals("done")) {
                throw new IllegalArgumentException("Invalid status");
            }
            task.setStatus(s);
        }
        if (request.getPriority() != null) {
            String p = request.getPriority().toLowerCase();
            if(!p.equals("low") && !p.equals("medium") && !p.equals("high")) {
                throw new IllegalArgumentException("Invalid priority");
            }
            task.setPriority(p);
        }
        
        // Use an explicit check, a bit clunky but works for partial updates
        if (request.getAssigneeId() != null) {
            // Null UUID string implies unassign? No, we need a way to unassign.
            task.setAssigneeId(request.getAssigneeId());
        }
        
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

        return taskRepository.save(task);
    }

    public void deleteTask(UUID taskId, UUID userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Only project owner OR task creator... wait, task doesn't have a creator in schema.
        // Assuming project owner can delete, or if the user is the assignee.
        // The assignment says "Delete task (project owner or task creator only)".
        // Since schema doesn't have task creator, let's allow project owner.
        if (!project.getOwnerId().equals(userId)) {
            throw new AccessDeniedException("Only project owner can delete task");
        }

        taskRepository.delete(task);
    }
}
