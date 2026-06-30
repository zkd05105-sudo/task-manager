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
public class NewsSimpleVO {
    private Long id;
    private String title;
    private String summary;
    private String url;
    private String source;
    private LocalDateTime publishedAt;
}

