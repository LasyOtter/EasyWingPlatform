package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.OperateLog;
import com.easywing.platform.scm.system.mapper.OperateLogMapper;
import com.easywing.platform.scm.system.service.OperateLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 操作日志 服务实现（Task 90）
 * <p>
 * 日志数据只读不可修改：仅开放写入校验，不覆盖 update/remove。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OperateLogServiceImpl extends ServiceImpl<OperateLogMapper, OperateLog> implements OperateLogService {

    @Override
    public boolean save(OperateLog e) {
        if (!StringUtils.hasText(e.getUserName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "操作人必填");
        }
        if (!StringUtils.hasText(e.getType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "操作类型必填");
        }
        if (!StringUtils.hasText(e.getContent())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "操作内容必填");
        }
        if (e.getCreatedOn() == null) {
            e.setCreatedOn(LocalDateTime.now());
        }
        return super.save(e);
    }
}
