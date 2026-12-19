package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.OrderCategory;
import com.easywing.platform.scm.base.mapper.OrderCategoryMapper;
import com.easywing.platform.scm.base.service.OrderCategoryService;
import org.springframework.stereotype.Service;

/**
 * OrderCategory 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OrderCategoryServiceImpl extends ServiceImpl<OrderCategoryMapper, OrderCategory>
        implements OrderCategoryService {}
