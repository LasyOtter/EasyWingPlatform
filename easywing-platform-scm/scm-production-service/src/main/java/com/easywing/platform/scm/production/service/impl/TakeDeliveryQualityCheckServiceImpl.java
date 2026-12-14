package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.TakeDeliveryQualityCheck;
import com.easywing.platform.scm.production.mapper.TakeDeliveryQualityCheckMapper;
import com.easywing.platform.scm.production.service.TakeDeliveryQualityCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 送货质检 服务实现
 * <p>
 * PdcTakeDeliveryId + CheckUser 必填，各缺陷数量不可为负。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TakeDeliveryQualityCheckServiceImpl
        extends ServiceImpl<TakeDeliveryQualityCheckMapper, TakeDeliveryQualityCheck>
        implements TakeDeliveryQualityCheckService {

    @Override
    public boolean save(TakeDeliveryQualityCheck entity) {
        if (!StringUtils.hasText(entity.getPdcTakeDeliveryId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "送货单(PdcTakeDeliveryId)必填");
        }
        if (!StringUtils.hasText(entity.getCheckUser())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "质检人员(CheckUser)必填");
        }
        validateQty(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(TakeDeliveryQualityCheck entity) {
        validateQty(entity);
        return super.updateById(entity);
    }

    private void validateQty(TakeDeliveryQualityCheck e) {
        if (e.getCheckQty() != null && e.getCheckQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "质检数量不可为负");
        if (e.getDefectiveQty() != null && e.getDefectiveQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "次品数量不可为负");
        if (e.getMtrDefectiveQty() != null && e.getMtrDefectiveQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "面辅料次品数量不可为负");
        if (e.getTechDefectiveQty() != null && e.getTechDefectiveQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "工艺次品数量不可为负");
        if (e.getTailorDefectiveQty() != null && e.getTailorDefectiveQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "裁剪次品数量不可为负");
        if (e.getPackDefectiveQty() != null && e.getPackDefectiveQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "包装次品数量不可为负");
    }
}
