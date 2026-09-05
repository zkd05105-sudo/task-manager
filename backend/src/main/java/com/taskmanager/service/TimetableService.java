package com.taskmanager.service;

import com.taskmanager.dto.TimetablePreviewVO;
import com.taskmanager.dto.TimetableViewVO;
import org.springframework.web.multipart.MultipartFile;

public interface TimetableService {
    TimetablePreviewVO preview(MultipartFile file, String className);

    TimetableViewVO importTimetable(MultipartFile file, String className);

    TimetableViewVO getTimetable(Long importId, Integer week);
}
