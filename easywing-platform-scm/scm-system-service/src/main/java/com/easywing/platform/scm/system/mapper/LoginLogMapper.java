package com.easywing.platform.scm.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.system.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * LoginLog Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}
