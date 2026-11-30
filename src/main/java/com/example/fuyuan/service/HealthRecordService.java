package com.example.fuyuan.service;

import com.example.fuyuan.entity.HealthRecord;

import java.time.LocalDate;
import java.util.List;

public interface HealthRecordService {
    List<HealthRecord> findAll(Long petId, String recordType, LocalDate startDate, LocalDate endDate);
    HealthRecord findById(Long id);
    void insert(HealthRecord healthRecord);
    void update(HealthRecord healthRecord);
    void deleteById(Long id);
}
