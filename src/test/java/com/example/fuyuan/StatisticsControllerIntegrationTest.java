package com.example.fuyuan;

import com.example.fuyuan.common.Result;
import com.example.fuyuan.controller.StatisticsController;
import com.example.fuyuan.entity.CareReminder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:statistics_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always"
})
class StatisticsControllerIntegrationTest {

    @Autowired
    private StatisticsController statisticsController;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS diary (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, pet_id BIGINT, title VARCHAR(100), content TEXT, " +
                "diary_type VARCHAR(30), event_date DATE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS photo (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS comment (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, status INT DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS health_record (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, pet_id BIGINT, record_type VARCHAR(50), " +
                "record_date DATE, title VARCHAR(100), description TEXT, cost DECIMAL(10,2), " +
                "hospital VARCHAR(100), next_due_date DATE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS care_reminder (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, pet_id BIGINT, reminder_type VARCHAR(50), " +
                "title VARCHAR(100), due_date DATE, status INT DEFAULT 0, notes VARCHAR(500), " +
                "completed_at TIMESTAMP, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        cleanUp();
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM diary");
        jdbcTemplate.update("DELETE FROM photo");
        jdbcTemplate.update("DELETE FROM comment");
        jdbcTemplate.update("DELETE FROM health_record");
        jdbcTemplate.update("DELETE FROM care_reminder");
    }

