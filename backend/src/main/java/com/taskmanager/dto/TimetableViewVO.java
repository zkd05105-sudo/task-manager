package com.taskmanager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TimetableViewVO {
    private Long importId;
    private String term;
    private String className;
    private Integer week;
    private List<TimetableEntryVO> entries;
    private String specialNotes;
    private List<TimetableSummaryVO> schedules;
}
