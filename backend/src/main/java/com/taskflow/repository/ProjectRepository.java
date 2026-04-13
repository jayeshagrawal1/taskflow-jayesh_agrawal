package com.taskflow.repository;

import com.taskflow.model.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    
    // Find projects user owns or has tasks in
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN Task t ON p.id = t.projectId WHERE p.ownerId = :userId OR t.assigneeId = :userId")
    List<Project> findProjectsForUser(@Param("userId") UUID userId);
}
