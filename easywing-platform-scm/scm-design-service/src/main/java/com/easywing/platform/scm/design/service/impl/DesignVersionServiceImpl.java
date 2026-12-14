package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DesignVersion;
import com.easywing.platform.scm.design.mapper.DesignVersionMapper;
import com.easywing.platform.scm.design.service.DesignVersionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 设计版本 服务实现
 * <p>
 * 版本时间线查询，快照/回滚编排见 {@code DesignServiceImpl}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignVersionServiceImpl
        extends ServiceImpl<DesignVersionMapper, DesignVersion>
        implements DesignVersionService {

    @Override
    public List<DesignVersion> listByDsId(String dsId) {
        if (!StringUtils.hasText(dsId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计档案(DsId)必填");
        }
        return list(new LambdaQueryWrapper<DesignVersion>()
                .eq(DesignVersion::getDsId, dsId)
                .orderByDesc(DesignVersion::getCreateDate));
    }

    @Override
    public DesignVersion getCurrent(String dsId) {
        return lambdaQuery()
                .eq(DesignVersion::getDsId, dsId)
                .eq(DesignVersion::getIsCurrent, true)
                .last("LIMIT 1")
                .one();
    }
}
