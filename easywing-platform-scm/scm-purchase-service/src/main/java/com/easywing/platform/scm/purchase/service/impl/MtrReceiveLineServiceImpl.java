package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.MtrReceiveLine;
import com.easywing.platform.scm.purchase.mapper.MtrReceiveLineMapper;
import com.easywing.platform.scm.purchase.service.MtrReceiveLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 收货明细 服务实现
 * <p>
 * 覆盖 save，植入收货单头必填与实收数量校验（>0 且不超过订单数量）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrReceiveLineServiceImpl extends ServiceImpl<MtrReceiveLineMapper, MtrReceiveLine>
        implements MtrReceiveLineService {

    @Override
    public boolean save(MtrReceiveLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "收货单头(HeadId)必填");
        }
        Double takeQty = entity.getTakeQty();
        if (takeQty != null && takeQty <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "实收数量必须大于 0");
        }
        Double purchaseQty = entity.getPurchaseQty();
        if (takeQty != null && purchaseQty != null && takeQty > purchaseQty) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "实收数量不能超过订单数量");
        }
        return super.save(entity);
    }
}
