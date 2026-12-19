package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.PerformanceMonitor;
import com.easywing.platform.scm.system.mapper.PerformanceMonitorMapper;
import com.easywing.platform.scm.system.service.PerformanceMonitorService;
import org.springframework.stereotype.Service;

/**
 * PerformanceMonitor 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PerformanceMonitorServiceImpl extends ServiceImpl<PerformanceMonitorMapper, PerformanceMonitor>
        implements PerformanceMonitorService {}
