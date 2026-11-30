package com.example.fuyuan;

import com.example.fuyuan.entity.HealthRecord;
import com.example.fuyuan.service.HealthRecordService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:health_record_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always"
})
class HealthRecordServiceIntegrationTest {

    @Autowired
    private HealthRecordService healthRecordService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS health_record (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, pet_id BIGINT, record_type VARCHAR(50), " +
                "record_date DATE, title VARCHAR(100), description TEXT, cost DECIMAL(10,2), " +
                "hospital VARCHAR(100), next_due_date DATE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.update("DELETE FROM health_record");
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM health_record");
    }

    @Test
    void shouldCrudFilterAndSortHealthRecords() {
        HealthRecord january = validRecord(1L, "疫苗", "一月疫苗", LocalDate.of(2025, 1, 10), "100.00");
        HealthRecord march = validRecord(1L, "疫苗", "三月疫苗", LocalDate.of(2025, 3, 10), "80.00");
        HealthRecord february = validRecord(1L, "体检", "二月体检", LocalDate.of(2025, 2, 1), "200.00");
        HealthRecord otherPet = validRecord(2L, "疫苗", "其他宠物", LocalDate.of(2025, 4, 1), "50.00");
        healthRecordService.insert(january);
        healthRecordService.insert(march);
        healthRecordService.insert(february);
        healthRecordService.insert(otherPet);

        assertNotNull(january.getId());
        List<HealthRecord> vaccines = healthRecordService.findAll(1L, "疫苗", null, null);
        assertEquals(List.of(march.getId(), january.getId()), vaccines.stream().map(HealthRecord::getId).toList());

        List<HealthRecord> dateRange = healthRecordService.findAll(
                1L, null, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 2, 28));
        assertEquals(List.of(february.getId(), january.getId()), dateRange.stream().map(HealthRecord::getId).toList());

        january.setTitle("一月疫苗已更新");
        january.setCost(new BigDecimal("120.50"));
        january.setHospital("测试医院");
        healthRecordService.update(january);
        HealthRecord updated = healthRecordService.findById(january.getId());
        assertEquals("一月疫苗已更新", updated.getTitle());
        assertEquals(0, new BigDecimal("120.50").compareTo(updated.getCost()));
        assertEquals("测试医院", updated.getHospital());
        assertNotNull(updated.getCreatedAt());

        healthRecordService.deleteById(otherPet.getId());
        assertNull(healthRecordService.findById(otherPet.getId()));
    }

    @Test
    void shouldRejectInvalidHealthRecords() {
        HealthRecord missingPet = validRecord(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1), "1.00");
        missingPet.setPetId(null);
        assertEquals("宠物ID不能为空", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.insert(missingPet)).getMessage());

        HealthRecord missingType = validRecord(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1), "1.00");
        missingType.setRecordType(" ");
        assertEquals("记录类型不能为空", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.insert(missingType)).getMessage());

        HealthRecord missingDate = validRecord(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1), "1.00");
        missingDate.setRecordDate(null);
        assertEquals("记录日期不能为空", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.insert(missingDate)).getMessage());

        HealthRecord missingTitle = validRecord(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1), "1.00");
        missingTitle.setTitle("");
        assertEquals("标题不能为空", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.insert(missingTitle)).getMessage());

        HealthRecord negativeCost = validRecord(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1), "-0.01");
        assertEquals("费用不能为负数", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.insert(negativeCost)).getMessage());
    }

    @Test
    void shouldReportMissingRecordOnUpdateAndDelete() {
        HealthRecord missing = validRecord(1L, "疫苗", "标题", LocalDate.of(2025, 1, 1), "1.00");
        missing.setId(999L);
        assertEquals("健康记录不存在", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.update(missing)).getMessage());
        assertEquals("健康记录不存在", assertThrows(IllegalArgumentException.class,
                () -> healthRecordService.deleteById(999L)).getMessage());
    }

    private HealthRecord validRecord(Long petId, String type, String title, LocalDate date, String cost) {
        HealthRecord record = new HealthRecord();
        record.setPetId(petId);
        record.setRecordType(type);
        record.setTitle(title);
        record.setRecordDate(date);
        record.setCost(new BigDecimal(cost));
        return record;
    }
}
