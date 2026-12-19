package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.OddMtrInHeader;
import com.easywing.platform.scm.inventory.mapper.OddMtrInHeaderMapper;
import com.easywing.platform.scm.inventory.service.OddMtrInHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * OddMtrInHeader 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OddMtrInHeaderServiceImpl extends ServiceImpl<OddMtrInHeaderMapper, OddMtrInHeader>
        implements OddMtrInHeaderService {

    @Override
    public boolean save(OddMtrInHeader e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(OddMtrInHeader e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(OddMtrInHeader e) {
        if (!StringUtils.hasText(e.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId 不能为空");
        }
        if (!StringUtils.hasText(e.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "orderNum 不能为空");
        }
        if (lambdaQuery()
                .eq(OddMtrInHeader::getOrderNum, e.getOrderNum())
                .ne(e.getHeadId() != null, OddMtrInHeader::getHeadId, e.getHeadId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "orderNum 已存在");
        }
    }
}
