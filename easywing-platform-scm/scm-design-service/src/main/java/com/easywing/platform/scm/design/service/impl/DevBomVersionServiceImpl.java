package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DevBomVersion;
import com.easywing.platform.scm.design.mapper.DevBomVersionMapper;
import com.easywing.platform.scm.design.service.DevBomVersionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * BOM版本 服务实现
 * <p>
 * 版本列表查询，快照/生效编排见 {@code DevBomHeaderServiceImpl}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DevBomVersionServiceImpl
        extends ServiceImpl<DevBomVersionMapper, DevBomVersion>
        implements DevBomVersionService {

    @Override
    public List<DevBomVersion> listByHeadId(String headId) {
        if (!StringUtils.hasText(headId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "BOM头(HeadId)必填");
        }
        return list(new LambdaQueryWrapper<DevBomVersion>()
                .eq(DevBomVersion::getHeadId, headId)
                .orderByDesc(DevBomVersion::getCreateDate));
    }

    @Override
    public DevBomVersion getCurrent(String headId) {
        return lambdaQuery()
                .eq(DevBomVersion::getHeadId, headId)
                .eq(DevBomVersion::getIsCurrent, true)
                .last("LIMIT 1")
                .one();
    }
}
