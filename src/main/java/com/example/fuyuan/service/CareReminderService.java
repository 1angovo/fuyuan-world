package com.example.fuyuan.service;

import com.example.fuyuan.entity.CareReminder;

import java.time.LocalDate;
import java.util.List;

public interface CareReminderService {
    List<CareReminder> findAll(Long petId, Integer status, LocalDate startDate, LocalDate endDate);
    CareReminder findById(Long id);
    void insert(CareReminder careReminder);
    void update(CareReminder careReminder);
    void complete(Long id);
    void deleteById(Long id);
}
