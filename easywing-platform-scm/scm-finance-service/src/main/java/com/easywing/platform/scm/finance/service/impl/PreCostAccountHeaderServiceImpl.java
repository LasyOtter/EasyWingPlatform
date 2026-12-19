package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.PreCostAccountHeader;
import com.easywing.platform.scm.finance.mapper.PreCostAccountHeaderMapper;
import com.easywing.platform.scm.finance.service.PreCostAccountHeaderService;
import org.springframework.stereotype.Service;

/**
 * PreCostAccountHeader 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PreCostAccountHeaderServiceImpl extends ServiceImpl<PreCostAccountHeaderMapper, PreCostAccountHeader>
        implements PreCostAccountHeaderService {}
