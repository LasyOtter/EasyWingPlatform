package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.PreCostAccountLine;
import com.easywing.platform.scm.finance.mapper.PreCostAccountLineMapper;
import com.easywing.platform.scm.finance.service.PreCostAccountLineService;
import org.springframework.stereotype.Service;

/**
 * PreCostAccountLine 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PreCostAccountLineServiceImpl extends ServiceImpl<PreCostAccountLineMapper, PreCostAccountLine>
        implements PreCostAccountLineService {}
