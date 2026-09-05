package com.taskmanager.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** A user-owned timetable import batch. */
@Data
@TableName("timetable_import")
public class TimetableImport {

    @TableId
    private Long id;

    private Long ownerId;
    private String term;
    private String className;
    private String sourceFileName;
    private String specialNotes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
