package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.PosCall;
import com.easywing.platform.scm.finance.mapper.PosCallMapper;
import com.easywing.platform.scm.finance.service.PosCallService;
import org.springframework.stereotype.Service;

/**
 * PosCall 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PosCallServiceImpl extends ServiceImpl<PosCallMapper, PosCall> implements PosCallService {
}
