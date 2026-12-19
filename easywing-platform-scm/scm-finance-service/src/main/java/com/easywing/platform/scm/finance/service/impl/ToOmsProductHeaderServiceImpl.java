package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.ToOmsProductHeader;
import com.easywing.platform.scm.finance.mapper.ToOmsProductHeaderMapper;
import com.easywing.platform.scm.finance.service.ToOmsProductHeaderService;
import org.springframework.stereotype.Service;

/**
 * ToOmsProductHeader 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ToOmsProductHeaderServiceImpl extends ServiceImpl<ToOmsProductHeaderMapper, ToOmsProductHeader>
        implements ToOmsProductHeaderService {}
