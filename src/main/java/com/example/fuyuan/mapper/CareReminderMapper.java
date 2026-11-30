package com.example.fuyuan.mapper;

import com.example.fuyuan.entity.CareReminder;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CareReminderMapper {

    @Select({
            "<script>",
            "SELECT * FROM care_reminder",
            "<where>",
            "<if test='petId != null'>AND pet_id = #{petId}</if>",
            "<if test='status != null'>AND status = #{status}</if>",
            "<if test='startDate != null'>AND due_date &gt;= #{startDate}</if>",
            "<if test='endDate != null'>AND due_date &lt;= #{endDate}</if>",
            "</where>",
            "ORDER BY due_date ASC, id ASC",
            "</script>"
    })
    List<CareReminder> findAll(@Param("petId") Long petId,
                               @Param("status") Integer status,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);

    @Select("SELECT * FROM care_reminder WHERE id = #{id}")
    CareReminder findById(Long id);

    @Insert("INSERT INTO care_reminder(pet_id, reminder_type, title, due_date, status, notes, completed_at) " +
            "VALUES(#{petId}, #{reminderType}, #{title}, #{dueDate}, #{status}, #{notes}, #{completedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CareReminder careReminder);

    @Update("UPDATE care_reminder SET pet_id=#{petId}, reminder_type=#{reminderType}, title=#{title}, " +
            "due_date=#{dueDate}, status=#{status}, notes=#{notes}, completed_at=#{completedAt} WHERE id=#{id}")
    int update(CareReminder careReminder);

    @Update("UPDATE care_reminder SET status=1, completed_at=#{completedAt} WHERE id=#{id} AND status=0")
    int complete(@Param("id") Long id, @Param("completedAt") LocalDateTime completedAt);

    @Delete("DELETE FROM care_reminder WHERE id=#{id}")
    int deleteById(Long id);
}
