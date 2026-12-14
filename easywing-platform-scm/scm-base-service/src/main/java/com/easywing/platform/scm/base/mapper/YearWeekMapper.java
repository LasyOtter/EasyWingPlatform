package com.easywing.platform.scm.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.base.entity.YearWeek;
import org.apache.ibatis.annotations.Mapper;

/**
 * YearWeek Mapper（无主键/只读视图，仅查询）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface YearWeekMapper extends BaseMapper<YearWeek> {
}
