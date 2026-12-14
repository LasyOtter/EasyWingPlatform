package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ProductHeaderMapper extends BaseMapper<ProductHeader> {
}
