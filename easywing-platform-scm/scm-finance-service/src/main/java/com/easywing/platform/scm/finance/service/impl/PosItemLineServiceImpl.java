package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.PosItemLine;
import com.easywing.platform.scm.finance.mapper.PosItemLineMapper;
import com.easywing.platform.scm.finance.service.PosItemLineService;
import org.springframework.stereotype.Service;

/**
 * PosItemLine 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PosItemLineServiceImpl extends ServiceImpl<PosItemLineMapper, PosItemLine> implements PosItemLineService {
}
