package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.LoginLog;
import com.easywing.platform.scm.system.mapper.LoginLogMapper;
import com.easywing.platform.scm.system.service.LoginLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 登录日志 服务实现（Task 90）
 * <p>
 * 登录人/时间/IP 记录，日志数据只读（登录写入由安全框架接入，骨架期手动落库）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class LoginLogServiceImpl extends ServiceImpl<LoginLogMapper, LoginLog> implements LoginLogService {

    @Override
    public boolean save(LoginLog e) {
        if (!StringUtils.hasText(e.getUserName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "登录人必填");
        }
        if (e.getLoginDate() == null) {
            e.setLoginDate(LocalDateTime.now());
        }
        return super.save(e);
    }
}
