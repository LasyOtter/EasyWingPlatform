package com.easywing.platform.scm.finance.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.client.ProductionReturnClient;
import com.easywing.platform.scm.finance.entity.PrePayHeader;
import com.easywing.platform.scm.finance.entity.PrePayLine;
import com.easywing.platform.scm.finance.mapper.PrePayHeaderMapper;
import com.easywing.platform.scm.finance.service.PrePayHeaderService;
import com.easywing.platform.scm.finance.service.PrePayLineService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预付款 服务实现
 * <p>
 * NumNo唯一，VdCode必填；submit/approve 状态机（状态存 Att4 文本字段）。
 * 退货结算（Task 86）：关联退货单时校验退款账号、明细退款金额必填，退款合计不得大于退货金额（Feign 查生产服务）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PrePayHeaderServiceImpl extends ServiceImpl<PrePayHeaderMapper, PrePayHeader>
        implements PrePayHeaderService {

    private final PrePayLineService lineService;
    private final ProductionReturnClient productionReturnClient;

    public PrePayHeaderServiceImpl(PrePayLineService lineService, ProductionReturnClient productionReturnClient) {
        this.lineService = lineService;
        this.productionReturnClient = productionReturnClient;
    }

    @Override
    public boolean save(PrePayHeader entity) {
        if (!StringUtils.hasText(entity.getNumNo())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "预付款单号(NumNo)必填");
        }
        if (!StringUtils.hasText(entity.getVdCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商编码(VdCode)必填");
        }
        boolean dup =
                lambdaQuery().eq(PrePayHeader::getNumNo, entity.getNumNo()).exists();
        if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "预付款单号已存在: " + entity.getNumNo());
        if (!StringUtils.hasText(entity.getAtt4())) {
            entity.setAtt4(DRAFT);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(PrePayHeader entity) {
        if (StringUtils.hasText(entity.getNumNo())) {
            boolean dup = lambdaQuery()
                    .eq(PrePayHeader::getNumNo, entity.getNumNo())
                    .ne(PrePayHeader::getHeadId, entity.getHeadId())
                    .exists();
            if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "预付款单号已存在: " + entity.getNumNo());
        }
        return super.updateById(entity);
    }

    @Override
    public void submit(String id) {
        PrePayHeader h = getOrThrow(id);
        // 存量数据 Att4 可能为空，按草稿兼容
        if (StringUtils.hasText(h.getAtt4()) && !DRAFT.equals(h.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "只有草稿状态可提交");
        }
        // 退货结算提交前校验（仅当关联了退货单时生效）
        if (StringUtils.hasText(h.getReturnId())) {
            validateReturnSettlement(h);
        }
        lambdaUpdate()
                .eq(PrePayHeader::getHeadId, id)
                .set(PrePayHeader::getAtt4, PENDING)
                .update();
    }

    /** Task 86：供应商/退款账号/退款金额必填，且退款合计不得大于退货金额 */
    private void validateReturnSettlement(PrePayHeader h) {
        if (!StringUtils.hasText(h.getVdCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商编码(VdCode)必填");
        }
        if (!StringUtils.hasText(h.getRefundAccount())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "退款账号(RefundAccount)必填");
        }
        List<PrePayLine> lines = lineService
                .lambdaQuery()
                .eq(PrePayLine::getHeadId, h.getHeadId())
                .list();
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货结算单至少包含一条退款明细");
        }
        BigDecimal refundTotal = BigDecimal.ZERO;
        for (PrePayLine l : lines) {
            if (l.getPrePayAmt() == null || l.getPrePayAmt().signum() <= 0) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退款金额(PrePayAmt)须大于0");
            }
            refundTotal = refundTotal.add(l.getPrePayAmt());
        }
        Result<Object> remote = productionReturnClient.detail(h.getReturnId());
        if (remote == null || !remote.isSuccess()) {
            throw new BizException(
                    ErrorCode.OPERATION_NOT_ALLOWED,
                    "退货金额校验失败(生产服务不可用): " + (remote == null ? "无响应" : remote.getMessage()));
        }
        BigDecimal returnAmt = extractAmount(remote.getData(), "totalReturnAmt");
        if (returnAmt == null) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货单缺少退货金额(TotalReturnAmt)，无法结算");
        }
        if (refundTotal.compareTo(returnAmt) > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退款金额 " + refundTotal + " 不得大于退货金额 " + returnAmt);
        }
    }

    /** Feign 反序列化后 data 为 Map，取数值字段（totalReturnAmt） */
    private BigDecimal extractAmount(Object data, String field) {
        if (data instanceof Map<?, ?> map && map.get(field) instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        return null;
    }

    @Override
    public void approve(String id) {
        PrePayHeader h = getOrThrow(id);
        if (!PENDING.equals(h.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "只有待审核状态可审核通过");
        }
        lambdaUpdate()
                .eq(PrePayHeader::getHeadId, id)
                .set(PrePayHeader::getAtt4, APPROVED)
                .update();
    }

    private PrePayHeader getOrThrow(String id) {
        PrePayHeader h = getById(id);
        if (h == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预付款单不存在: " + id);
        return h;
    }
}
