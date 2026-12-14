package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.BomMtrOutCheck;
import com.easywing.platform.scm.design.mapper.BomMtrOutCheckMapper;
import com.easywing.platform.scm.design.service.BomMtrOutCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * BOM物料出库校验 服务实现
 * <p>
 * 必填：dsId/mtrCodeId。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BomMtrOutCheckServiceImpl
        extends ServiceImpl<BomMtrOutCheckMapper, BomMtrOutCheck>
        implements BomMtrOutCheckService {

    @Override
    public boolean save(BomMtrOutCheck entity) {
        if (!StringUtils.hasText(entity.getDsId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        if (!StringUtils.hasText(entity.getMtrCodeId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCodeId必填");
        return super.save(entity);
    }
}
