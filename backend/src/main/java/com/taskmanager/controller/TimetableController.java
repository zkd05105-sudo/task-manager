package com.taskmanager.controller;

import com.taskmanager.common.Result;
import com.taskmanager.dto.TimetablePreviewVO;
import com.taskmanager.dto.TimetableViewVO;
import com.taskmanager.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Authenticated timetable preview, import, and weekly view endpoints. */
@RestController
@RequestMapping("/api/timetables")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<TimetablePreviewVO> preview(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String className) {
        return Result.ok(timetableService.preview(file, className));
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<TimetableViewVO> importTimetable(
            @RequestParam("file") MultipartFile file,
            @RequestParam String className) {
        return Result.ok(timetableService.importTimetable(file, className));
    }

    @GetMapping
    public Result<TimetableViewVO> getTimetable(
            @RequestParam(required = false) Long importId,
            @RequestParam(required = false) Integer week) {
        return Result.ok(timetableService.getTimetable(importId, week));
    }
}
