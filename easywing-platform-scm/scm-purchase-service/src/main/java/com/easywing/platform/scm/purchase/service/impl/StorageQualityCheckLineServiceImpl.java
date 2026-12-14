package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.StorageQualityCheckHeader;
import com.easywing.platform.scm.purchase.entity.StorageQualityCheckLine;
import com.easywing.platform.scm.purchase.mapper.StorageQualityCheckHeaderMapper;
import com.easywing.platform.scm.purchase.mapper.StorageQualityCheckLineMapper;
import com.easywing.platform.scm.purchase.service.StorageQualityCheckLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;

/**
 * 采购质检行 服务实现（Task 52）
 * <p>
 * HeadId/MtrCodeId必填，数量非负，判定结果仅允许 PASS/FAIL；
 * 单据已提交判定（PASSED/FAILED）后行锁定。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageQualityCheckLineServiceImpl
        extends ServiceImpl<StorageQualityCheckLineMapper, StorageQualityCheckLine>
        implements StorageQualityCheckLineService {

    private static final String PASSED = "PASSED";
    private static final String FAILED = "FAILED";

    private final StorageQualityCheckHeaderMapper headerMapper;

    public StorageQualityCheckLineServiceImpl(StorageQualityCheckHeaderMapper headerMapper) {
        this.headerMapper = headerMapper;
    }

    @Override
    public boolean save(StorageQualityCheckLine entity) {
        validate(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageQualityCheckLine entity) {
        validate(entity);
        checkHeaderLocked(entity.getHeadId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        StorageQualityCheckLine line = getById(id);
        if (line == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购质检行不存在: " + id);
        }
        checkHeaderLocked(line.getHeadId());
        return super.removeById(id);
    }

    private void validate(StorageQualityCheckLine e) {
        if (!StringUtils.hasText(e.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "质检单(HeadId)必填");
        }
        if (!StringUtils.hasText(e.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (e.getCheckQty() != null && e.getCheckQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送检数量(CheckQty)不可为负");
        }
        if (e.getDefectiveQty() != null && e.getDefectiveQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "不良数量(DefectiveQty)不可为负");
        }
        if (StringUtils.hasText(e.getCheckStatus())
                && !StorageQualityCheckHeaderServiceImpl.CHECK_PASS.equals(e.getCheckStatus())
                && !StorageQualityCheckHeaderServiceImpl.CHECK_FAIL.equals(e.getCheckStatus())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "判定结果(CheckStatus)仅允许 PASS/FAIL");
        }
    }

    private void checkHeaderLocked(String headId) {
        if (!StringUtils.hasText(headId)) {
            return;
        }
        StorageQualityCheckHeader header = headerMapper.selectById(headId);
        if (header != null && (PASSED.equals(header.getAtt4()) || FAILED.equals(header.getAtt4()))) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "质检单已提交判定，质检行不可编辑");
        }
    }
}
