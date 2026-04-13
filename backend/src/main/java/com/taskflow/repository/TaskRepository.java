package com.taskflow.repository;

import com.taskflow.model.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByProjectId(UUID projectId);

    @Query("SELECT t FROM Task t WHERE t.projectId = :projectId " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:assigneeId IS NULL OR t.assigneeId = :assigneeId)")
    List<Task> findByProjectIdAndFilters(
            @Param("projectId") UUID projectId, 
            @Param("status") String status, 
            @Param("assigneeId") UUID assigneeId);
            
    void deleteByProjectId(UUID projectId);
}
