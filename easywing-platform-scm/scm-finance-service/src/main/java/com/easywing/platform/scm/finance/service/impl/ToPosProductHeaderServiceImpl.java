package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.ToPosProductHeader;
import com.easywing.platform.scm.finance.mapper.ToPosProductHeaderMapper;
import com.easywing.platform.scm.finance.service.ToPosProductHeaderService;
import org.springframework.stereotype.Service;

/**
 * ToPosProductHeader 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ToPosProductHeaderServiceImpl extends ServiceImpl<ToPosProductHeaderMapper, ToPosProductHeader>
        implements ToPosProductHeaderService {}
