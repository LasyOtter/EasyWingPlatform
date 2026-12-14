package com.easywing.platform.scm.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.sales.entity.SoLine;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单明细 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface SoLineMapper extends BaseMapper<SoLine> {
}
