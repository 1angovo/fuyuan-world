package com.example.fuyuan.service.impl;

import com.example.fuyuan.entity.CareReminder;
import com.example.fuyuan.mapper.CareReminderMapper;
import com.example.fuyuan.service.CareReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CareReminderServiceImpl implements CareReminderService {

    @Autowired
    private CareReminderMapper careReminderMapper;

    @Override
    public List<CareReminder> findAll(Long petId, Integer status, LocalDate startDate, LocalDate endDate) {
        return careReminderMapper.findAll(petId, status, startDate, endDate);
    }

    @Override
    public CareReminder findById(Long id) {
        return careReminderMapper.findById(id);
    }

    @Override
    public void insert(CareReminder careReminder) {
        validate(careReminder);
        normalizeStatus(careReminder);
        careReminderMapper.insert(careReminder);
    }

    @Override
    public void update(CareReminder careReminder) {
        validate(careReminder);
        normalizeStatus(careReminder);
        if (careReminderMapper.update(careReminder) == 0) {
            throw new IllegalArgumentException("提醒不存在");
        }
    }

    @Override
    public void complete(Long id) {
        if (careReminderMapper.complete(id, LocalDateTime.now()) > 0) {
            return;
        }
        CareReminder careReminder = careReminderMapper.findById(id);
        if (careReminder == null) {
            throw new IllegalArgumentException("提醒不存在");
        }
        throw new IllegalStateException("提醒已完成，请勿重复完成");
    }

    @Override
    public void deleteById(Long id) {
        if (careReminderMapper.deleteById(id) == 0) {
            throw new IllegalArgumentException("提醒不存在");
        }
    }

    private void validate(CareReminder careReminder) {
        if (careReminder.getPetId() == null) {
            throw new IllegalArgumentException("宠物ID不能为空");
        }
        if (careReminder.getReminderType() == null || careReminder.getReminderType().trim().isEmpty()) {
            throw new IllegalArgumentException("提醒类型不能为空");
        }
        if (careReminder.getTitle() == null || careReminder.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (careReminder.getDueDate() == null) {
            throw new IllegalArgumentException("到期日期不能为空");
        }
    }

    private void normalizeStatus(CareReminder careReminder) {
        if (careReminder.getStatus() == null) {
            careReminder.setStatus(0);
        }
        if (careReminder.getStatus() != 0 && careReminder.getStatus() != 1) {
            throw new IllegalArgumentException("提醒状态只能为0或1");
        }
        if (careReminder.getStatus() == 0) {
            careReminder.setCompletedAt(null);
        } else if (careReminder.getCompletedAt() == null) {
            careReminder.setCompletedAt(LocalDateTime.now());
        }
    }
}
