package com.easywing.platform.scm.design.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.design.entity.Design;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设计管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface DesignMapper extends BaseMapper<Design> {
}
