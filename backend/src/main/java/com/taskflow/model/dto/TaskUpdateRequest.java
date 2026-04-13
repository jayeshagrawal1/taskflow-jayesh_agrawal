package com.taskflow.model.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class TaskUpdateRequest {
    private String title;
    private String description;
    private String status; // todo, in_progress, done
    private String priority; // low, medium, high
    private UUID assigneeId;
    private LocalDate dueDate;
}
