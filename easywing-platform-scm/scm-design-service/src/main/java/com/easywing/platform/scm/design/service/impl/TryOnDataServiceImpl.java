package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.TryOnData;
import com.easywing.platform.scm.design.mapper.TryOnDataMapper;
import com.easywing.platform.scm.design.service.TryOnDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 试穿数据 服务实现
 * <p>
 * 覆盖 save，植入试穿人员与合体度评价必填校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TryOnDataServiceImpl extends ServiceImpl<TryOnDataMapper, TryOnData> implements TryOnDataService {

    @Override
    public boolean save(TryOnData entity) {
        if (!StringUtils.hasText(entity.getTryOnUser())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "试穿人员(TryOnUser)必填");
        }
        if (!StringUtils.hasText(entity.getTryOnEffect())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "合体度评价(TryOnEffect)必填");
        }
        return super.save(entity);
    }
}
