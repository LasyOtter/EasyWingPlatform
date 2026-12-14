package com.easywing.platform.scm.design.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.design.entity.Sample;
import org.apache.ibatis.annotations.Mapper;

/**
 * 样品管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface SampleMapper extends BaseMapper<Sample> {
}
