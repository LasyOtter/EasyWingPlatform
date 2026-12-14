package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.QtyCheckLine;
import com.easywing.platform.scm.inventory.mapper.QtyCheckLineMapper;
import com.easywing.platform.scm.inventory.service.QtyCheckLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 盘点明细 服务实现
 * <p>
 * 覆盖 save，植入盘点单头必填与实盘数量非负校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QtyCheckLineServiceImpl extends ServiceImpl<QtyCheckLineMapper, QtyCheckLine>
        implements QtyCheckLineService {

    @Override
    public boolean save(QtyCheckLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "盘点单头(HeadId)必填");
        }
        if (entity.getInQty() != null && entity.getInQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "实盘数量不可为负");
        }
        return super.save(entity);
    }
}
