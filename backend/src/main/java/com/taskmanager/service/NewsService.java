package com.taskmanager.service;

import com.taskmanager.common.PageResult;
import com.taskmanager.dto.NewsSimpleVO;
import com.taskmanager.dto.NewsVO;

import java.util.List;

/**
 * 技术资讯服务接口
 */
public interface NewsService {

    /**
     * 分页查询资讯列表（支持关键词搜索）
     */
    PageResult<NewsVO> listNews(String keyword, int page, int pageSize);

    /**
     * 根据ID查询资讯详情
     */
    NewsVO getNewsById(Long id);

    /**
     * 从外部 API 刷新资讯
     * @return 新获取的资讯数量
     */
    int refreshNews();

    /**
     * 将资讯关联到任务
     */
    void linkTask(Long newsId, Long taskId);

    /**
     * 解除资讯与任务的关联
     */
    void unlinkTask(Long newsId, Long taskId);

    /**
     * 根据任务ID查询关联的资讯列表
     */
    List<NewsSimpleVO> getNewsByTaskId(Long taskId);
}

