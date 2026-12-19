package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.BaseCapacityPlan;
import com.easywing.platform.scm.inventory.mapper.BaseCapacityPlanMapper;
import com.easywing.platform.scm.inventory.service.BaseCapacityPlanService;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 产能规划 服务实现（移植自原 {@code WARN/BaseCapacityPlanController}）
 * <p>
 * 原系统规则：
 * <ol>
 *   <li>工厂必须存在（原按 VdShortName 查 VD_Vendor，报「工厂简称【X】不存在！」）</li>
 *   <li>同工厂+季节+品类唯一（原 checkModel）</li>
 *   <li>**同季节+品类 AllotPer 合计不得超过 100%**（原详细报错含已填/本次/合计）</li>
 *   <li>仅待提交(0)/退回(2)可删除（原 {@code IsAuditUnStartOrBack}）</li>
 * </ol>
 * 新增默认 AuditStatus=0。编辑沿用同一套唯一性与占比校验（排除自身）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BaseCapacityPlanServiceImpl extends ServiceImpl<BaseCapacityPlanMapper, BaseCapacityPlan>
        implements BaseCapacityPlanService {

    private static final int AUDIT_UNSTART_OR_BACK_0 = 0;
    private static final int AUDIT_BACK = 2;

    private final com.easywing.platform.scm.inventory.mapper.InventoryLookupMapper lookupMapper;

    public BaseCapacityPlanServiceImpl(com.easywing.platform.scm.inventory.mapper.InventoryLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    private void validateRequiredAndNonNegative(BaseCapacityPlan e) {
        if (!StringUtils.hasText(e.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId 不能为空");
        }
        if (!StringUtils.hasText(e.getSeason())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "season 不能为空");
        }
        if (!StringUtils.hasText(e.getStyleType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "styleType 不能为空");
        }
        if (e.getMthCapacity() != null && e.getMthCapacity() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mthCapacity 不能为负");
        }
        if (e.getCapacityCoefficient() != null && e.getCapacityCoefficient() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "capacityCoefficient 不能为负");
        }
        if (e.getAllotPer() != null && e.getAllotPer() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "allotPer 不能为负");
        }
        if (e.getSeason() != null) {
            e.setSeason(e.getSeason().trim());
        }
    }

    private String vendorShortName(String vdId) {
        List<Map<String, Object>> rows = lookupMapper.selectVendorShortName(vdId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, String.format("工厂简称【%s】不存在！", vdId));
        }
        Map<String, Object> row = rows.get(0);
        Object v = row.containsKey("VdShortName") ? row.get("VdShortName") : row.get("vdshortname");
        return v == null ? "" : String.valueOf(v);
    }

    private String styleTypeName(String styleTypeId) {
        List<String> r = lookupMapper.selectStyleTypeName(styleTypeId);
        return r.isEmpty() ? styleTypeId : r.get(0);
    }

    private void validateUniqueAndAllot(BaseCapacityPlan e, String selfId) {
        List<Map<String, Object>> dup =
                lookupMapper.selectCapacityPlanDuplicates(e.getVdId(), e.getSeason(), e.getStyleType());
        for (Map<String, Object> r : dup) {
            Object id = r.get("Id") != null ? r.get("Id") : r.get("id");
            if (selfId == null || !selfId.equals(String.valueOf(id))) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format(
                                "工厂【%s】，季节【%s】，品类【%s】已存在，不可重复添加！",
                                vendorShortName(e.getVdId()), e.getSeason(), styleTypeName(e.getStyleType())));
            }
        }

        double allotPer = e.getAllotPer() == null ? 0d : e.getAllotPer();
        Double existed = lookupMapper.selectOtherAllotPerSum(e.getSeason(), e.getStyleType(), selfId);
        double already = existed == null ? 0d : existed;
        if (already + allotPer > 100d) {
            double total = already + allotPer;
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION,
                    String.format(
                            "季节【%s】，品类【%s】，已填写分配占比【%s%%】，当前填写分配占比为【%s%%】，合计后总分配占比为【%s%%】，其分配占比总和不能超过100%%",
                            e.getSeason(),
                            styleTypeName(e.getStyleType()),
                            fmtPct(already),
                            fmtPct(allotPer),
                            fmtPct(total)));
        }
    }

    private static String fmtPct(double v) {
        if (v == Math.rint(v)) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    @Override
    public boolean save(BaseCapacityPlan e) {
        validateRequiredAndNonNegative(e);
        vendorShortName(e.getVdId());
        validateUniqueAndAllot(e, null);
        if (e.getAuditStatus() == null) {
            e.setAuditStatus(AUDIT_UNSTART_OR_BACK_0);
        }
        return super.save(e);
    }

    @Override
    public boolean updateById(BaseCapacityPlan e) {
        BaseCapacityPlan old = getById(e.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        // 编辑同样校验工厂存在（原 _Edit)
        if (StringUtils.hasText(e.getVdId())) {
            vendorShortName(e.getVdId());
        } else {
            e.setVdId(old.getVdId());
        }
        if (!StringUtils.hasText(e.getSeason())) {
            e.setSeason(old.getSeason());
        }
        if (!StringUtils.hasText(e.getStyleType())) {
            e.setStyleType(old.getStyleType());
        }
        validateRequiredAndNonNegative(e);
        validateUniqueAndAllot(e, old.getId());
        e.setAuditStatus(old.getAuditStatus());
        return super.updateById(e);
    }

    @Override
    public boolean removeById(Serializable id) {
        BaseCapacityPlan old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        Integer st = old.getAuditStatus();
        if (!(st == null || st == AUDIT_UNSTART_OR_BACK_0 || st == AUDIT_BACK)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前审核状态不能删除！");
        }
        return super.removeById(id);
    }
}
