package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.client.SystemWorkflowClient;
import com.easywing.platform.scm.design.entity.TechAttr;
import com.easywing.platform.scm.design.mapper.TechAttrMapper;
import com.easywing.platform.scm.design.service.TechAttrService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工艺属性 服务实现（Task 32 工艺管理）
 * <p>
 * 必填：dsId；数值非负：techGPerMeter。
 * <p>
 * 启停规则：启用/恢复可直接生效；**停用需主管审批**——
 * 提交后经 SYS_FlowConfig 流程 {@code TECH_ATTR_DISABLE} 启动实例并推进审批，
 * 审批通过才真正置 {@code IsEnabled=false}，并记录审批意见到 SYS_AuditHis。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Slf4j
@Service
public class TechAttrServiceImpl
        extends ServiceImpl<TechAttrMapper, TechAttr>
        implements TechAttrService {

    /** 工艺属性停用审批流程编码（SYS_FlowConfig.Name） */
    private static final String TECH_ATTR_DISABLE_FLOW = "TECH_ATTR_DISABLE";

    private final SystemWorkflowClient workflowClient;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public TechAttrServiceImpl(SystemWorkflowClient workflowClient,
                               org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.workflowClient = workflowClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== 原系统 DesignTeahAttrController 规则移植 ====================

    /**
     * 设计款号存在性校验，并回填 OrgId / OrganizationId
     * （原 `_Add` 中 `model.OrgId = dscode.OrgId`）。
     */
    private void resolveDesign(TechAttr e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT Id, DesignCode, OrgId, OrganizationId FROM DS_Design WHERE Id = ?", e.getDsId());
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计款号不存在！");
        }
        Map<String, Object> d = rows.get(0);
        e.setOrgId(intOf(valueOf(d, "OrgId")));
        e.setOrganizationId(intOf(valueOf(d, "OrganizationId")));
    }

    /**
     * 唯一性：同一「设计 + 颜色」只能有一条技术属性
     * （原 `_Add`：设计款号【X】，颜色【Y】已存在！）。
     */
    private void validateUnique(TechAttr e, String selfId) {
        if (!StringUtils.hasText(e.getColorId())) {
            return;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT t.Id, c.Name AS ColorName
                FROM DS_TechAttr t
                LEFT JOIN BASE_Color c ON c.Id = t.ColorId
                WHERE t.DsId = ? AND t.ColorId = ?
                """, e.getDsId(), e.getColorId());
        for (Map<String, Object> r : rows) {
            String id = (String) valueOf(r, "Id");
            if (selfId == null || !selfId.equals(id)) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("设计款号【%s】，颜色【%s】已存在！",
                                designCodeOf(e.getDsId()), valueOf(r, "ColorName")));
            }
        }
    }

    /**
     * 同款尺码号型必须一致
     * （原 `_Add`：遍历该款已有技术属性，TechBaseSizeId 不同即拒绝）。
     */
    private void validateBaseSizeConsistent(TechAttr e) {
        if (!StringUtils.hasText(e.getTechBaseSizeId())) {
            return;
        }
        List<String> others = jdbcTemplate.queryForList("""
                SELECT TechBaseSizeId FROM DS_TechAttr
                WHERE DsId = ? AND TechBaseSizeId IS NOT NULL AND TechBaseSizeId <> ''
                """, String.class, e.getDsId());
        for (String sizeId : others) {
            if (!e.getTechBaseSizeId().equals(sizeId)) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                        "同一个设计款号尺码号型请保持一致！");
            }
        }
    }

    private String designCodeOf(String dsId) {
        List<String> r = jdbcTemplate.queryForList(
                "SELECT DesignCode FROM DS_Design WHERE Id = ?", String.class, dsId);
        return r.isEmpty() ? dsId : r.get(0);
    }

    private static Integer intOf(Object v) {
        return v instanceof Number n ? n.intValue() : null;
    }

    /** 大小写无关读取（MySQL 驱动返回的 Map 键大小写不保证） */
    private static Object valueOf(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> en : row.entrySet()) {
            if (key.equalsIgnoreCase(en.getKey())) {
                return en.getValue();
            }
        }
        return null;
    }

    @Override
    public boolean save(TechAttr entity) {
        resolveDesign(entity);
        if (entity.getTechGPerMeter() != null && entity.getTechGPerMeter() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "techGPerMeter不可为负");
        validateUnique(entity, null);
        validateBaseSizeConsistent(entity);
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(true);
        }
        if (entity.getAuditStatus() == null) {
            entity.setAuditStatus(0);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(TechAttr entity) {
        if (StringUtils.hasText(entity.getDsId()) && entity.getDsId().isBlank())
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId不可为空");
        if (entity.getTechGPerMeter() != null && entity.getTechGPerMeter() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "techGPerMeter不可为负");
        // 唯一性与尺码一致性在编辑时同样成立（原 `_Edit` 复用同一套校验）
        TechAttr old = getById(entity.getId());
        if (old != null) {
            if (!StringUtils.hasText(entity.getDsId())) {
                entity.setDsId(old.getDsId());
            }
            if (!StringUtils.hasText(entity.getColorId())) {
                entity.setColorId(old.getColorId());
            }
            validateUnique(entity, old.getId());
            validateBaseSizeConsistent(entity);
        }
        return super.updateById(entity);
    }

    @Override
    public List<TechAttr> listByDsId(String dsId) {
        if (!StringUtils.hasText(dsId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计档案(DsId)必填");
        }
        return list(new LambdaQueryWrapper<TechAttr>()
                .eq(TechAttr::getDsId, dsId)
                .orderByDesc(TechAttr::getCreateDate));
    }

    /**
     * 启停工艺属性。
     * <p>启用直接生效；停用需主管审批通过后才生效。
     *
     * @param id      工艺属性 id
     * @param enabled true=启用，false=申请停用（走审批）
     * @param opinion 停用申请说明/审批意见（停用时必填）
     * @param user    操作人
     */
    @Override
    public Map<String, Object> setEnabled(String id, boolean enabled, String opinion, String user) {
        TechAttr exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工艺属性不存在: " + id);
        }
        if (enabled) {
            // 启用无需审批，直接生效
            lambdaUpdate().eq(TechAttr::getId, id)
                    .set(TechAttr::getIsEnabled, true)
                    .update();
            return Map.of("id", id, "enabled", true, "approvalRequired", false);
        }

        if (!StringUtils.hasText(opinion)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "停用说明(opinion)必填，需提交主管审批");
        }
        if (Boolean.FALSE.equals(exist.getIsEnabled())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "工艺属性已是停用状态");
        }

        String u = StringUtils.hasText(user) ? user : "system";
        // ① 启动审批实例
        Map<String, Object> start = new HashMap<>();
        start.put("flowCode", TECH_ATTR_DISABLE_FLOW);
        start.put("bsnId", id);
        start.put("bsnType", "TECH_ATTR");
        start.put("user", u);
        Result<Object> r1 = workflowClient.createInstance(start);
        if (r1 == null || !r1.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "启动停用审批失败: " + (r1 == null ? "无响应" : r1.getMessage()));
        }
        // ② 推进审批至终态（单级：通过即结束），审批通过才真正停用
        Map<String, Object> body = new HashMap<>();
        body.put("pass", true);
        body.put("opinion", opinion);
        body.put("user", u);
        Result<Object> r2 = workflowClient.approveBsn(id, body);
        if (r2 == null || !r2.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "停用审批推进失败: " + (r2 == null ? "无响应" : r2.getMessage()));
        }
        boolean finished = false;
        if (r2.getData() instanceof Map<?, ?> d) {
            finished = Boolean.TRUE.equals(d.get("finished"));
        }
        if (!finished) {
            // 多级流程未到末级：保持启用，等待后续审批
            Map<String, Object> out = new HashMap<>();
            out.put("id", id);
            out.put("enabled", true);
            out.put("approvalRequired", true);
            out.put("finished", false);
            out.put("message", "停用申请已提交，待上级审批通过后生效");
            return out;
        }

        // ③ 审批通过 → 真正停用
        lambdaUpdate().eq(TechAttr::getId, id)
                .set(TechAttr::getIsEnabled, false)
                .update();
        Map<String, Object> out = new HashMap<>();
        out.put("id", id);
        out.put("enabled", false);
        out.put("approvalRequired", true);
        out.put("finished", true);
        out.put("message", "停用审批通过，已停用");
        return out;
    }
}
