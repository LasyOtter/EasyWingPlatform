package com.easywing.platform.scm.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.finance.entity.Payment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 付款管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {
}
