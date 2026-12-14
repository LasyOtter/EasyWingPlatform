package com.easywing.platform.scm.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.sales.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}
