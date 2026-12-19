package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.ToOmsProductLine;
import com.easywing.platform.scm.finance.mapper.ToOmsProductLineMapper;
import com.easywing.platform.scm.finance.service.ToOmsProductLineService;
import org.springframework.stereotype.Service;

/**
 * ToOmsProductLine 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ToOmsProductLineServiceImpl extends ServiceImpl<ToOmsProductLineMapper, ToOmsProductLine>
        implements ToOmsProductLineService {}
