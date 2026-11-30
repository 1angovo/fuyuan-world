package com.example.fuyuan.controller;

import com.example.fuyuan.common.Result;
import com.example.fuyuan.entity.CareReminder;
import com.example.fuyuan.entity.Diary;
import com.example.fuyuan.entity.HealthRecord;
import com.example.fuyuan.mapper.CareReminderMapper;
import com.example.fuyuan.mapper.HealthRecordMapper;
import com.example.fuyuan.mapper.StatisticsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsMapper statisticsMapper;

    @Autowired
    private HealthRecordMapper healthRecordMapper;

    @Autowired
    private CareReminderMapper careReminderMapper;

    @GetMapping
    public Result<Map<String, Object>> statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            return Result.fail("开始日期不能晚于结束日期");
        }

        List<Diary> diaries = statisticsMapper.findDiaries(startDate, endDate);
        List<HealthRecord> healthRecords = healthRecordMapper.findAll(null, null, startDate, endDate);
        List<CareReminder> reminders = careReminderMapper.findAll(null, null, startDate, endDate);
        List<Integer> commentStatuses = statisticsMapper.findCommentStatuses(startDate, endDate);

        Map<String, BigDecimal> categoryCosts = groupHealthCosts(healthRecords);
        BigDecimal totalHealthCost = healthRecords.stream()
                .map(HealthRecord::getCost)
                .filter(cost -> cost != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pendingReminderCount = reminders.stream()
                .filter(reminder -> reminder.getStatus() != null && reminder.getStatus() == 0)
                .count();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("diaryCount", (long) diaries.size());
        summary.put("photoCount", statisticsMapper.countPhotos(startDate, endDate));
        summary.put("healthRecordCount", (long) healthRecords.size());
        summary.put("pendingReminderCount", pendingReminderCount);
        summary.put("totalHealthCost", totalHealthCost);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("startDate", startDate);
        data.put("endDate", endDate);
        data.put("updatedAt", LocalDateTime.now());
        data.put("trend", buildTrend(diaries));
        data.put("categories", buildCategories(categoryCosts));
        data.put("commentStatus", buildCommentStatus(commentStatuses));
        data.put("reminders", reminders);
        data.put("summary", summary);
        return Result.ok(data);
    }

    private List<Map<String, Object>> buildTrend(List<Diary> diaries) {
        Map<YearMonth, Long> monthlyCounts = new TreeMap<>();
        for (Diary diary : diaries) {
            if (diary.getEventDate() != null) {
                monthlyCounts.merge(YearMonth.from(diary.getEventDate()), 1L, Long::sum);
            }
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        monthlyCounts.forEach((month, count) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", month.toString());
            item.put("value", count);
            trend.add(item);
        });
        return trend;
    }

    private Map<String, BigDecimal> groupHealthCosts(List<HealthRecord> healthRecords) {
        Map<String, BigDecimal> categoryCosts = new TreeMap<>();
        for (HealthRecord healthRecord : healthRecords) {
            if (healthRecord.getRecordType() != null) {
                BigDecimal cost = healthRecord.getCost() == null ? BigDecimal.ZERO : healthRecord.getCost();
                categoryCosts.merge(healthRecord.getRecordType(), cost, BigDecimal::add);
            }
        }
        return categoryCosts;
    }

    private List<Map<String, Object>> buildCategories(Map<String, BigDecimal> categoryCosts) {
        List<Map<String, Object>> categories = new ArrayList<>();
        categoryCosts.forEach((name, value) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", name);
            item.put("value", value);
            categories.add(item);
        });
        return categories;
    }

    private List<Map<String, Object>> buildCommentStatus(List<Integer> statuses) {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        counts.put(0, 0L);
        counts.put(1, 0L);
        counts.put(2, 0L);
        for (Integer status : statuses) {
            if (status != null && counts.containsKey(status)) {
                counts.put(status, counts.get(status) + 1);
            }
        }

        String[] names = {"待审核", "已通过", "已拒绝"};
        List<Map<String, Object>> commentStatus = new ArrayList<>();
        for (int status = 0; status <= 2; status++) {
            if (counts.get(status) > 0) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", names[status]);
                item.put("value", counts.get(status));
                commentStatus.add(item);
            }
        }
        return commentStatus;
    }
}
