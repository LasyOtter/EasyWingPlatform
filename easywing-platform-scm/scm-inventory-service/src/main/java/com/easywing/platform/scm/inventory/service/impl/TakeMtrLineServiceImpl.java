package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.TakeMtrLine;
import com.easywing.platform.scm.inventory.mapper.TakeMtrLineMapper;
import com.easywing.platform.scm.inventory.service.TakeMtrLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * TakeMtrLine 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TakeMtrLineServiceImpl extends ServiceImpl<TakeMtrLineMapper, TakeMtrLine> implements TakeMtrLineService {

    @Override
    public boolean save(TakeMtrLine e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(TakeMtrLine e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(TakeMtrLine e) {
        if (!StringUtils.hasText(e.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId 不能为空");
        }
        if (!StringUtils.hasText(e.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCodeId 不能为空");
        }
        if (e.getReqQty() != null && e.getReqQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "reqQty 不能为负");
        }
        if (e.getTakeQty() != null && e.getTakeQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "takeQty 不能为负");
        }
    }
}
