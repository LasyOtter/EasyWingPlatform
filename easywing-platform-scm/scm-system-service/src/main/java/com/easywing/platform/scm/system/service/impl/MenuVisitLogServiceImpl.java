package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.MenuVisitLog;
import com.easywing.platform.scm.system.mapper.MenuVisitLogMapper;
import com.easywing.platform.scm.system.service.MenuVisitLogService;
import org.springframework.stereotype.Service;

/**
 * MenuVisitLog 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MenuVisitLogServiceImpl extends ServiceImpl<MenuVisitLogMapper, MenuVisitLog>
        implements MenuVisitLogService {}
