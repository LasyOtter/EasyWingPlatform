package com.easywing.platform.scm.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.base.entity.Size;
import org.apache.ibatis.annotations.Mapper;

/**
 * 尺码字典 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface SizeMapper extends BaseMapper<Size> {
}
