package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.VdMaterielCross;
import com.easywing.platform.scm.inventory.mapper.VdMaterielCrossMapper;
import com.easywing.platform.scm.inventory.service.VdMaterielCrossService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * VdMaterielCross 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class VdMaterielCrossServiceImpl extends ServiceImpl<VdMaterielCrossMapper, VdMaterielCross>
        implements VdMaterielCrossService {

    @Override
    public boolean save(VdMaterielCross e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(VdMaterielCross e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(VdMaterielCross e) {
        if (!StringUtils.hasText(e.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCodeId 不能为空");
        }
        if (!StringUtils.hasText(e.getVdMtrId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdMtrId 不能为空");
        }
        if (lambdaQuery()
                .eq(VdMaterielCross::getMtrCodeId, e.getMtrCodeId())
                .eq(VdMaterielCross::getVdMtrId, e.getVdMtrId())
                .ne(e.getId() != null, VdMaterielCross::getId, e.getId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "mtrCodeId+vdMtrId 组合已存在");
        }
    }
}
