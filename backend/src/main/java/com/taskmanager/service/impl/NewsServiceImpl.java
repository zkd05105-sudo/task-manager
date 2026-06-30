package com.taskmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.common.BusinessException;
import com.taskmanager.common.PageResult;
import com.taskmanager.dto.NewsSimpleVO;
import com.taskmanager.dto.NewsVO;
import com.taskmanager.entity.News;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskNews;
import com.taskmanager.entity.User;
import com.taskmanager.enums.UserRole;
import com.taskmanager.mapper.NewsMapper;
import com.taskmanager.mapper.TaskMapper;
import com.taskmanager.mapper.TaskNewsMapper;
import com.taskmanager.mapper.UserMapper;
import com.taskmanager.service.NewsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 技术资讯服务实现
 * 采用 3 级降级策略：外部 API -> 本地数据库 -> 硬编码模拟数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewsServiceImpl implements NewsService {

    private final NewsMapper newsMapper;
    private final TaskNewsMapper taskNewsMapper;
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;

    private final RestTemplate restTemplate = createRestTemplate();

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final String[] DEV_TO_TAGS = {"java", "javascript"};

    private static RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        RestTemplate rt = new RestTemplate(factory);
        rt.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().set("User-Agent", "TaskManager/1.0");
            return execution.execute(request, body);
        });
        return rt;
    }

    /**
     * 定时自动刷新资讯（每 30 分钟）
     */
    @Scheduled(fixedRate = 1_800_000)
    public void scheduledRefresh() {
        log.info("定时刷新资讯开始...");
        try {
            int count = refreshNews();
            log.info("定时刷新完成，新增 {} 条", count);
        } catch (Exception e) {
            log.warn("定时刷新失败: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public int refreshNews() {
        int totalInserted = 0;
        int consecutiveFailures = 0;

        try {
            for (String tag : DEV_TO_TAGS) {
                try {
                    String apiUrl = "https://dev.to/api/articles?tag=" + tag + "&per_page=5";
                    log.info("正在从 Dev.to API 获取 tag={} 的资讯...", tag);

                    String responseBody = restTemplate.getForObject(apiUrl, String.class);
                    if (responseBody == null || responseBody.isBlank()) {
                        log.warn("Dev.to API 返回空响应, tag={}", tag);
                        consecutiveFailures++;
                        continue;
                    }

                    JsonNode root = OBJECT_MAPPER.readTree(responseBody);
                    if (root == null || !root.isArray()) {
                        log.warn("Dev.to API 返回格式异常, tag={}", tag);
                        consecutiveFailures++;
                        continue;
                    }

                    consecutiveFailures = 0; // reset on success

                    for (JsonNode article : root) {
                        try {
                            String title = article.has("title") ? article.get("title").asText() : null;
                            String description = article.has("description") ? article.get("description").asText() : "";
                            String url = article.has("url") ? article.get("url").asText() : null;
                            String publishedAtStr = article.has("published_at") ? article.get("published_at").asText() : null;

                            if (title == null || url == null) {
                                continue;
                            }

                            News news = new News();
                            news.setTitle(title);
                            news.setSummary(description);
                            news.setUrl(url);
                            news.setSource("Dev.to");
                            news.setPublishedAt(parseDateTime(publishedAtStr));

                            try {
                                newsMapper.insert(news);
                                totalInserted++;
                            } catch (DuplicateKeyException e) {
                                // URL 重复，跳过
                                log.debug("资讯已存在，跳过: {}", url);
                            }
                        } catch (DuplicateKeyException e) {
                            // 内层也捕获，安全跳过
                            log.debug("资讯已存在，跳过");
                        }
                    }

                    log.info("Dev.to API tag={} 获取完成", tag);
                } catch (RestClientException e) {
                    log.warn("获取 Dev.to API tag={} 失败: {}", tag, e.getMessage());
                    consecutiveFailures++;
                }
                // 连续 2 个 tag 都失败，直接降级，不再浪费时间
                if (consecutiveFailures >= 2) {
                    log.warn("连续 {} 个 tag 请求失败，跳过剩余 tag", consecutiveFailures);
                    break;
                }
            }

            log.info("refreshNews 完成，通过 API 新增 {} 条资讯", totalInserted);

            // 如果 API 全部失败，降级处理
            if (totalInserted == 0) {
                return fallbackRefresh();
            }

            return totalInserted;
        } catch (RestClientException e) {
            log.warn("外部 API 全部不可用，进入降级策略: {}", e.getMessage());
            return fallbackRefresh();
        } catch (Exception e) {
            log.warn("refreshNews 异常，进入降级策略: {}", e.getMessage());
            return fallbackRefresh();
        }
    }

    /**
     * 降级策略：检查本地数据库是否有数据，有则直接返回 0（使用缓存），没有则插入硬编码模拟数据
     */
    private int fallbackRefresh() {
        // 检查本地数据库是否有资讯数据
        Long count = newsMapper.selectCount(null);
        if (count != null && count > 0) {
            log.info("本地数据库已有 {} 条资讯，使用缓存", count);
            return 0;
        }

        // 本地数据库为空，插入硬编码模拟数据
        log.info("本地数据库无资讯，插入硬编码模拟数据");
        return insertMockData();
    }

    /**
     * 插入硬编码模拟资讯数据
     */
    private int insertMockData() {
        List<News> mockNewsList = new ArrayList<>();

        News news1 = new News();
        news1.setTitle("Spring Boot 3.3 新特性解读");
        news1.setSummary("Spring Boot 3.3 于2024年发布，带来了虚拟线程支持、SSL热重载等新特性");
        news1.setUrl("https://example.com/spring-boot-3-3");
        news1.setSource("Mock");
        news1.setPublishedAt(LocalDateTime.of(2024, 6, 1, 10, 0));
        mockNewsList.add(news1);

        News news2 = new News();
        news2.setTitle("Java 21 LTS 发布");
        news2.setSummary("Java 21 作为最新 LTS 版本，包含虚拟线程、记录模式等特性");
        news2.setUrl("https://example.com/java-21-lts");
        news2.setSource("Mock");
        news2.setPublishedAt(LocalDateTime.of(2024, 3, 19, 9, 0));
        mockNewsList.add(news2);

        News news3 = new News();
        news3.setTitle("Vue 3.5 正式版发布");
        news3.setSummary("Vue 3.5 带来了响应式系统优化和更好的 TypeScript 支持");
        news3.setUrl("https://example.com/vue-3-5");
        news3.setSource("Mock");
        news3.setPublishedAt(LocalDateTime.of(2024, 9, 1, 14, 0));
        mockNewsList.add(news3);

        News news4 = new News();
        news4.setTitle("Spring Security 6.3 安全升级");
        news4.setSummary("Spring Security 6.3 增强了OAuth2支持和防御CSRF攻击");
        news4.setUrl("https://example.com/spring-security-6-3");
        news4.setSource("Mock");
        news4.setPublishedAt(LocalDateTime.of(2024, 5, 15, 11, 0));
        mockNewsList.add(news4);

        News news5 = new News();
        news5.setTitle("前端工程化最佳实践 2026");
        news5.setSummary("2026年前端工程化趋势：Vite、Turbopack、Bun等工具的发展");
        news5.setUrl("https://example.com/frontend-2026");
        news5.setSource("Mock");
        news5.setPublishedAt(LocalDateTime.of(2026, 1, 10, 8, 0));
        mockNewsList.add(news5);

        int inserted = 0;
        for (News news : mockNewsList) {
            try {
                newsMapper.insert(news);
                inserted++;
            } catch (DuplicateKeyException e) {
                log.debug("模拟数据已存在，跳过: {}", news.getUrl());
            }
        }

        log.info("插入硬编码模拟数据 {} 条", inserted);
        return inserted;
    }

    @Override
    public PageResult<NewsVO> listNews(String keyword, int page, int pageSize) {
        LambdaQueryWrapper<News> wrapper = Wrappers.<News>lambdaQuery();

        // 关键词搜索（标题或摘要）
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(News::getTitle, keyword)
                    .or()
                    .like(News::getSummary, keyword));
        }

        // 按发布时间降序排列
        wrapper.orderByDesc(News::getPublishedAt);

        // 分页查询
        Page<News> pageParam = new Page<>(page, pageSize);
        Page<News> resultPage = newsMapper.selectPage(pageParam, wrapper);

        // 转换为 NewsVO（含关联任务数）
        List<NewsVO> records = resultPage.getRecords().stream()
                .map(this::convertToNewsVO)
                .collect(Collectors.toList());

        return PageResult.of(records, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    public NewsVO getNewsById(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException("资讯不存在");
        }
        return convertToNewsVO(news);
    }

    /**
     * 获取当前登录用户
     */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException(401, "未登录");
        }
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, auth.getName())
        );
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return user;
    }

    /**
     * 校验当前用户是否有权限操作该任务
     * MENTOR 可操作全部，INTERN 只能操作 assigneeId 为自己的
     */
    private void checkTaskPermission(Task task) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());
        if (isIntern && !task.getAssigneeId().equals(currentUser.getId())) {
            throw new BusinessException(403, "无权操作此任务的资讯关联");
        }
    }

    @Override
    @Transactional
    public void linkTask(Long newsId, Long taskId) {
        // 验证资讯存在
        if (newsMapper.selectById(newsId) == null) {
            throw new BusinessException("资讯不存在");
        }

        // 验证任务存在
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 权限校验
        checkTaskPermission(task);

        TaskNews taskNews = new TaskNews();
        taskNews.setTaskId(taskId);
        taskNews.setNewsId(newsId);

        try {
            taskNewsMapper.insert(taskNews);
            log.info("资讯 {} 已关联到任务 {}", newsId, taskId);
        } catch (DuplicateKeyException e) {
            log.debug("资讯 {} 与任务 {} 已关联，跳过", newsId, taskId);
        }
    }

    @Override
    @Transactional
    public void unlinkTask(Long newsId, Long taskId) {
        // 验证任务存在
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 权限校验
        checkTaskPermission(task);

        LambdaQueryWrapper<TaskNews> wrapper = new LambdaQueryWrapper<TaskNews>()
                .eq(TaskNews::getNewsId, newsId)
                .eq(TaskNews::getTaskId, taskId);
        taskNewsMapper.delete(wrapper);
        log.info("资讯 {} 已取消关联任务 {}", newsId, taskId);
    }

    @Override
    public List<NewsSimpleVO> getNewsByTaskId(Long taskId) {
        // 验证任务存在
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 权限校验
        checkTaskPermission(task);

        // 查询任务-资讯关联
        List<TaskNews> taskNewsList = taskNewsMapper.selectList(
                new LambdaQueryWrapper<TaskNews>().eq(TaskNews::getTaskId, taskId)
        );

        if (taskNewsList.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取对应的资讯实体并转换
        List<NewsSimpleVO> result = new ArrayList<>();
        for (TaskNews tn : taskNewsList) {
            News news = newsMapper.selectById(tn.getNewsId());
            if (news != null) {
                result.add(NewsSimpleVO.builder()
                        .id(news.getId())
                        .title(news.getTitle())
                        .summary(news.getSummary())
                        .url(news.getUrl())
                        .source(news.getSource())
                        .publishedAt(news.getPublishedAt())
                        .build());
            }
        }

        return result;
    }

    /**
     * 将 News 实体转换为 NewsVO
     */
    private NewsVO convertToNewsVO(News news) {
        // 统计关联任务数
        Long linkedTaskCount = 0L;
        if (news.getId() != null) {
            linkedTaskCount = taskNewsMapper.selectCount(
                    new LambdaQueryWrapper<TaskNews>().eq(TaskNews::getNewsId, news.getId())
            );
        }

        return NewsVO.builder()
                .id(news.getId())
                .title(news.getTitle())
                .summary(news.getSummary())
                .content(news.getContent())
                .url(news.getUrl())
                .source(news.getSource())
                .publishedAt(news.getPublishedAt())
                .createdAt(news.getCreatedAt())
                .linkedTaskCount(linkedTaskCount)
                .build();
    }

    /**
     * 解析日期时间字符串，支持多种格式
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isBlank()) {
            return LocalDateTime.now();
        }

        // Dev.to API 返回格式: "2024-06-01T10:00:00Z" 或 "2024-06-01T10:00:00.000Z"
        try {
            // 处理 ISO 格式（去掉末尾的 Z）
            String normalized = dateTimeStr.replace("Z", "").trim();
            if (normalized.contains(".")) {
                // 带毫秒: "2024-06-01T10:00:00.000"
                return LocalDateTime.parse(normalized, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
            } else {
                // 不带毫秒: "2024-06-01T10:00:00"
                return LocalDateTime.parse(normalized, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
        } catch (DateTimeParseException e) {
            // 尝试仅解析日期部分
            try {
                return LocalDateTime.parse(dateTimeStr.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
            } catch (DateTimeParseException e2) {
                log.warn("无法解析日期: {}", dateTimeStr);
                return LocalDateTime.now();
            }
        }
    }
}

