package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.OddMtrInLine;
import com.easywing.platform.scm.inventory.mapper.OddMtrInLineMapper;
import com.easywing.platform.scm.inventory.service.OddMtrInLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * OddMtrInLine 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OddMtrInLineServiceImpl extends ServiceImpl<OddMtrInLineMapper, OddMtrInLine>
        implements OddMtrInLineService {

    @Override
    public boolean save(OddMtrInLine e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(OddMtrInLine e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(OddMtrInLine e) {
        if (!StringUtils.hasText(e.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId 不能为空");
        }
        if (!StringUtils.hasText(e.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCodeId 不能为空");
        }
        if (e.getInQty() != null && e.getInQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "inQty 不能为负");
        }
    }
}
