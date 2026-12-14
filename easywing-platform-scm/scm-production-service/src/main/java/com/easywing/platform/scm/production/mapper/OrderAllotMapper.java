package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.production.entity.OrderAllot;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商订单分配 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface OrderAllotMapper extends BaseMapper<OrderAllot> {
}
