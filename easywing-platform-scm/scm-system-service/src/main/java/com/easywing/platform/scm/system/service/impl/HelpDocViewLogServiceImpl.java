package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.HelpDocViewLog;
import com.easywing.platform.scm.system.mapper.HelpDocViewLogMapper;
import com.easywing.platform.scm.system.service.HelpDocViewLogService;
import org.springframework.stereotype.Service;

/**
 * HelpDocViewLog 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class HelpDocViewLogServiceImpl extends ServiceImpl<HelpDocViewLogMapper, HelpDocViewLog>
        implements HelpDocViewLogService {}
