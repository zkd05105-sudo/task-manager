package com.taskmanager.controller;

import com.taskmanager.common.PageResult;
import com.taskmanager.common.Result;
import com.taskmanager.dto.NewsSimpleVO;
import com.taskmanager.dto.NewsVO;
import com.taskmanager.dto.RefreshResult;
import com.taskmanager.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资讯控制器
 * 外部 API 获取 + 缓存 + Mock 兜底 + 任务关联
 */
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    /** 资讯列表（分页 + 搜索） */
    @GetMapping
    public Result<PageResult<NewsVO>> listNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(newsService.listNews(keyword, page, pageSize));
    }

    /** 资讯详情 */
    @GetMapping("/{id}")
    public Result<NewsVO> getNews(@PathVariable Long id) {
        return Result.ok(newsService.getNewsById(id));
    }

    /** 手动刷新资讯（调用外部 API） */
    @PostMapping("/refresh")
    public Result<RefreshResult> refreshNews() {
        int count = newsService.refreshNews();
        return Result.ok(new RefreshResult(count));
    }

    /** 关联资讯到任务 */
    @PostMapping("/{newsId}/link/{taskId}")
    public Result<Void> linkTask(@PathVariable Long newsId, @PathVariable Long taskId) {
        newsService.linkTask(newsId, taskId);
        return Result.ok();
    }

    /** 取消关联 */
    @DeleteMapping("/{newsId}/link/{taskId}")
    public Result<Void> unlinkTask(@PathVariable Long newsId, @PathVariable Long taskId) {
        newsService.unlinkTask(newsId, taskId);
        return Result.ok();
    }

    /** 获取任务关联的资讯 */
    @GetMapping("/task/{taskId}")
    public Result<List<NewsSimpleVO>> getNewsByTaskId(@PathVariable Long taskId) {
        return Result.ok(newsService.getNewsByTaskId(taskId));
    }
}

