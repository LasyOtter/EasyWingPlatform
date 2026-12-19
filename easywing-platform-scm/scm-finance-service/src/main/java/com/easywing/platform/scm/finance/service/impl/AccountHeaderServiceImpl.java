package com.easywing.platform.scm.finance.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.finance.client.PurchaseVendorClient;
import com.easywing.platform.scm.finance.entity.AccountHeader;
import com.easywing.platform.scm.finance.mapper.AccountHeaderMapper;
import com.easywing.platform.scm.finance.service.AccountHeaderService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 应付账款 服务实现
 * <p>
 * CheckNo唯一，VdCode必填；verify/close 操作。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AccountHeaderServiceImpl extends ServiceImpl<AccountHeaderMapper, AccountHeader>
        implements AccountHeaderService {

    private final PurchaseVendorClient vendorClient;

    public AccountHeaderServiceImpl(PurchaseVendorClient vendorClient) {
        this.vendorClient = vendorClient;
    }

    @Override
    public boolean save(AccountHeader entity) {
        if (!StringUtils.hasText(entity.getVdCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商编码(VdCode)必填");
        }
        if (StringUtils.hasText(entity.getCheckNo())) {
            boolean dup = lambdaQuery()
                    .eq(AccountHeader::getCheckNo, entity.getCheckNo())
                    .exists();
            if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "核销单号已存在: " + entity.getCheckNo());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(AccountHeader entity) {
        if (StringUtils.hasText(entity.getCheckNo())) {
            boolean dup = lambdaQuery()
                    .eq(AccountHeader::getCheckNo, entity.getCheckNo())
                    .ne(AccountHeader::getHeadId, entity.getHeadId())
                    .exists();
            if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "核销单号已存在: " + entity.getCheckNo());
        }
        return super.updateById(entity);
    }

    @Override
    public void verify(String id, String checkNo) {
        if (!StringUtils.hasText(checkNo)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "核销单号(CheckNo)必填");
        }
        AccountHeader h = getOrThrow(id);
        if (StringUtils.hasText(h.getCheckNo())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已核销，不可重复操作");
        }
        lambdaUpdate()
                .eq(AccountHeader::getHeadId, id)
                .set(AccountHeader::getCheckNo, checkNo)
                .update();
    }

    @Override
    public void close(String id) {
        getOrThrow(id);
        // 关闭：用 Att1 存状态，标记 CLOSED
        lambdaUpdate()
                .eq(AccountHeader::getHeadId, id)
                .set(AccountHeader::getAtt1, CANCELLED)
                .update();
    }

    /** 合同状态存 Att4：SIGNED=已签订 / TERMINATED=已终止 */
    private static final String SIGNED = "SIGNED";

    private static final String TERMINATED = "TERMINATED";

    @Override
    public void sign(String id) {
        AccountHeader h = getOrThrow(id);
        if (SIGNED.equals(h.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "合同已签订");
        }
        if (TERMINATED.equals(h.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已终止合同不可再签订");
        }
        if (!StringUtils.hasText(h.getVdCode())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "供应商编码(VdCode)无效，不可签订");
        }
        if (!StringUtils.hasText(h.getCheckAmt()) || Double.parseDouble(h.getCheckAmt()) <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "核对金额(CheckAmt)必须大于0方可签订");
        }
        // 校验供应商启用状态（Feign 采购服务 /vendors）
        var remote = vendorClient.list();
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "供应商状态查询失败: " + remote.getMessage());
        }
        boolean vendorOk = false;
        if (remote.getData() instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> m
                        && h.getVdCode().equals(m.get("vdCode"))
                        && Boolean.TRUE.equals(m.get("isEnabled"))) {
                    vendorOk = true;
                    break;
                }
            }
        }
        if (!vendorOk) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "供应商不存在或已停用，不可签订");
        }
        lambdaUpdate()
                .eq(AccountHeader::getHeadId, id)
                .set(AccountHeader::getAtt4, SIGNED)
                .update();
    }

    @Override
    public void terminate(String id, String reason) {
        AccountHeader h = getOrThrow(id);
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "终止原因必填");
        }
        if (TERMINATED.equals(h.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "合同已终止");
        }
        if (!SIGNED.equals(h.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已签订合同可终止");
        }
        lambdaUpdate()
                .eq(AccountHeader::getHeadId, id)
                .set(AccountHeader::getAtt4, TERMINATED)
                .set(AccountHeader::getAtt5, reason)
                .update();
    }

    private AccountHeader getOrThrow(String id) {
        AccountHeader h = getById(id);
        if (h == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "应付账款不存在: " + id);
        return h;
    }
}
