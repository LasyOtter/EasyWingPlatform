package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.mapper.TransactionMapper;
import com.easywing.platform.scm.inventory.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 库存交易流水 服务实现（Task 58）
 * <p>
 * 流水类型/物料必填，数量非0（正=入库、负=出库/冲红）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TransactionServiceImpl extends ServiceImpl<TransactionMapper, Transaction>
        implements TransactionService {

    @Override
    public boolean save(Transaction entity) {
        if (!StringUtils.hasText(entity.getTransactionType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "流水类型(TransactionType)必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (entity.getTransactionQty() == null || entity.getTransactionQty() == 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "流水数量不可为0");
        }
        return super.save(entity);
    }
}
