package com.taskmanager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TimetablePreviewVO {
    private String term;
    private String className;
    private List<String> availableClasses;
    private List<TimetableEntryVO> entries;
    private String specialNotes;
    private boolean replaceExisting;
    private int existingEntryCount;
}
