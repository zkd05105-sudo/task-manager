package com.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsVO {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String url;
    private String source;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private Long linkedTaskCount;
}

