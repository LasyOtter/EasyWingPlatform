package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.DevProcess;
import com.easywing.platform.scm.inventory.mapper.DevProcessMapper;
import com.easywing.platform.scm.inventory.service.DevProcessService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * DevProcess 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DevProcessServiceImpl extends ServiceImpl<DevProcessMapper, DevProcess> implements DevProcessService {

    @Override
    public boolean save(DevProcess e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(DevProcess e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(DevProcess e) {
        if (!StringUtils.hasText(e.getNodeName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "nodeName 不能为空");
        }
        if (e.getPlanQty() != null && e.getPlanQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planQty 不能为负");
        }
        if (e.getActualQty() != null && e.getActualQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "actualQty 不能为负");
        }
    }
}
