package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.QcCode;
import com.easywing.platform.scm.purchase.mapper.QcCodeMapper;
import com.easywing.platform.scm.purchase.service.QcCodeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 质控代码 服务实现
 * <p>
 * 必填：vdId/qcCode。
 * 唯一：qcCode。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QcCodeServiceImpl
        extends ServiceImpl<QcCodeMapper, QcCode>
        implements QcCodeService {

    @Override
    public boolean save(QcCode entity) {
        if (!StringUtils.hasText(entity.getVdId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId必填");
        if (!StringUtils.hasText(entity.getQcCode()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "qcCode必填");
        boolean exists = lambdaQuery().eq(QcCode::getQcCode, entity.getQcCode()).exists();
        if (exists) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "qcCode已存在: " + entity.getQcCode());
        return super.save(entity);
    }
}
