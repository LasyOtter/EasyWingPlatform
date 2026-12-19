package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.finance.entity.AccountManualLog;
import com.easywing.platform.scm.finance.mapper.AccountManualLogMapper;
import com.easywing.platform.scm.finance.service.AccountManualLogService;
import org.springframework.stereotype.Service;

/**
 * AccountManualLog 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AccountManualLogServiceImpl extends ServiceImpl<AccountManualLogMapper, AccountManualLog>
        implements AccountManualLogService {}
