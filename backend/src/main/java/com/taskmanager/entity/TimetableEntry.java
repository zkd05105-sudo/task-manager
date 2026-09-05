package com.taskmanager.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** One structured course occurrence in a timetable import. */
@Data
@TableName("timetable_entry")
public class TimetableEntry {

    @TableId
    private Long id;

    private Long importId;
    private String courseName;
    private String teacher;
    private String classroom;
    private Integer weekday;
    private Integer startPeriod;
    private Integer endPeriod;
    private Integer startWeek;
    private Integer endWeek;
    private String weekPattern;
    private String rawText;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
