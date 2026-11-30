package com.example.fuyuan.controller;

import com.example.fuyuan.common.Result;
import com.example.fuyuan.entity.CareReminder;
import com.example.fuyuan.service.CareReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/care-reminders")
public class CareReminderController {

    @Autowired
    private CareReminderService careReminderService;

    @GetMapping
    public Result<List<CareReminder>> list(
            @RequestParam(required = false) Long petId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.ok(careReminderService.findAll(petId, status, startDate, endDate));
    }

    @GetMapping("/{id}")
    public Result<CareReminder> detail(@PathVariable Long id) {
        CareReminder careReminder = careReminderService.findById(id);
        return careReminder != null ? Result.ok(careReminder) : Result.fail("提醒不存在");
    }

    @PostMapping
    public Result<Void> add(@RequestBody CareReminder careReminder) {
        try {
            careReminderService.insert(careReminder);
            return Result.ok(null);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CareReminder careReminder) {
        try {
            careReminder.setId(id);
            careReminderService.update(careReminder);
            return Result.ok(null);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        try {
            careReminderService.complete(id);
            return Result.ok(null);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            careReminderService.deleteById(id);
            return Result.ok(null);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
