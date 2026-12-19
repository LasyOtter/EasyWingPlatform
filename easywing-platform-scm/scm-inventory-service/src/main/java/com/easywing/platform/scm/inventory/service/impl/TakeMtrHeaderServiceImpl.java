package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.TakeMtrHeader;
import com.easywing.platform.scm.inventory.mapper.TakeMtrHeaderMapper;
import com.easywing.platform.scm.inventory.service.TakeMtrHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * TakeMtrHeader 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TakeMtrHeaderServiceImpl extends ServiceImpl<TakeMtrHeaderMapper, TakeMtrHeader>
        implements TakeMtrHeaderService {

    @Override
    public boolean save(TakeMtrHeader e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(TakeMtrHeader e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(TakeMtrHeader e) {
        // 原 MTR/TakeMtr2 领料单不强制供应商：内部领料无 VdId，外部领用才带；
        // 早期模板把 vdId 误设为必填，已按原口径放开。
        if (!StringUtils.hasText(e.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "orderNum 不能为空");
        }
        if (lambdaQuery()
                .eq(TakeMtrHeader::getOrderNum, e.getOrderNum())
                .ne(e.getHeadId() != null, TakeMtrHeader::getHeadId, e.getHeadId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "orderNum 已存在");
        }
    }
}
