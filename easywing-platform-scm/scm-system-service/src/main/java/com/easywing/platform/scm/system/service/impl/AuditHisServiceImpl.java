package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.AuditHis;
import com.easywing.platform.scm.system.mapper.AuditHisMapper;
import com.easywing.platform.scm.system.service.AuditHisService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 审批历史 服务实现（Task 87 审批历史时间线数据源）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AuditHisServiceImpl extends ServiceImpl<AuditHisMapper, AuditHis> implements AuditHisService {

    @Override
    public boolean save(AuditHis e) {
        if (!StringUtils.hasText(e.getBsnId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "业务单据ID必填");
        }
        if (!StringUtils.hasText(e.getAuditFlag())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "审批结果必填");
        }
        if (!StringUtils.hasText(e.getId())) {
            e.setId(UUID.randomUUID().toString().replace("-", ""));
        }
        if (e.getCreateDate() == null) {
            e.setCreateDate(LocalDateTime.now());
        }
        return super.save(e);
    }
}
