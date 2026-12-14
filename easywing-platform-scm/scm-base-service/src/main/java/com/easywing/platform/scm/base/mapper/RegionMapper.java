package com.easywing.platform.scm.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.base.entity.Region;
import org.apache.ibatis.annotations.Mapper;

/**
 * 地区字典 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface RegionMapper extends BaseMapper<Region> {
}
