package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.production.entity.Exception;
import org.apache.ibatis.annotations.Mapper;

/**
 * Exception Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ExceptionMapper extends BaseMapper<Exception> {
}
