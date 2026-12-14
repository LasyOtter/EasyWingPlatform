package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Warehouse;
import com.easywing.platform.scm.system.mapper.WarehouseMapper;
import com.easywing.platform.scm.system.service.WarehouseService;
import org.springframework.stereotype.Service;

/**
 * Warehouse 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {
}
