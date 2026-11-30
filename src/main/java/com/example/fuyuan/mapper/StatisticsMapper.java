package com.example.fuyuan.mapper;

import com.example.fuyuan.entity.Diary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatisticsMapper {

    @Select({
            "<script>",
            "SELECT id, event_date FROM diary",
            "<where>",
            "<if test='startDate != null'>AND event_date &gt;= #{startDate}</if>",
            "<if test='endDate != null'>AND event_date &lt;= #{endDate}</if>",
            "</where>",
            "</script>"
    })
    List<Diary> findDiaries(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select({
            "<script>",
            "SELECT COUNT(*) FROM photo",
            "<where>",
            "<if test='startDate != null'>AND DATE(created_at) &gt;= #{startDate}</if>",
            "<if test='endDate != null'>AND DATE(created_at) &lt;= #{endDate}</if>",
            "</where>",
            "</script>"
    })
    long countPhotos(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select({
            "<script>",
            "SELECT status FROM comment",
            "<where>",
            "<if test='startDate != null'>AND DATE(created_at) &gt;= #{startDate}</if>",
            "<if test='endDate != null'>AND DATE(created_at) &lt;= #{endDate}</if>",
            "</where>",
            "</script>"
    })
    List<Integer> findCommentStatuses(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
