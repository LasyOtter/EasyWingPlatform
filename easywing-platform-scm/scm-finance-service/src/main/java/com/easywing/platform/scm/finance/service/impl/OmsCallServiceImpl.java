package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.OmsCall;
import com.easywing.platform.scm.finance.mapper.OmsCallMapper;
import com.easywing.platform.scm.finance.service.OmsCallService;
import org.springframework.stereotype.Service;

/**
 * OMS对接日志 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OmsCallServiceImpl extends ServiceImpl<OmsCallMapper, OmsCall> implements OmsCallService {
}
