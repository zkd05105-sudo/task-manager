package com.taskmanager.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TimetableSummaryVO {
    private Long id;
    private String term;
    private String className;
    private int entryCount;
}
