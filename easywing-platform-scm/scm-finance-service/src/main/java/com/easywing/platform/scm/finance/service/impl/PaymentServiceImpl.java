package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.finance.entity.Payment;
import com.easywing.platform.scm.finance.mapper.PaymentMapper;
import com.easywing.platform.scm.finance.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 付款管理 服务实现
 * <p>
 * PaymentNo 唯一，PayAmt > 0。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PaymentServiceImpl
        extends ServiceImpl<PaymentMapper, Payment>
        implements PaymentService {

    @Override
    public boolean save(Payment entity) {
        if (!StringUtils.hasText(entity.getPaymentNo())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "付款单号(PaymentNo)必填");
        }
        if (entity.getPayAmt() == null || entity.getPayAmt() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "付款金额(PayAmt)必须大于0");
        }
        boolean dup = lambdaQuery()
                .eq(Payment::getPaymentNo, entity.getPaymentNo()).exists();
        if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                "付款单号已存在: " + entity.getPaymentNo());
        return super.save(entity);
    }

    @Override
    public boolean updateById(Payment entity) {
        if (entity.getPayAmt() != null && entity.getPayAmt() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "付款金额(PayAmt)必须大于0");
        }
        if (StringUtils.hasText(entity.getPaymentNo())) {
            boolean dup = lambdaQuery()
                    .eq(Payment::getPaymentNo, entity.getPaymentNo())
                    .ne(Payment::getId, entity.getId()).exists();
            if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "付款单号已存在: " + entity.getPaymentNo());
        }
        return super.updateById(entity);
    }

    @Override
    public void register(Payment payment) {
        save(payment);
    }
}
