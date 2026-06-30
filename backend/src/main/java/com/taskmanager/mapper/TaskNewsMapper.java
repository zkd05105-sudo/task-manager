package com.taskmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskmanager.entity.TaskNews;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskNewsMapper extends BaseMapper<TaskNews> {
}

