package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.ToPosProductLine;
import com.easywing.platform.scm.finance.mapper.ToPosProductLineMapper;
import com.easywing.platform.scm.finance.service.ToPosProductLineService;
import org.springframework.stereotype.Service;

/**
 * ToPosProductLine 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ToPosProductLineServiceImpl extends ServiceImpl<ToPosProductLineMapper, ToPosProductLine>
        implements ToPosProductLineService {}
