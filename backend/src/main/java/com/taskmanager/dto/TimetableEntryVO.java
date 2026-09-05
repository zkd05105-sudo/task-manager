package com.taskmanager.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TimetableEntryVO {
    private Long id;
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
}
