package com.taskflow.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class TaskRequest {
    @NotBlank(message = "is required")
    private String title;
    
    private String description;
    
    // priority: low, medium, high - default medium if not provided
    private String priority = "medium";
    
    private UUID assigneeId;
    
    private LocalDate dueDate;
}
