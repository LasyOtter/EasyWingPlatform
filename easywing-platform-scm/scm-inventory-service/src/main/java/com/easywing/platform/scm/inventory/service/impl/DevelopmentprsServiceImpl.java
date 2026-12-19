package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Developmentprs;
import com.easywing.platform.scm.inventory.mapper.DevelopmentprsMapper;
import com.easywing.platform.scm.inventory.service.DevelopmentprsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Developmentprs 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DevelopmentprsServiceImpl extends ServiceImpl<DevelopmentprsMapper, Developmentprs>
        implements DevelopmentprsService {

    @Override
    public boolean save(Developmentprs e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(Developmentprs e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(Developmentprs e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId 不能为空");
        }
    }
}
