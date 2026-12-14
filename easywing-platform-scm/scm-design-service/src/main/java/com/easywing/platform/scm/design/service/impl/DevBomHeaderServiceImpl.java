package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.constant.HttpHeaders;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.design.client.SystemWorkflowClient;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import com.easywing.platform.scm.design.entity.DevBomLine;
import com.easywing.platform.scm.design.entity.DevBomVersion;
import com.easywing.platform.scm.design.mapper.DevBomHeaderMapper;
import com.easywing.platform.scm.design.service.DevBomHeaderService;
import com.easywing.platform.scm.design.service.DevBomLineService;
import com.easywing.platform.scm.design.service.DevBomVersionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BOM管理 服务实现
 * <p>
 * 覆盖 CRUD，植入关联设计必填、编制状态机（编制中→已提交→已生效）、删除保护、
 * BOM版本（Task 25）、BOM复制（Task 26）与BOM变更（Task 27）编排。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DevBomHeaderServiceImpl extends ServiceImpl<DevBomHeaderMapper, DevBomHeader> implements DevBomHeaderService {

    /** 变更审批中（Task 27 本地状态，SYS_FlowConfig 接入后由流程驱动） */
    private static final String CHANGE_PENDING = "CHANGE_PENDING";
    /** 历史版本 */
    private static final String HISTORY = "HISTORY";
    /** BOM 版本审批流程编码（=SYS_FlowConfig.Name） */
    private static final String BOM_VERSION_FLOW = "BOM_VERSION";

    private final DevBomLineService devBomLineService;
    private final DevBomVersionService versionService;
    private final ObjectMapper objectMapper;
    private final SystemWorkflowClient workflowClient;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public DevBomHeaderServiceImpl(DevBomLineService devBomLineService,
                                   DevBomVersionService versionService,
                                   ObjectMapper objectMapper,
                                   SystemWorkflowClient workflowClient,
                                   org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.devBomLineService = devBomLineService;
        this.versionService = versionService;
        this.objectMapper = objectMapper;
        this.workflowClient = workflowClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    /** 关联设计必填 */
    private void validateRequired(DevBomHeader e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DsId)必填");
        }
    }

    // ==================== 原系统 BomController 业务规则移植 ====================

    /**
     * 颜色校验（对应原 `_Add`/`_Edit` 中的两段检查）：
     * 颜色必须存在于 BASE_Color；已禁用（IsEnabled=0）的颜色不可使用。
     */
    private Map<String, Object> requireUsableColor(String colorId) {
        if (!StringUtils.hasText(colorId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "颜色(ColorId)必填");
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT Id, Name, Code, IsEnabled FROM BASE_Color WHERE Id = ?", colorId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    "请输入颜色后选择好对应的提示颜色，如没提示请确认您输入的颜色是否正确！");
        }
        Map<String, Object> c = rows.get(0);
        // MySQL 驱动对未加别名的列返回小写键（isenabled），此处大小写无关读取；
        // tinyint(1) 可能被映射为 Boolean 或数值，需同时兼容
        if (isFalse(valueOf(c, "IsEnabled"))) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "颜色已禁用，不可使用！");
        }
        return c;
    }

    /** 兼容 Boolean / 数值 / 字符串三种「假值」表示 */
    private static boolean isFalse(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean b) {
            return !b;
        }
        if (v instanceof Number n) {
            return n.intValue() == 0;
        }
        String s = String.valueOf(v).trim();
        return "0".equals(s) || "false".equalsIgnoreCase(s);
    }

    /** 大小写无关读取 Map（兼容 MySQL/H2 对列别名大小写的差异） */
    private static Object valueOf(Map<String, Object> row, String key) {
        if (row == null || key == null) {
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

    /**
     * 设计存在性校验，并把设计的 OrgId / OrganizationId 回填到 BOM 头
     * （对应原 `_Add` 中 `model.OrgId = ds.OrgId` 的赋值）。
     * <p>新系统 API 以 {@code dsId} 标识设计；原系统以 {@code DesignCode}，
     * 二者等价，此处按 {@code dsId} 查询以避免多一次往返。
     */
    private Map<String, Object> resolveDesign(String dsId, DevBomHeader target) {
        if (!StringUtils.hasText(dsId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DsId)必填");
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT Id, DesignCode, OrgId, OrganizationId FROM DS_Design WHERE Id = ?", dsId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计款号不存在");
        }
        Map<String, Object> ds = rows.get(0);
        target.setOrgId(intOf(valueOf(ds, "OrgId")));
        target.setOrganizationId(intOf(valueOf(ds, "OrganizationId")));
        return ds;
    }

    private static Integer intOf(Object v) {
        return v instanceof Number n ? n.intValue() : null;
    }

    /**
     * 唯一性校验：同一「设计 + 颜色 + 样板类别」只能有一条 BOM。
     * 对应原 `_Add`/`_Edit` 中的 checkModel 查询。
     */
    private void validateUnique(DevBomHeader e, String selfHeadId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT h.HeadId, c.Name AS ColorName
                FROM DS_DevBomHeader h
                LEFT JOIN BASE_Color c ON c.Id = h.ColorId
                WHERE h.DsId = ? AND h.ColorId = ? AND h.Category = ?
                """, e.getDsId(), e.getColorId(), e.getCategory());
        for (Map<String, Object> r : rows) {
            String headId = (String) valueOf(r, "HeadId");
            if (selfHeadId == null || !selfHeadId.equals(headId)) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("设计款号【%s】，颜色【%s】，样板类别【%s】已存在，不可重复添加！",
                                designCodeOf(e.getDsId()), valueOf(r, "ColorName"), e.getCategory()));
            }
        }
    }

    private String designCodeOf(String dsId) {
        List<String> r = jdbcTemplate.queryForList(
                "SELECT DesignCode FROM DS_Design WHERE Id = ?", String.class, dsId);
        return r.isEmpty() ? dsId : r.get(0);
    }

    /** 审核未开始或已驳回才允许编辑/删除（对应 `IsAuditUnStartOrBack`） */
    private void requireAuditEditable(DevBomHeader e, String action) {
        Integer st = e.getAuditStatus();
        // 0=未开始，3=已驳回 之外均不可操作
        if (st != null && st != 0 && st != 3) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前审核状态不能" + action + "！");
        }
    }

    /**
     * 是否仍是「编制中」。
     * <p>注意区分两套语义：原系统 {@code BomStatus} 存的是「开发/大货」业务形态，
     * 审批进度另存 {@code AuditStatus}（由 {@link #requireAuditEditable} 把关）；
     * 新系统的编制状态机用 DRAFT/PENDING/APPROVED。二者共存，
     * 只要 BomStatus 不是终止态（APPROVED/CANCELLED）即视为可编辑。
     */
    private boolean isEditable(DevBomHeader e) {
        String st = e.getBomStatus();
        return !ScmStatus.APPROVED.equals(st) && !ScmStatus.CANCELLED.equals(st);
    }

    /**
     * 大货 BOM 的下游占用校验（对应原 `_Del` / `_Edit` 中的首单预处理验证）：
     * 已下单（PO_ProductLine 存在）或已有未取消的首单预处理（PO_AutoProduct1）时禁止操作。
     *
     * @param action 用于消息：「删除」「更改颜色」
     */
    private void guardBigGoodsReference(DevBomHeader e, String action) {
        if (!BOM_STATUS_BULK.equals(e.getBomStatus())) {
            return;
        }
        List<Map<String, Object>> skc = jdbcTemplate.queryForList(
                "SELECT Id, ItemSkc FROM DS_ItemSkc WHERE DsId = ? AND ColorId = ?",
                e.getDsId(), e.getColorId());
        if (skc.isEmpty()) {
            return;
        }
        String skcId = (String) valueOf(skc.get(0), "Id");
        String itemSkc = (String) valueOf(skc.get(0), "ItemSkc");

        Integer ordered = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PO_ProductLine WHERE ItemSkcId = ?", Integer.class, skcId);
        if (ordered != null && ordered > 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    String.format("大货SKC【%s】已下单，不能%s！", itemSkc, action));
        }
        List<Map<String, Object>> ap = jdbcTemplate.queryForList(
                "SELECT ChangeStatus FROM PO_AutoProduct1 WHERE ItemSkcId = ?", skcId);
        if (!ap.isEmpty()) {
            Object cs = valueOf(ap.get(0), "ChangeStatus");
            if (!"已取消".equals(cs)) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                        String.format("大货SKC【%s】已有首单预处理，请取消下单或删除首单预处理后再%s！", itemSkc, action));
            }
        }
    }

    /**
     * 商品启用状态校验（对应原 `_Edit` 中遍历 DS_ItemSkc 检查 IsEnabled）：
     * 设计+颜色下所有关联 SKC 均已禁用时不可编辑。
     */
    private void guardSkcEnabled(String dsId, String colorId, String colorName) {
        // 用 COUNT 直接统计「启用」条数，避免 tinyint(1) 的 Java 类型在驱动间不一致
        Integer enabled = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM DS_ItemSkc WHERE DsId = ? AND ColorId = ? AND IsEnabled = 1",
                Integer.class, dsId, colorId);
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM DS_ItemSkc WHERE DsId = ? AND ColorId = ?",
                Integer.class, dsId, colorId);
        if (total == null || total == 0) {
            return;
        }
        if (enabled == null || enabled == 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    String.format("设计款号【%s】，颜色【%s】已禁用，不可编辑！", designCodeOf(dsId), colorName));
        }
    }

    /** 大货状态 BOM 的标识（原系统用中文「大货」/「开发」区分） */
    private static final String BOM_STATUS_BULK = "大货";

    /** 开发状态 BOM 的标识（原系统新建 BOM 的默认值） */
    private static final String BOM_STATUS_DEVELOP = "开发";

    /** 版本号递增：V1.9 -> V2.0，其余末位 +1 */
    private String nextVersionNo(String current) {
        if (!StringUtils.hasText(current)) {
            return "V1.0";
        }
        String[] parts = current.replace("V", "").split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        if (minor >= 9) {
            return "V" + (major + 1) + ".0";
        }
        return "V" + major + "." + (minor + 1);
    }

    /** 当前行明细 → JSON 快照 */
    private String snapshotLines(String headId) {
        try {
            List<DevBomLine> lines = devBomLineService.list(
                    new LambdaQueryWrapper<DevBomLine>().eq(DevBomLine::getHeadId, headId));
            return objectMapper.writeValueAsString(lines);
        } catch (JsonProcessingException ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "BOM行快照序列化失败: " + ex.getMessage());
        }
    }

    /** 最新版本号（含 DRAFT/HISTORY 全量版本） */
    private String latestVersionNo(String headId) {
        DevBomVersion latest = versionService.lambdaQuery()
                .eq(DevBomVersion::getHeadId, headId)
                .orderByDesc(DevBomVersion::getCreateDate)
                .last("LIMIT 1")
                .one();
        return latest == null ? null : latest.getVersionNo();
    }

    @Override
    public boolean save(DevBomHeader entity) {
        validateRequired(entity);
        // 原系统：颜色必须存在且未禁用；设计必须存在并回填 OrgId/OrganizationId
        Map<String, Object> color = requireUsableColor(entity.getColorId());
        resolveDesign(entity.getDsId(), entity);
        validateUnique(entity, null);
        if (!StringUtils.hasText(entity.getBomStatus())) {
            // 原系统新建 BOM 一律为「开发」状态
            entity.setBomStatus(BOM_STATUS_DEVELOP);
        }
        if (entity.getAuditStatus() == null) {
            entity.setAuditStatus(0);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(DevBomHeader entity) {
        DevBomHeader old = getById(entity.getHeadId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + entity.getHeadId());
        }
        // 原系统：审核未开始/已驳回才可编辑
        requireAuditEditable(old, "编辑");
        if (!isEditable(old)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅编制中的 BOM 可编辑");
        }
        Map<String, Object> color = requireUsableColor(entity.getColorId());
        Object cn = valueOf(color, "Name");
        String colorName = cn == null ? "" : String.valueOf(cn);

        // 原系统：新旧两端的 SKC 都必须是启用状态
        if (StringUtils.hasText(old.getDsId()) && StringUtils.hasText(old.getColorId())) {
            guardSkcEnabled(old.getDsId(), old.getColorId(), colorName);
        }
        if (StringUtils.hasText(entity.getDsId())) {
            guardSkcEnabled(entity.getDsId(), entity.getColorId(), colorName);
        }
        // 大货 BOM 改颜色时，已下单/已有首单预处理则拒绝
        if (StringUtils.hasText(old.getColorId()) && !old.getColorId().equals(entity.getColorId())) {
            guardBigGoodsReference(old, "更改颜色");
        }
        validateUnique(entity, old.getHeadId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        DevBomHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        // 原系统：审核未开始/已驳回才可删除
        requireAuditEditable(old, "删除");
        if (!isEditable(old)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅编制中的 BOM 可删除");
        }
        // 大货 BOM 已被下单/首单预处理占用时禁止删除
        guardBigGoodsReference(old, "删除");
        // 级联删除 BOM 行与版本记录
        LambdaQueryWrapper<DevBomLine> q = new LambdaQueryWrapper<>();
        q.eq(DevBomLine::getHeadId, old.getHeadId());
        devBomLineService.remove(q);
        versionService.remove(new LambdaQueryWrapper<DevBomVersion>()
                .eq(DevBomVersion::getHeadId, old.getHeadId()));
        return super.removeById(id);
    }

    @Override
    public void submit(String id) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (!ScmStatus.DRAFT.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅编制中的 BOM 可提交");
        }
        // 至少一条明细方可提交
        LambdaQueryWrapper<DevBomLine> q = new LambdaQueryWrapper<>();
        q.eq(DevBomLine::getHeadId, id);
        if (devBomLineService.count(q) == 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "BOM 至少包含一条物料明细方可提交");
        }
        e.setBomStatus(ScmStatus.PENDING);
        super.updateById(e);
    }

    @Override
    public void effect(String id) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (!ScmStatus.PENDING.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已提交的 BOM 可生效");
        }
        e.setBomStatus(ScmStatus.APPROVED);
        super.updateById(e);
        // 首次生效自动落首个生效版本
        if (versionService.getCurrent(id) == null) {
            DevBomVersion v = new DevBomVersion();
            v.setHeadId(id);
            v.setVersionNo(nextVersionNo(latestVersionNo(id)));
            v.setChangeReason("首次生效");
            v.setLineSnapshot(snapshotLines(id));
            v.setIsCurrent(true);
            v.setStatus(ScmStatus.APPROVED);
            versionService.save(v);
        }
    }

    @Override
    public void voidBom(String id) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (ScmStatus.CANCELLED.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "BOM 已作废");
        }
        e.setBomStatus(ScmStatus.CANCELLED);
        super.updateById(e);
    }

    @Override
    public DevBomVersion newVersion(String id, String reason) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (!ScmStatus.APPROVED.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已生效 BOM 可创建新版本");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "变更原因(reason)必填");
        }
        DevBomVersion v = new DevBomVersion();
        v.setHeadId(id);
        v.setVersionNo(nextVersionNo(latestVersionNo(id)));
        v.setChangeReason(reason);
        v.setLineSnapshot(snapshotLines(id));
        v.setIsCurrent(false);
        v.setStatus(ScmStatus.DRAFT);
        versionService.save(v);
        return v;
    }

    @Override
    public List<DevBomVersion> listVersions(String id) {
        if (getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        return versionService.listByHeadId(id);
    }

    @Override
    public void submitVersion(String versionId) {
        DevBomVersion v = versionService.getById(versionId);
        if (v == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM版本不存在: " + versionId);
        }
        if (!ScmStatus.DRAFT.equals(v.getStatus()) && !ScmStatus.REJECTED.equals(v.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅草稿或已驳回的版本可提交");
        }
        v.setStatus(ScmStatus.PENDING);
        versionService.updateById(v);
        // 启动 SYS_FlowConfig 审批实例（复用 AuditHis）；实例未建则后续审批无意义，失败抛错
        Map<String, Object> req = new HashMap<>();
        req.put("flowCode", BOM_VERSION_FLOW);
        req.put("bsnId", versionId);
        req.put("bsnType", BOM_VERSION_FLOW);
        req.put("user", currentUser());
        Result<Object> remote = workflowClient.createInstance(req);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "启动审批实例失败: " + remote.getMessage());
        }
    }

    @Override
    public void effectVersion(String versionId) {
        DevBomVersion v = versionService.getById(versionId);
        if (v == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM版本不存在: " + versionId);
        }
        if (!ScmStatus.PENDING.equals(v.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅审批中的版本可生效");
        }
        // 推进 SYS_FlowConfig 审批；全通过（finished&&passed）才生效，中间级通过保持 PENDING
        Map<String, Object> req = new HashMap<>();
        req.put("pass", true);
        req.put("opinion", "审批通过");
        req.put("user", currentUser());
        Result<Object> remote = workflowClient.approveBsn(versionId, req);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审批推进失败: " + remote.getMessage());
        }
        boolean finished = false;
        boolean passed = false;
        if (remote.getData() instanceof Map<?, ?> d) {
            finished = Boolean.TRUE.equals(d.get("finished"));
            passed = Boolean.TRUE.equals(d.get("passed"));
        }
        if (!finished) {
            return;
        }
        if (!passed) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审批未通过");
        }
        // 全通过：旧生效版本转历史 + 本版本生效
        versionService.lambdaUpdate()
                .eq(DevBomVersion::getHeadId, v.getHeadId())
                .eq(DevBomVersion::getIsCurrent, true)
                .set(DevBomVersion::getIsCurrent, false)
                .set(DevBomVersion::getStatus, HISTORY)
                .update();
        v.setIsCurrent(true);
        v.setStatus(ScmStatus.APPROVED);
        versionService.updateById(v);
    }

    @Override
    public void rejectVersion(String versionId) {
        DevBomVersion v = versionService.getById(versionId);
        if (v == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM版本不存在: " + versionId);
        }
        if (!ScmStatus.PENDING.equals(v.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅审批中的版本可驳回");
        }
        Map<String, Object> req = new HashMap<>();
        req.put("pass", false);
        req.put("opinion", "审批驳回");
        req.put("user", currentUser());
        Result<Object> remote = workflowClient.approveBsn(versionId, req);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审批驳回失败: " + remote.getMessage());
        }
        v.setStatus(ScmStatus.REJECTED);
        versionService.updateById(v);
    }

    /** 当前操作用户（取 X-User-Id header，与 ScmMetaObjectHandler 同款；无则 "system" 兜底） */
    private String currentUser() {
        try {
            Object attrs = RequestContextHolder.getRequestAttributes();
            if (attrs instanceof ServletRequestAttributes attr) {
                String uid = attr.getRequest().getHeader(HttpHeaders.X_USER_ID);
                if (StringUtils.hasText(uid)) return uid;
            }
        } catch (Throwable ignored) {
        }
        return "system";
    }

    @Override
    public DevBomHeader copy(String id, String targetDsId, Double scale) {
        DevBomHeader source = getById(id);
        if (source == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "源BOM不存在: " + id);
        }
        if (!StringUtils.hasText(targetDsId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "目标设计(targetDsId)必选");
        }
        if (scale != null && scale <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "用量缩放比例(scale)必须大于0");
        }
        // 目标设计已有 BOM 时提示是否覆盖（当前策略：直接拒绝）
        if (lambdaQuery().eq(DevBomHeader::getDsId, targetDsId).exists()) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "目标设计已存在 BOM，请先作废或更换目标");
        }
        DevBomHeader target = new DevBomHeader();
        BeanUtils.copyProperties(source, target, "headId", "bomStatus", "createBy",
                "createDate", "modifyBy", "modifyDate");
        target.setDsId(targetDsId);
        target.setBomStatus(ScmStatus.DRAFT);
        target.setCreateFrom("COPY:" + id);
        super.save(target);
        // 复制行明细，用量按比例缩放
        List<DevBomLine> lines = devBomLineService.list(
                new LambdaQueryWrapper<DevBomLine>().eq(DevBomLine::getHeadId, id));
        for (DevBomLine line : lines) {
            DevBomLine newLine = new DevBomLine();
            BeanUtils.copyProperties(line, newLine, "lineId", "headId", "createBy",
                    "createDate", "modifyBy", "modifyDate");
            newLine.setHeadId(target.getHeadId());
            if (scale != null && scale != 1d) {
                if (newLine.getUseNum() != null) newLine.setUseNum(newLine.getUseNum() * scale);
                if (newLine.getItemUseNum() != null) newLine.setItemUseNum(newLine.getItemUseNum() * scale);
                if (newLine.getNewUseNum() != null) newLine.setNewUseNum(newLine.getNewUseNum() * scale);
            }
            devBomLineService.save(newLine);
        }
        return target;
    }

    @Override
    public void applyChange(String id, String reason) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (!ScmStatus.APPROVED.equals(e.getBomStatus()) && !ScmStatus.REJECTED.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已生效或已驳回的 BOM 可发起变更");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "变更原因必填");
        }
        // 审批联动：本地状态机进入变更审批；SYS_FlowConfig 可经 SystemWorkflowClient 按流程编码映射后推进
        e.setBomStatus(CHANGE_PENDING);
        e.setRemark(reason);
        super.updateById(e);
    }

    @Override
    public void approveChange(String id) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (!CHANGE_PENDING.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅变更审批中的 BOM 可通过");
        }
        // 审批联动：SYS_FlowConfig 审批通过回调可经 SystemWorkflowClient 后调用本方法
        e.setBomStatus(ScmStatus.APPROVED);
        super.updateById(e);
        // 审批通过后新版本自动生效
        DevBomVersion v = newVersion(id, e.getRemark());
        versionService.lambdaUpdate()
                .eq(DevBomVersion::getHeadId, id)
                .eq(DevBomVersion::getIsCurrent, true)
                .set(DevBomVersion::getIsCurrent, false)
                .set(DevBomVersion::getStatus, HISTORY)
                .update();
        v.setIsCurrent(true);
        v.setStatus(ScmStatus.APPROVED);
        versionService.updateById(v);
    }

    @Override
    public void rejectChange(String id) {
        DevBomHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        if (!CHANGE_PENDING.equals(e.getBomStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅变更审批中的 BOM 可驳回");
        }
        e.setBomStatus(ScmStatus.REJECTED);
        super.updateById(e);
    }
}
