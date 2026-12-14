package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.StorageReturnHeader;
import com.easywing.platform.scm.production.entity.StorageReturnLine;
import com.easywing.platform.scm.production.mapper.StorageReturnHeaderMapper;
import com.easywing.platform.scm.production.mapper.StorageReturnLineMapper;
import com.easywing.platform.scm.production.service.StorageReturnLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;

/**
 * 退货明细 服务实现（Task 53）
 * <p>
 * 退货单头必填、尺码非负校验，自动汇总 Qty_Total；
 * 单据已出库（OUTBOUNDED/COMPLETED）后行锁定。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageReturnLineServiceImpl extends ServiceImpl<StorageReturnLineMapper, StorageReturnLine>
        implements StorageReturnLineService {

    private static final String OUTBOUNDED = "OUTBOUNDED";
    private static final String COMPLETED = "COMPLETED";

    private final StorageReturnHeaderMapper headerMapper;

    public StorageReturnLineServiceImpl(StorageReturnHeaderMapper headerMapper) {
        this.headerMapper = headerMapper;
    }

    @Override
    public boolean save(StorageReturnLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "退货单头(HeadId)必填");
        }
        validateQty(entity);
        entity.setQtyTotal(sumQty(entity));
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageReturnLine entity) {
        validateQty(entity);
        entity.setQtyTotal(sumQty(entity));
        checkHeaderLocked(entity.getHeadId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        StorageReturnLine line = getById(id);
        if (line == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货明细不存在: " + id);
        }
        checkHeaderLocked(line.getHeadId());
        return super.removeById(id);
    }

    private void validateQty(StorageReturnLine e) {
        if (e.getQtyXS() != null && e.getQtyXS() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyS() != null && e.getQtyS() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyM() != null && e.getQtyM() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyL() != null && e.getQtyL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyXL() != null && e.getQtyXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyXXL() != null && e.getQtyXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyXXXL() != null && e.getQtyXXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyXXXXL() != null && e.getQtyXXXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyXXXXXL() != null && e.getQtyXXXXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
        if (e.getQtyFreeSize() != null && e.getQtyFreeSize() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量不可为负");
        }
    }

    private double sumQty(StorageReturnLine e) {
        double sum = 0;
        if (e.getQtyXS() != null) sum += e.getQtyXS();
        if (e.getQtyS() != null) sum += e.getQtyS();
        if (e.getQtyM() != null) sum += e.getQtyM();
        if (e.getQtyL() != null) sum += e.getQtyL();
        if (e.getQtyXL() != null) sum += e.getQtyXL();
        if (e.getQtyXXL() != null) sum += e.getQtyXXL();
        if (e.getQtyXXXL() != null) sum += e.getQtyXXXL();
        if (e.getQtyXXXXL() != null) sum += e.getQtyXXXXL();
        if (e.getQtyXXXXXL() != null) sum += e.getQtyXXXXXL();
        if (e.getQtyFreeSize() != null) sum += e.getQtyFreeSize();
        return sum;
    }

    private void checkHeaderLocked(String headId) {
        if (!StringUtils.hasText(headId)) {
            return;
        }
        StorageReturnHeader header = headerMapper.selectById(headId);
        if (header != null && (OUTBOUNDED.equals(header.getAtt4())
                || COMPLETED.equals(header.getAtt4()))) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "退货单已出库，明细不可编辑");
        }
    }
}