    @Test
    void shouldAggregateRealDatabaseDataWithinDateRange() {
        insertDiary("一月日记一", LocalDate.of(2025, 1, 5));
        insertDiary("一月日记二", LocalDate.of(2025, 1, 20));
        insertDiary("二月日记", LocalDate.of(2025, 2, 10));
        insertDiary("范围外日记", LocalDate.of(2025, 3, 1));

        insertPhoto(LocalDateTime.of(2025, 1, 31, 23, 30));
        insertPhoto(LocalDateTime.of(2025, 2, 1, 0, 30));
        insertPhoto(LocalDateTime.of(2025, 3, 1, 0, 0));

        insertComment(0, LocalDateTime.of(2025, 1, 2, 10, 0));
        insertComment(0, LocalDateTime.of(2025, 1, 20, 10, 0));
        insertComment(1, LocalDateTime.of(2025, 2, 2, 10, 0));
        insertComment(2, LocalDateTime.of(2025, 2, 20, 10, 0));
        insertComment(2, LocalDateTime.of(2025, 3, 1, 10, 0));

        insertHealthRecord("疫苗", LocalDate.of(2025, 1, 10), "100.50");
        insertHealthRecord("疫苗", LocalDate.of(2025, 2, 5), "49.50");
        insertHealthRecord("体检", LocalDate.of(2025, 1, 20), null);
        insertHealthRecord("疫苗", LocalDate.of(2025, 3, 1), "999.00");

        insertReminder("一月待办", LocalDate.of(2025, 1, 15), 0);
        insertReminder("二月完成", LocalDate.of(2025, 2, 15), 1);
        insertReminder("范围外待办", LocalDate.of(2025, 3, 15), 0);

        LocalDate startDate = LocalDate.of(2025, 1, 1);
        LocalDate endDate = LocalDate.of(2025, 2, 28);
        Result<Map<String, Object>> result = statisticsController.statistics(startDate, endDate);
        assertEquals(200, result.getCode());
        Map<String, Object> data = result.getData();
        assertEquals(Set.of("startDate", "endDate", "updatedAt", "trend", "categories",
                "commentStatus", "reminders", "summary"), data.keySet());
        assertEquals(startDate, data.get("startDate"));
        assertEquals(endDate, data.get("endDate"));
        assertNotNull(data.get("updatedAt"));

        List<Map<String, Object>> trend = items(data, "trend");
        assertEquals(2, trend.size());
        assertEquals(Map.of("label", "2025-01", "value", 2L), trend.get(0));
        assertEquals(Map.of("label", "2025-02", "value", 1L), trend.get(1));

        List<Map<String, Object>> categories = items(data, "categories");
        assertEquals(2, categories.size());
        assertEquals("体检", categories.get(0).get("name"));
        assertEquals(0, BigDecimal.ZERO.compareTo((BigDecimal) categories.get(0).get("value")));
        assertEquals("疫苗", categories.get(1).get("name"));
        assertEquals(0, new BigDecimal("150.00").compareTo((BigDecimal) categories.get(1).get("value")));

        List<Map<String, Object>> commentStatus = items(data, "commentStatus");
        assertEquals(3, commentStatus.size());
        assertEquals(Map.of("name", "待审核", "value", 2L), commentStatus.get(0));
        assertEquals(Map.of("name", "已通过", "value", 1L), commentStatus.get(1));
        assertEquals(Map.of("name", "已拒绝", "value", 1L), commentStatus.get(2));

        @SuppressWarnings("unchecked")
        List<CareReminder> reminders = (List<CareReminder>) data.get("reminders");
        assertEquals(2, reminders.size());
        assertEquals("一月待办", reminders.get(0).getTitle());
        assertEquals("二月完成", reminders.get(1).getTitle());
        assertNotNull(reminders.get(0).getId());
        assertNotNull(reminders.get(0).getReminderType());

        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) data.get("summary");
        assertEquals(Set.of("diaryCount", "photoCount", "healthRecordCount",
                "pendingReminderCount", "totalHealthCost"), summary.keySet());
        assertEquals(3L, summary.get("diaryCount"));
        assertEquals(2L, summary.get("photoCount"));
        assertEquals(3L, summary.get("healthRecordCount"));
        assertEquals(1L, summary.get("pendingReminderCount"));
        assertEquals(0, new BigDecimal("150.00").compareTo((BigDecimal) summary.get("totalHealthCost")));
    }

    @Test
    void shouldReturnEmptyArraysAndZeroSummaryWhenNoDataMatches() {
        Result<Map<String, Object>> result = statisticsController.statistics(
                LocalDate.of(2030, 1, 1), LocalDate.of(2030, 12, 31));
        Map<String, Object> data = result.getData();
        assertTrue(items(data, "trend").isEmpty());
        assertTrue(items(data, "categories").isEmpty());
        assertTrue(items(data, "commentStatus").isEmpty());
        assertTrue(((List<?>) data.get("reminders")).isEmpty());

        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) data.get("summary");
        assertEquals(0L, summary.get("diaryCount"));
        assertEquals(0L, summary.get("photoCount"));
        assertEquals(0L, summary.get("healthRecordCount"));
        assertEquals(0L, summary.get("pendingReminderCount"));
        assertEquals(0, BigDecimal.ZERO.compareTo((BigDecimal) summary.get("totalHealthCost")));
    }

    @Test
    void shouldRejectStartDateAfterEndDate() {
        Result<Map<String, Object>> result = statisticsController.statistics(
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 1, 1));
        assertEquals(500, result.getCode());
        assertEquals("开始日期不能晚于结束日期", result.getMsg());
        assertNull(result.getData());
    }

    private void insertDiary(String title, LocalDate eventDate) {
        jdbcTemplate.update("INSERT INTO diary(pet_id, title, event_date) VALUES(?, ?, ?)", 1L, title, eventDate);
    }

    private void insertPhoto(LocalDateTime createdAt) {
        jdbcTemplate.update("INSERT INTO photo(created_at) VALUES(?)", createdAt);
    }

    private void insertComment(int status, LocalDateTime createdAt) {
        jdbcTemplate.update("INSERT INTO comment(nickname, content, status, created_at) VALUES(?, ?, ?, ?)",
                "测试访客", "测试留言", status, createdAt);
    }

    private void insertHealthRecord(String type, LocalDate recordDate, String cost) {
        jdbcTemplate.update("INSERT INTO health_record(pet_id, record_type, record_date, title, cost) " +
                "VALUES(?, ?, ?, ?, ?)", 1L, type, recordDate, type + "记录",
                cost == null ? null : new BigDecimal(cost));
    }

    private void insertReminder(String title, LocalDate dueDate, int status) {
        jdbcTemplate.update("INSERT INTO care_reminder(pet_id, reminder_type, title, due_date, status, completed_at) " +
                "VALUES(?, ?, ?, ?, ?, ?)", 1L, "护理", title, dueDate, status,
                status == 1 ? LocalDateTime.of(2025, 2, 16, 9, 0) : null);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> items(Map<String, Object> data, String key) {
        return (List<Map<String, Object>>) data.get(key);
    }

    private void assertItem(Map<String, Object> item, String firstKey, Object firstValue,
                            String secondKey, Object secondValue) {
        assertEquals(firstValue, item.get(firstKey));
        assertEquals(secondValue, item.get(secondValue));
    }
}
