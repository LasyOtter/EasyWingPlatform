package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.InvoiceInfo;
import com.easywing.platform.scm.purchase.mapper.InvoiceInfoMapper;
import com.easywing.platform.scm.purchase.service.InvoiceInfoService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 开票信息 服务实现
 * <p>
 * 必填：vdId/invoiceTitle。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class InvoiceInfoServiceImpl
        extends ServiceImpl<InvoiceInfoMapper, InvoiceInfo>
        implements InvoiceInfoService {

    @Override
    public boolean save(InvoiceInfo entity) {
        if (!StringUtils.hasText(entity.getVdId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId必填");
        if (!StringUtils.hasText(entity.getInvoiceTitle()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "invoiceTitle必填");
        return super.save(entity);
    }
}
