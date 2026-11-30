package com.example.fuyuan;

import com.example.fuyuan.entity.CareReminder;
import com.example.fuyuan.service.CareReminderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:care_reminder_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always"
})
class CareReminderServiceIntegrationTest {

    @Autowired
    private CareReminderService careReminderService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS care_reminder (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, pet_id BIGINT, reminder_type VARCHAR(50), " +
                "title VARCHAR(100), due_date DATE, status INT DEFAULT 0, notes VARCHAR(500), " +
                "completed_at TIMESTAMP, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.update("DELETE FROM care_reminder");
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM care_reminder");
    }

    @Test
    void shouldCrudFilterSortAndCompleteReminders() {
        CareReminder march = validReminder(1L, "用药", "三月提醒", LocalDate.of(2025, 3, 10));
        CareReminder january = validReminder(1L, "疫苗", "一月提醒", LocalDate.of(2025, 1, 10));
        CareReminder otherPet = validReminder(2L, "驱虫", "其他宠物", LocalDate.of(2025, 2, 10));
        careReminderService.insert(march);
        careReminderService.insert(january);
        careReminderService.insert(otherPet);

        assertNotNull(january.getId());
        assertEquals(0, careReminderService.findById(january.getId()).getStatus());
        List<CareReminder> reminders = careReminderService.findAll(1L, null, null, null);
        assertEquals(List.of(january.getId(), march.getId()), reminders.stream().map(CareReminder::getId).toList());

        careReminderService.complete(january.getId());
        CareReminder completed = careReminderService.findById(january.getId());
        assertEquals(1, completed.getStatus());
        assertNotNull(completed.getCompletedAt());
        assertEquals("提醒已完成，请勿重复完成", assertThrows(IllegalStateException.class,
                () -> careReminderService.complete(january.getId())).getMessage());

        List<CareReminder> pending = careReminderService.findAll(
                1L, 0, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
        assertEquals(List.of(march.getId()), pending.stream().map(CareReminder::getId).toList());

        march.setTitle("三月提醒已更新");
        march.setNotes("测试备注");
        careReminderService.update(march);
        assertEquals("三月提醒已更新", careReminderService.findById(march.getId()).getTitle());

        careReminderService.deleteById(otherPet.getId());
        assertNull(careReminderService.findById(otherPet.getId()));
    }

    @Test
    void shouldRejectInvalidReminders() {
        CareReminder missingPet = validReminder(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1));
        missingPet.setPetId(null);
        assertEquals("宠物ID不能为空", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.insert(missingPet)).getMessage());

        CareReminder missingType = validReminder(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1));
        missingType.setReminderType(null);
        assertEquals("提醒类型不能为空", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.insert(missingType)).getMessage());

        CareReminder missingTitle = validReminder(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1));
        missingTitle.setTitle(" ");
        assertEquals("标题不能为空", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.insert(missingTitle)).getMessage());

        CareReminder missingDate = validReminder(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1));
        missingDate.setDueDate(null);
        assertEquals("到期日期不能为空", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.insert(missingDate)).getMessage());

        CareReminder invalidStatus = validReminder(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1));
        invalidStatus.setStatus(2);
        assertEquals("提醒状态只能为0或1", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.insert(invalidStatus)).getMessage());
    }

    @Test
    void shouldReportMissingReminder() {
        CareReminder missing = validReminder(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1));
        missing.setId(999L);
        assertEquals("提醒不存在", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.update(missing)).getMessage());
        assertEquals("提醒不存在", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.complete(999L)).getMessage());
        assertEquals("提醒不存在", assertThrows(IllegalArgumentException.class,
                () -> careReminderService.deleteById(999L)).getMessage());
    }

    private CareReminder validReminder(Long petId, String type, String title, LocalDate dueDate) {
        CareReminder reminder = new CareReminder();
        reminder.setPetId(petId);
        reminder.setReminderType(type);
        reminder.setTitle(title);
        reminder.setDueDate(dueDate);
        return reminder;
    }
}
