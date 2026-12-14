package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.OrderNum;
import com.easywing.platform.scm.base.mapper.OrderNumMapper;
import com.easywing.platform.scm.base.service.OrderNumService;
import org.springframework.stereotype.Service;

/**
 * OrderNum 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OrderNumServiceImpl extends ServiceImpl<OrderNumMapper, OrderNum> implements OrderNumService {
}
