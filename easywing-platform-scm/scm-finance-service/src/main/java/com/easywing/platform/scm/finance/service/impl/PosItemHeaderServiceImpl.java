package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.PosItemHeader;
import com.easywing.platform.scm.finance.mapper.PosItemHeaderMapper;
import com.easywing.platform.scm.finance.service.PosItemHeaderService;
import org.springframework.stereotype.Service;

/**
 * PosItemHeader 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PosItemHeaderServiceImpl extends ServiceImpl<PosItemHeaderMapper, PosItemHeader>
        implements PosItemHeaderService {}
