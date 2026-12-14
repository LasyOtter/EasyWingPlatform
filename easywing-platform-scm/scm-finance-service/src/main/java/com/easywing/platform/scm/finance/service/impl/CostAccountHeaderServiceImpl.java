package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import static com.easywing.platform.scm.common.constant.ScmStatus.*;
import com.easywing.platform.scm.finance.entity.CostAccountHeader;
import com.easywing.platform.scm.finance.mapper.CostAccountHeaderMapper;
import com.easywing.platform.scm.finance.service.CostAccountHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 采购结算单 服务实现
 * <p>
 * BillNo唯一，DesignCode必填；submit/approve/reject 状态机。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class CostAccountHeaderServiceImpl
        extends ServiceImpl<CostAccountHeaderMapper, CostAccountHeader>
        implements CostAccountHeaderService {

    @Override
    public boolean save(CostAccountHeader entity) {
        if (!StringUtils.hasText(entity.getBillNo())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "结算单号(BillNo)必填");
        }
        if (!StringUtils.hasText(entity.getDesignCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "款号(DesignCode)必填");
        }
        boolean exists = lambdaQuery()
                .eq(CostAccountHeader::getBillNo, entity.getBillNo())
                .exists();
        if (exists) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "结算单号已存在: " + entity.getBillNo());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(CostAccountHeader entity) {
        if (StringUtils.hasText(entity.getBillNo())) {
            boolean dup = lambdaQuery()
                    .eq(CostAccountHeader::getBillNo, entity.getBillNo())
                    .ne(CostAccountHeader::getHeadId, entity.getHeadId())
                    .exists();
            if (dup) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        "结算单号已存在: " + entity.getBillNo());
            }
        }
        return super.updateById(entity);
    }

    @Override
    public void submit(String id) {
        CostAccountHeader h = getOrThrow(id);
        if (!DRAFT.equals(h.getAuditFrom())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "只有草稿状态可提交");
        }
        lambdaUpdate().eq(CostAccountHeader::getHeadId, id)
                .set(CostAccountHeader::getAuditFrom, PENDING)
                .update();
    }

    @Override
    public void approve(String id, String approveUser) {
        CostAccountHeader h = getOrThrow(id);
        if (!PENDING.equals(h.getAuditFrom())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "只有待审核状态可审核通过");
        }
        lambdaUpdate().eq(CostAccountHeader::getHeadId, id)
                .set(CostAccountHeader::getAuditFrom, APPROVED)
                .update();
    }

    @Override
    public void reject(String id, String reason) {
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回原因必填");
        }
        CostAccountHeader h = getOrThrow(id);
        if (!PENDING.equals(h.getAuditFrom())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "只有待审核状态可驳回");
        }
        lambdaUpdate().eq(CostAccountHeader::getHeadId, id)
                .set(CostAccountHeader::getAuditFrom, REJECTED)
                .update();
    }

    private CostAccountHeader getOrThrow(String id) {
        CostAccountHeader h = getById(id);
        if (h == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "结算单不存在: " + id);
        return h;
    }
}

