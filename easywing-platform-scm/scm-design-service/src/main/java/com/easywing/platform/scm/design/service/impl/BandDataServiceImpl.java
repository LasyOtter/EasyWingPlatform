package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.BandData;
import com.easywing.platform.scm.design.mapper.BandDataMapper;
import com.easywing.platform.scm.design.service.BandDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 波段数据 服务实现
 * <p>
 * 必填：dsBand/itemBand。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BandDataServiceImpl
        extends ServiceImpl<BandDataMapper, BandData>
        implements BandDataService {

    @Override
    public boolean save(BandData entity) {
        if (!StringUtils.hasText(entity.getDsBand()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsBand必填");
        if (!StringUtils.hasText(entity.getItemBand()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "itemBand必填");
        return super.save(entity);
    }
}
