package com.taskmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskmanager.entity.TimetableEntry;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TimetableEntryMapper extends BaseMapper<TimetableEntry> {
}
