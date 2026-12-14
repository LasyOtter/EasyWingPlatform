package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ProcessCost;
import com.easywing.platform.scm.design.mapper.ProcessCostMapper;
import com.easywing.platform.scm.design.service.ProcessCostService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 工艺成本 服务实现（三套共用一张表）
 * <p>
 * 移植自原 {@code CST/ProcessCost1Controller}（生产加工）、
 * {@code ProcessCost2Controller}（二次加工）、
 * {@code ProcessCost3Controller}（ODM成本）：
 * <ol>
 *   <li>**费用代码自动生成**：设计款号 + 字母(P/E/M) + 两位流水（同款从 01 起）</li>
 *   <li>**大货BOM已提交不可新增**：DS_ItemBomHeader.AuditStatus IN (1,3) 时拒绝；
 *       二次/ODM 另有 SYS_Config 放行参数 {@code CST_PROCESSCOST{2,3}_FOR_ADD}
 *       （1=全部放行；其它值按用户名匹配放行，未配置按原系统默认拦截）</li>
 *   <li>唯一性：生产加工 = DsId+Category；二次/ODM = DsId+ProcessCategory+ColorId
 *       （ODM 额外限定 Category='ODM成本'）</li>
 *   <li>**审核状态机**：仅待提交(0)/退回(2)可编辑；删除时 1审核中、3通过分别拒绝</li>
 *   <li>名称校验逐项：UseNum≥0、Price≥0、PriceLevel1~4≥0、TaxPoint≥0
 *       （原系统 PriceLevel5 与 TaxPoint 在编辑时被注释，本实现仍按新增口径校验）</li>
 *   <li>ODM 特殊：Price &gt; 0 才可保存，且 PriceLevel1~5 统一取 Price，
 *       {@code IsContainTaxProfit} 强制为 true</li>
 * </ol>
 * 设计款号解析：原系统按 DesignCode 查找并回填 DsId；新系统以 dsId 为准，
 * 若调用方只传 designCode（非持久化字段，经请求体传入 dsId 同名字段也可），
 * 这里统一经 {@link #resolveDesign} 按 dsId 或 designCode 解析。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ProcessCostServiceImpl
        extends ServiceImpl<ProcessCostMapper, ProcessCost>
        implements ProcessCostService {

    /** 审核状态：待提交 */
    private static final int AUDIT_UNSTART = 0;
    /** 审核状态：审核中 */
    private static final int AUDIT_GOING = 1;
    /** 审核状态：退回 */
    private static final int AUDIT_BACK = 2;
    /** 审核状态：通过 */
    private static final int AUDIT_END = 3;

    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public ProcessCostServiceImpl(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== 类别工具 ====================

    private static boolean isOdm(ProcessCost e) {
        return CAT_ODM.equals(e.getCategory());
    }

    private static boolean needsColor(ProcessCost e) {
        return CAT_SECONDARY.equals(e.getCategory()) || CAT_ODM.equals(e.getCategory());
    }

    /** 费用代码字母：按 Category 映射（原系统硬编码 P/E/M） */
    private static String codeLetter(ProcessCost e) {
        return switch (e.getCategory()) {
            case CAT_PRODUCTION -> "P";
            case CAT_SECONDARY -> "E";
            case CAT_ODM -> "M";
            default -> throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "未知的成本类别: " + e.getCategory());
        };
    }

    private static void requireCategory(ProcessCost e) {
        if (!StringUtils.hasText(e.getCategory())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "category必填");
        }
        if (!CAT_PRODUCTION.equals(e.getCategory())
                && !CAT_SECONDARY.equals(e.getCategory())
                && !CAT_ODM.equals(e.getCategory())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "未知的成本类别: " + e.getCategory() + "（应为生产加工/二次加工/ODM成本）");
        }
    }

    // ==================== 设计解析 ====================

    /**
     * 设计存在性校验并回填（原 `_Add` 中按 DesignCode 查 DS_Design 后 model.DsId = dsModel.Id）。
     * <p>新系统以 dsId 标识设计；若 dsId 为空，则按 designCode 无法解析（字段未持久化），
     * 直接报缺失，避免静默写错款号。
     */
    private Map<String, Object> resolveDesign(ProcessCost e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计款号不得为空（dsId必填）");
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT Id, DesignCode FROM DS_Design WHERE Id = ?", e.getDsId());
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到设计款号");
        }
        return rows.get(0);
    }

    private String designCodeOf(ProcessCost e) {
        Map<String, Object> ds = resolveDesign(e);
        Object code = valueOf(ds, "DesignCode");
        return code == null ? "" : String.valueOf(code);
    }

    private String colorNameOf(String colorId) {
        if (!StringUtils.hasText(colorId)) {
            return "";
        }
        List<String> r = jdbcTemplate.queryForList(
                "SELECT Name FROM BASE_Color WHERE Id = ?", String.class, colorId);
        return r.isEmpty() ? colorId : r.get(0);
    }

    private void requireColor(ProcessCost e) {
        if (!StringUtils.hasText(e.getColorId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "颜色不能为空！");
        }
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM BASE_Color WHERE Id = ?", Integer.class, e.getColorId());
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    String.format("找不到颜色【%s】！", e.getColorId()));
        }
    }

    private void requireVendor(ProcessCost e, boolean odm) {
        if (!StringUtils.hasText(e.getProcessVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER,
                    odm ? "供应商不能为空！" : "processVdId必填");
        }
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM VD_Vendor WHERE Id = ?", Integer.class, e.getProcessVdId());
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    odm ? "找不到供应商！" : "找不到加工厂！");
        }
    }

    // ==================== 大货BOM已提交拦截 ====================

    /**
     * 读取 SYS_Config 的放行参数（ParaValue 为第 1 参数位）。
     * <p>原系统：{@code CST_PROCESSCOST2_FOR_ADD} / {@code CST_PROCESSCOST3_FOR_ADD}，
     * 值为 "1"=全部放行；其它值按用户名逗号匹配；空/0 = 默认拦截。
     * 新系统未接入用户上下文（鉴权全放行），用户名匹配暂按空处理，
     * 因此实际只有 "1" 放行，其余一律拦截，如需按人放行后续补齐。
     */
    private String addConfig(String code) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT ParaValue FROM SYS_Config WHERE ParaCode = ? LIMIT 1", code);
        if (rows.isEmpty()) {
            return null;
        }
        Object v = valueOf(rows.get(0), "ParaValue");
        return v == null ? null : String.valueOf(v);
    }

    /** 本次新增是否放行（已有大货BOM也不拦截） */
    private boolean canAddWhenHasItemBom(ProcessCost e) {
        if (!CAT_SECONDARY.equals(e.getCategory()) && !CAT_ODM.equals(e.getCategory())) {
            return false; // 生产加工无此放行（原 C1 无该逻辑）
        }
        String code = CAT_SECONDARY.equals(e.getCategory())
                ? "CST_PROCESSCOST2_FOR_ADD" : "CST_PROCESSCOST3_FOR_ADD";
        String val = addConfig(code);
        if (!StringUtils.hasText(val)) {
            return false;
        }
        return "1".equals(val.trim());
    }

    /**
     * 大货BOM已提交校验（原 `_Add`）：存在 AuditStatus IN (1,3) 的大货BOM则拒绝新增。
     * <p>生产加工：该设计任意 SKC 的大货BOM；
     * 二次/ODM：该设计 + 该颜色 SKC 的大货BOM。
     */
    private void guardItemBomSubmitted(ProcessCost e) {
        if (canAddWhenHasItemBom(e)) {
            return;
        }
        Integer n;
        if (needsColor(e)) {
            n = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM DS_ItemBomHeader h
                    JOIN DS_ItemSkc sk ON sk.Id = h.ItemSkcId
                    WHERE h.AuditStatus IN (1, 3) AND sk.DsId = ? AND sk.ColorId = ?
                    """, Integer.class, e.getDsId(), e.getColorId());
        } else {
            n = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM DS_ItemBomHeader h
                    JOIN DS_ItemSkc sk ON sk.Id = h.ItemSkcId
                    WHERE h.AuditStatus IN (1, 3) AND sk.DsId = ?
                    """, Integer.class, e.getDsId());
        }
        if (n != null && n > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "大货BOM已提交，不能新增！");
        }
    }

    // ==================== 费用代码 ====================

    /** 按「款号 + 字母 + 两位流水」取下一个序号（MAX(OrderNum) 解析），与原系统一致 */
    private String nextOrderNum(ProcessCost e, String designCode) {
        String letter = codeLetter(e);
        String max = jdbcTemplate.queryForObject("""
                SELECT MAX(OrderNum) FROM CST_ProcessCost
                WHERE Category = ? AND DsId = ?
                """, String.class, e.getCategory(), e.getDsId());
        if (!StringUtils.hasText(max)) {
            return designCode + letter + "01";
        }
        String suffix = max.replace(designCode + letter, "");
        int idx;
        try {
            idx = Integer.parseInt(suffix) + 1;
        } catch (NumberFormatException ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "费用代码尾数解析失败: " + max);
        }
        return String.format("%s%s%02d", designCode, letter, idx);
    }

    // ==================== 唯一性 ====================

    private void validateUnique(ProcessCost e, String selfId) {
        List<Map<String, Object>> rows;
        if (CAT_PRODUCTION.equals(e.getCategory())) {
            rows = jdbcTemplate.queryForList("""
                    SELECT Id FROM CST_ProcessCost WHERE DsId = ? AND Category = ?
                    """, e.getDsId(), e.getCategory());
        } else if (CAT_ODM.equals(e.getCategory())) {
            rows = jdbcTemplate.queryForList("""
                    SELECT Id FROM CST_ProcessCost
                    WHERE Category = 'ODM成本' AND DsId = ? AND ProcessCategory = ? AND ColorId = ?
                    """, e.getDsId(), normCategory(e), e.getColorId());
        } else {
            rows = jdbcTemplate.queryForList("""
                    SELECT Id FROM CST_ProcessCost
                    WHERE DsId = ? AND ProcessCategory = ? AND ColorId = ?
                    """, e.getDsId(), normCategory(e), e.getColorId());
        }
        for (Map<String, Object> r : rows) {
            Object id = valueOf(r, "Id");
            if (selfId == null || !selfId.equals(String.valueOf(id))) {
                String msg = CAT_PRODUCTION.equals(e.getCategory())
                        ? String.format("设计款号【%s】已存在，加工类型【%s】已存在，不能重复添加！",
                                designCodeOf(e), e.getCategory())
                        : String.format("设计款号【%s】，加工类别【%s】，颜色【%s】已存在，不能重复添加！",
                                designCodeOf(e), normCategory(e), colorNameOf(e.getColorId()));
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, msg);
            }
        }
    }

    private static String normCategory(ProcessCost e) {
        return e.getProcessCategory() == null ? null : e.getProcessCategory().trim();
    }

    // ==================== 数值校验 ====================

    private void requireNonNegative(ProcessCost e) {
        if (e.getUseNum() != null && e.getUseNum() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "单位用量不能小于0");
        if (isOdm(e)) {
            // ODM 原系统：单价必须 > 0
            if (e.getPrice() == null || e.getPrice() <= 0)
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "单价不能小于0");
        } else if (e.getPrice() != null && e.getPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "二次工艺价格不能小于0");
        }
        if (e.getPriceLevel1() != null && e.getPriceLevel1() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "1-200件价格不能小于0");
        if (e.getPriceLevel2() != null && e.getPriceLevel2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "201-1000件价格不能小于0");
        if (e.getPriceLevel3() != null && e.getPriceLevel3() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "1001-2000件价格不能小于0");
        if (e.getPriceLevel4() != null && e.getPriceLevel4() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "2001件以上价格不能小于0");
        if (e.getPriceLevel5() != null && e.getPriceLevel5() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceLevel5不可为负");
        if (e.getTaxPoint() != null && e.getTaxPoint() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "税点不能小于0");
    }

    /** ODM 特殊规整：各档价格统一取 Price，含税利强制 true（原 _check） */
    private void normalizeOdm(ProcessCost e) {
        if (!isOdm(e)) {
            return;
        }
        e.setIsContainTaxProfit(true);
        if (e.getPrice() != null) {
            e.setPriceLevel1(e.getPrice());
            e.setPriceLevel2(e.getPrice());
            e.setPriceLevel3(e.getPrice());
            e.setPriceLevel4(e.getPrice());
            e.setPriceLevel5(e.getPrice());
        }
    }

    // ==================== 审核状态 ====================

    private boolean isAuditUnStartOrBack(Integer status) {
        return status == null || status == AUDIT_UNSTART || status == AUDIT_BACK;
    }

    private void requireEditable(Integer status, String action) {
        if (!isAuditUnStartOrBack(status)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "当前审核状态不能" + action + "！");
        }
    }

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

    // ==================== 覆盖 CRUD ====================

    @Override
    public boolean save(ProcessCost entity) {
        requireCategory(entity);
        resolveDesign(entity);
        if (needsColor(entity)) {
            requireColor(entity);
        }
        // 二次/ODM 必须选加工厂；生产加工不校验（原 C1 无此要求）
        if (needsColor(entity)) {
            requireVendor(entity, isOdm(entity));
        }
        validateUnique(entity, null);
        guardItemBomSubmitted(entity);
        requireNonNegative(entity);
        normalizeOdm(entity);

        entity.setOrderNum(nextOrderNum(entity, designCodeOf(entity)));
        if (entity.getAuditStatus() == null) {
            entity.setAuditStatus(AUDIT_UNSTART);
        }
        return super.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveBatchByColors(ProcessCost tpl, List<String> colorIds) {
        if (tpl == null || colorIds == null || colorIds.isEmpty()) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "颜色不能为空！");
        }
        int created = 0;
        for (String colorId : colorIds) {
            ProcessCost row = new ProcessCost();
            copyBusinessFields(tpl, row);
            row.setColorId(colorId);
            if (save(row)) {
                created++;
            }
        }
        return created;
    }

    private static void copyBusinessFields(ProcessCost src, ProcessCost dst) {
        dst.setCategory(src.getCategory());
        dst.setDsId(src.getDsId());
        dst.setCostUnit(src.getCostUnit());
        dst.setUseNum(src.getUseNum());
        dst.setPrice(src.getPrice());
        dst.setDevPrice(src.getDevPrice());
        dst.setPriceLevel1(src.getPriceLevel1());
        dst.setPriceLevel2(src.getPriceLevel2());
        dst.setPriceLevel3(src.getPriceLevel3());
        dst.setPriceLevel4(src.getPriceLevel4());
        dst.setPriceLevel5(src.getPriceLevel5());
        dst.setTaxPoint(src.getTaxPoint());
        dst.setCreateFrom(src.getCreateFrom());
        dst.setRemark(src.getRemark());
        dst.setProcessCategory(src.getProcessCategory());
        dst.setProcessVdId(src.getProcessVdId());
        dst.setIsContainTaxProfit(src.getIsContainTaxProfit());
    }

    @Override
    public boolean updateById(ProcessCost entity) {
        ProcessCost old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }
        // 原系统：审核中/通过/拒绝均不可编辑
        requireEditable(old.getAuditStatus(), "编辑");

        if (!StringUtils.hasText(entity.getCategory())) {
            entity.setCategory(old.getCategory());
        }
        if (!StringUtils.hasText(entity.getDsId())) {
            entity.setDsId(old.getDsId());
        }
        if (needsColor(entity) && !StringUtils.hasText(entity.getColorId())) {
            entity.setColorId(old.getColorId());
        }
        resolveDesign(entity);
        if (needsColor(entity)) {
            requireColor(entity);
        }
        validateUnique(entity, old.getId());
        requireNonNegative(entity);
        normalizeOdm(entity);

        // 费用代码编辑时不允许变更（原系统注释掉 OrderNum 赋值）
        entity.setOrderNum(old.getOrderNum());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        ProcessCost old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }
        Integer st = old.getAuditStatus();
        if (st != null && st == AUDIT_END) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审核通过，无法删除");
        }
        if (st != null && st == AUDIT_GOING) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    CAT_ODM.equals(old.getCategory()) ? "当前状态不可删除" : "正在审核，无法删除");
        }
        // ODM 原系统删除前置检查 IsAuditUnStartOrBack，拒绝(4)也不允许删除
        if (CAT_ODM.equals(old.getCategory()) && !isAuditUnStartOrBack(st)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前状态不可删除");
        }
        return super.removeById(id);
    }
}
