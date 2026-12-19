package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.StorageOrderLine;
import com.easywing.platform.scm.production.mapper.StorageOrderLineMapper;
import com.easywing.platform.scm.production.service.StorageOrderLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 入库明细 服务实现
 * <p>
 * 覆盖 save/updateById：HeadId 必填，尺码数量非负，自动汇总 Qty_Total。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageOrderLineServiceImpl extends ServiceImpl<StorageOrderLineMapper, StorageOrderLine>
        implements StorageOrderLineService {

    @Override
    public boolean save(StorageOrderLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "入库单头(HeadId)必填");
        }
        validateQty(entity);
        entity.setQtyTotal(sumQty(entity));
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageOrderLine entity) {
        validateQty(entity);
        entity.setQtyTotal(sumQty(entity));
        return super.updateById(entity);
    }

    private void validateQty(StorageOrderLine e) {
        if (e.getQtyXS() != null && e.getQtyXS() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyS() != null && e.getQtyS() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyM() != null && e.getQtyM() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyL() != null && e.getQtyL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyXL() != null && e.getQtyXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyXXL() != null && e.getQtyXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyXXXL() != null && e.getQtyXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyXXXXL() != null && e.getQtyXXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyXXXXXL() != null && e.getQtyXXXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
        if (e.getQtyFreeSize() != null && e.getQtyFreeSize() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量不可为负");
    }

    private Double sumQty(StorageOrderLine e) {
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
}
