package com.example.fuyuan.mapper;

import com.example.fuyuan.entity.HealthRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface HealthRecordMapper {

    @Select({
            "<script>",
            "SELECT * FROM health_record",
            "<where>",
            "<if test='petId != null'>AND pet_id = #{petId}</if>",
            "<if test='recordType != null'>AND record_type = #{recordType}</if>",
            "<if test='startDate != null'>AND record_date &gt;= #{startDate}</if>",
            "<if test='endDate != null'>AND record_date &lt;= #{endDate}</if>",
            "</where>",
            "ORDER BY record_date DESC, id DESC",
            "</script>"
    })
    List<HealthRecord> findAll(@Param("petId") Long petId,
                               @Param("recordType") String recordType,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);

    @Select("SELECT * FROM health_record WHERE id = #{id}")
    HealthRecord findById(Long id);

    @Insert("INSERT INTO health_record(pet_id, record_type, record_date, title, description, cost, hospital, next_due_date) " +
            "VALUES(#{petId}, #{recordType}, #{recordDate}, #{title}, #{description}, #{cost}, #{hospital}, #{nextDueDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HealthRecord healthRecord);

    @Update("UPDATE health_record SET pet_id=#{petId}, record_type=#{recordType}, record_date=#{recordDate}, " +
            "title=#{title}, description=#{description}, cost=#{cost}, hospital=#{hospital}, next_due_date=#{nextDueDate} " +
            "WHERE id=#{id}")
    int update(HealthRecord healthRecord);

    @Delete("DELETE FROM health_record WHERE id=#{id}")
    int deleteById(Long id);
}
