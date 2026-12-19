package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.TakeDelivery;
import com.easywing.platform.scm.production.mapper.TakeDeliveryMapper;
import com.easywing.platform.scm.production.service.TakeDeliveryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 送货管理 服务实现
 * <p>
 * 覆盖 save，植入入库单必填与尺码数量非负校验，自动汇总 Qty_Total。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TakeDeliveryServiceImpl extends ServiceImpl<TakeDeliveryMapper, TakeDelivery>
        implements TakeDeliveryService {

    @Override
    public boolean save(TakeDelivery entity) {
        if (!StringUtils.hasText(entity.getPdcReserveStorageHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "入库单头(PdcReserveStorageHeadId)必填");
        }
        validateQty(entity);
        entity.setQtyTotal(sumQty(entity));
        return super.save(entity);
    }

    @Override
    public boolean updateById(TakeDelivery entity) {
        validateQty(entity);
        entity.setQtyTotal(sumQty(entity));
        return super.updateById(entity);
    }

    private void validateQty(TakeDelivery e) {
        if (e.getQtyXS() != null && e.getQtyXS() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyS() != null && e.getQtyS() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyM() != null && e.getQtyM() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyL() != null && e.getQtyL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyXL() != null && e.getQtyXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyXXL() != null && e.getQtyXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyXXXL() != null && e.getQtyXXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyXXXXL() != null && e.getQtyXXXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyXXXXXL() != null && e.getQtyXXXXXL() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
        if (e.getQtyFreeSize() != null && e.getQtyFreeSize() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货数量不可为负");
        }
    }

    private Double sumQty(TakeDelivery e) {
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
