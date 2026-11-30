package com.example.fuyuan.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CareReminder {
    private Long id;
    private Long petId;
    private String reminderType;
    private String title;
    private LocalDate dueDate;
    private Integer status;
    private String notes;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
