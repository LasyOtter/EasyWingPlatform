package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DevBomLine;
import com.easywing.platform.scm.design.mapper.DevBomLineMapper;
import com.easywing.platform.scm.design.service.DevBomLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * BOM明细 服务实现
 * <p>
 * 覆盖 CRUD，植入用量/损耗非负与「同一 BOM 头下物料唯一」校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DevBomLineServiceImpl extends ServiceImpl<DevBomLineMapper, DevBomLine> implements DevBomLineService {

    @Override
    public boolean save(DevBomLine entity) {
        validateUseNum(entity);
        validateUnique(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(DevBomLine entity) {
        validateUseNum(entity);
        validateUnique(entity);
        return super.updateById(entity);
    }

    /** 用量/损耗非负 */
    private void validateUseNum(DevBomLine e) {
        if (e.getUseNum() != null && e.getUseNum() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "用量不可为负");
        }
        if (e.getWastage() != null && e.getWastage() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "损耗不可为负");
        }
    }

    /** 同一 BOM 头下物料唯一（排除自身） */
    private void validateUnique(DevBomLine e) {
        if (!StringUtils.hasText(e.getHeadId()) || !StringUtils.hasText(e.getMtrCodeId())) {
            return;
        }
        LambdaQueryWrapper<DevBomLine> q = new LambdaQueryWrapper<>();
        q.eq(DevBomLine::getHeadId, e.getHeadId())
         .eq(DevBomLine::getMtrCodeId, e.getMtrCodeId());
        if (StringUtils.hasText(e.getLineId())) {
            q.ne(DevBomLine::getLineId, e.getLineId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该 BOM 下物料已存在");
        }
    }
}
