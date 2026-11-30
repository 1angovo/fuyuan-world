package com.example.fuyuan.service.impl;

import com.example.fuyuan.entity.HealthRecord;
import com.example.fuyuan.mapper.HealthRecordMapper;
import com.example.fuyuan.service.HealthRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class HealthRecordServiceImpl implements HealthRecordService {

    @Autowired
    private HealthRecordMapper healthRecordMapper;

    @Override
    public List<HealthRecord> findAll(Long petId, String recordType, LocalDate startDate, LocalDate endDate) {
        return healthRecordMapper.findAll(petId, recordType, startDate, endDate);
    }

    @Override
    public HealthRecord findById(Long id) {
        return healthRecordMapper.findById(id);
    }

    @Override
    public void insert(HealthRecord healthRecord) {
        validate(healthRecord);
        healthRecordMapper.insert(healthRecord);
    }

    @Override
    public void update(HealthRecord healthRecord) {
        validate(healthRecord);
        if (healthRecordMapper.update(healthRecord) == 0) {
            throw new IllegalArgumentException("健康记录不存在");
        }
    }

    @Override
    public void deleteById(Long id) {
        if (healthRecordMapper.deleteById(id) == 0) {
            throw new IllegalArgumentException("健康记录不存在");
        }
    }

    private void validate(HealthRecord healthRecord) {
        if (healthRecord.getPetId() == null) {
            throw new IllegalArgumentException("宠物ID不能为空");
        }
        if (healthRecord.getRecordType() == null || healthRecord.getRecordType().trim().isEmpty()) {
            throw new IllegalArgumentException("记录类型不能为空");
        }
        if (healthRecord.getRecordDate() == null) {
            throw new IllegalArgumentException("记录日期不能为空");
        }
        if (healthRecord.getTitle() == null || healthRecord.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        BigDecimal cost = healthRecord.getCost();
        if (cost != null && cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("费用不能为负数");
        }
    }
}
