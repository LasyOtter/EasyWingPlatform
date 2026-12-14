package com.easywing.platform.scm.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.finance.entity.AccountLine;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应付明细 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface AccountLineMapper extends BaseMapper<AccountLine> {
}
