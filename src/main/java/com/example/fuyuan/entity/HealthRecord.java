package com.example.fuyuan.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HealthRecord {
    private Long id;
    private Long petId;
    private String recordType;
    private LocalDate recordDate;
    private String title;
    private String description;
    private BigDecimal cost;
    private String hospital;
    private LocalDate nextDueDate;
    private LocalDateTime createdAt;
}
