package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.Vendor;
import com.easywing.platform.scm.purchase.mapper.VendorMapper;
import com.easywing.platform.scm.purchase.service.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 供应商管理 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/vendors")
@Tag(name = "供应商管理")
public class VendorController {

    private final VendorService service;
    private final VendorMapper vendorMapper;

    public VendorController(VendorService service, VendorMapper vendorMapper) {
        this.service = service;
        this.vendorMapper = vendorMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<Vendor>> list(PageQuery query) {
        LambdaQueryWrapper<Vendor> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Vendor::getCreateDate);
        Page<Vendor> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Vendor> detail(@PathVariable String id) {
        Vendor entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商管理不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<Vendor> create(@RequestBody Vendor entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<Vendor> update(@PathVariable String id, @RequestBody Vendor entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商管理不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商管理不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/disable")
    @Operation(summary = "停用供应商")
    public Result<Void> disable(@PathVariable String id) {
        service.disable(id);
        return Result.ok();
    }

    @PostMapping("/{id}/enable")
    @Operation(summary = "启用供应商")
    public Result<Void> enable(@PathVariable String id) {
        service.enable(id);
        return Result.ok();
    }

    @GetMapping("/{id}/qualifications")
    @Operation(summary = "资质状态判定（有效/待补充/已过期）")
    public Result<VendorService.QualificationStatus> qualifications(@PathVariable String id) {
        return Result.ok(service.getQualificationStatus(id));
    }

    @PutMapping("/{id}/qualifications")
    @Operation(summary = "更新资质字段（经营/账务/银行账户）")
    public Result<Void> updateQualifications(@PathVariable String id, @RequestBody Vendor qual) {
        service.updateQualifications(id, qual);
        return Result.ok();
    }

    // ==================== 供应商档案三视图（原 FNC/VD） ====================

    /**
     * 供应商档案三视图（原 {@code /fnc/vd/index}、{@code /scs}、{@code /ycl}）。
     * <p>原系统三个页面**共用同一视图**，仅 {@code PageType} 不同：
     * <ul>
     *   <li>{@code SCS} → VdType = 生产商</li>
     *   <li>{@code YCL} → VdType = 原材料商</li>
     *   <li>不传 → 全部</li>
     * </ul>
     * 过滤方式沿用原系统的模糊匹配语义：{@code CHARINDEX(@VdType, AttVal1) > 0}，
     * 即供应商类型名称出现在公共数据行的 {@code AttVal1} 里。
     *
     * @param pageType SCS / YCL / 空
     */
    @GetMapping("/by-page-type")
    @Operation(summary = "供应商档案三视图（pageType=SCS生产商 / YCL原材料商 / 空=全部）")
    public Result<PageResult<java.util.Map<String, Object>>> byPageType(
            @RequestParam(required = false) String pageType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        String vdTypeName = null;
        if (org.springframework.util.StringUtils.hasText(pageType)) {
            vdTypeName = switch (pageType.trim().toUpperCase()) {
                case "SCS" -> "生产商";
                case "YCL" -> "原材料商";
                    // 原系统对非法 PageType 直接抛「参数异常」
                default -> throw new BizException(ErrorCode.MISSING_PARAMETER, "参数异常");};
        }
        return Result.ok(service.pageByPageType(vdTypeName, keyword, page, size));
    }

    /**
     * 供应商下拉/选择（原 {@code VD/Vendor_Select}、{@code GetVdComboInfo}）。
     */
    @GetMapping("/options")
    @Operation(summary = "供应商下拉选项（可按类型名称过滤）")
    public Result<java.util.List<java.util.Map<String, Object>>> options(
            @RequestParam(required = false) String vdTypeName, @RequestParam(required = false) String keyword) {
        return Result.ok(service.listOptions(vdTypeName, keyword));
    }

    // ==================== 供应商产能 / 质检代码（原 PDC 三页） ====================

    /**
     * 生产商列表 + 产能字段（原 {@code PDC/VdCapacity/_Data}、{@code VdCapacityDay/_Data}）。
     * <p>原 SQL 以 {@code VdType = '0385151D-...'} 过滤生产商，这里保留同一条件。
     */
    @GetMapping("/production-capacities")
    @Operation(summary = "生产商产能清单（月均万天 / 日均件数 / 上浮比例）")
    public Result<java.util.List<java.util.Map<String, Object>>> productionCapacities(
            @RequestParam(required = false) String keyword) {
        return Result.ok(vendorMapper.selectProductionCapacities(
                VENDOR_TYPE_PRODUCER, org.springframework.util.StringUtils.hasText(keyword) ? keyword : null));
    }

    /**
     * 更新供应商产能（原 {@code VdCapacity/_Edit} + {@code VdCapacityDay/_Edit}）。
     * <p>原规则：产能上浮比例不可为负（原显式校验 {@code DayCapacityAvgUpRatio < 0}）。
     */
    @PutMapping("/{id}/capacity")
    @Operation(summary = "更新供应商产能（月均万天/日均件数/上浮比例）")
    public Result<Void> updateCapacity(@PathVariable String id, @RequestBody CapacityRequest req) {
        service.updateCapacity(id, req.mthCapacityAvg(), req.dayCapacityAvg(), req.dayCapacityAvgUpRatio());
        return Result.ok();
    }

    /** 生产商 VdType 常量（原系统硬编码的 GUID） */
    private static final String VENDOR_TYPE_PRODUCER = "0385151D-92B3-46FD-A67E-B1A5F3114928";

    /** 质检代码专用：原系统禁用的特殊代号（逗号分隔，含尾部逗号用于边界匹配） */
    private static final java.util.Set<String> QC_CODE_RESERVED =
            java.util.Set.of("201", "202", "203", "204", "205", "206", "207", "208", "209", "210");

    /**
     * 生产商质检代码清单（原 {@code PDC/VdQcCode/_Data}）。
     */
    @GetMapping("/qc-codes")
    @Operation(summary = "生产商质检代码清单")
    public Result<java.util.List<java.util.Map<String, Object>>> qcCodes(
            @RequestParam(required = false) String keyword) {
        return Result.ok(vendorMapper.selectQcCodes(
                VENDOR_TYPE_PRODUCER, org.springframework.util.StringUtils.hasText(keyword) ? keyword : null));
    }

    /**
     * 更新供应商质检代码（原 {@code VdQcCode/_Edit}）。
     * <p>原系统两条真实规则：
     * <ol>
     *   <li>201~210 为特殊代号，禁止使用</li>
     *   <li>检验号代号全局唯一</li>
     * </ol>
     */
    @PutMapping("/{id}/qc-code")
    @Operation(summary = "更新供应商质检代码（禁用 201~210，且须唯一）")
    public Result<Void> updateQcCode(@PathVariable String id, @RequestBody QcCodeRequest req) {
        String code = req.qcCode() == null ? null : req.qcCode().trim();
        if (org.springframework.util.StringUtils.hasText(code) && QC_CODE_RESERVED.contains(code)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "特殊代号，不能使用！");
        }
        service.updateQcCode(id, req.qcNo(), code);
        return Result.ok();
    }

    /**
     * 供应商常用信息修改列表（原 {@code PDC/VdMerchandiser/_Data}）：
     * 回填省份/城市名称，便于按名称维护。
     */
    @GetMapping("/merchandiser-info")
    @Operation(summary = "供应商常用信息列表（省份/城市名回填）")
    public Result<java.util.List<java.util.Map<String, Object>>> merchandiserInfo(
            @RequestParam(required = false) String keyword) {
        return Result.ok(vendorMapper.selectMerchandiserInfo(
                org.springframework.util.StringUtils.hasText(keyword) ? keyword.trim() : null));
    }

    /** 供应商常用信息修改请求体（原 VdMerchandiser._Edit 可编辑字段） */
    public record MerchandiserInfoRequest(
            Boolean isEnabled,
            String salesman,
            String position,
            String mobilePhone,
            String phone,
            String buyer,
            String merchandiser,
            String developer,
            String qc,
            String ingredientPhCheckBy,
            Integer provinceId,
            String cityName,
            String addr,
            java.time.LocalDateTime beginYueJieDate,
            java.time.LocalDateTime beginKaiPiaoDate,
            String mtrVdLevel) {}

    /**
     * 修改供应商常用信息（原 {@code PDC/VdMerchandiser/_Edit}）。
     * <p>保留原两条规则：
     * <ol>
     *   <li>城市按「省份 + 城市名」定位，找不到明确报「城市不合法」</li>
     *   <li>面辅料商等级只允许指定 A：原等级为 A 且本次未填则清空；填了非 A 则保留原等级</li>
     * </ol>
     */
    @PutMapping("/{id}/merchandiser-info")
    @Operation(summary = "修改供应商常用信息（城市名校验 + 等级 A 规则）")
    public Result<java.util.Map<String, Object>> updateMerchandiserInfo(
            @PathVariable String id, @RequestBody MerchandiserInfoRequest req) {
        java.util.List<java.util.Map<String, Object>> rows = vendorMapper.selectMtrVdLevelById(id);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        String oldLevel = (String) caseInsensitiveGet(rows.get(0), "MtrVdLevel");

        Integer cityId = null;
        if (org.springframework.util.StringUtils.hasText(req.cityName()) && req.provinceId() != null) {
            // 原 BLL.BASE.Region.GetIDByName(name, pid)：按「省份ID + 城市名」定位
            java.util.List<java.util.Map<String, Object>> city =
                    vendorMapper.selectRegionIdByNameAndParent(req.cityName().trim(), String.valueOf(req.provinceId()));
            if (city.isEmpty()) {
                throw new BizException(
                        ErrorCode.INVALID_PARAMETER,
                        String.format("城市【%s】不合法！", req.cityName().trim()));
            }
            Object cid = caseInsensitiveGet(city.get(0), "Id");
            cityId = cid instanceof Number n ? n.intValue() : Integer.valueOf(String.valueOf(cid));
        }

        // 等级只允许 A：原为 A 且本次为空则清空；本次填了其他值则沿用原等级
        String newLevel;
        boolean anyLevel = org.springframework.util.StringUtils.hasText(req.mtrVdLevel());
        if (!anyLevel && "A".equals(oldLevel)) {
            newLevel = null;
        } else if (anyLevel && !"A".equals(req.mtrVdLevel())) {
            newLevel = oldLevel;
        } else {
            newLevel = req.mtrVdLevel();
        }

        vendorMapper.updateMerchandiserInfo(
                id,
                req.isEnabled(),
                req.salesman(),
                req.position(),
                req.mobilePhone(),
                req.phone(),
                req.buyer(),
                req.merchandiser(),
                req.developer(),
                req.qc(),
                req.ingredientPhCheckBy(),
                req.provinceId(),
                cityId,
                req.addr(),
                req.beginYueJieDate(),
                req.beginKaiPiaoDate(),
                newLevel);

        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("id", id);
        out.put("cityId", cityId);
        out.put("mtrVdLevel", newLevel);
        return Result.ok(out);
    }

    private static Object caseInsensitiveGet(java.util.Map<String, Object> row, String key) {
        for (java.util.Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    /**
     * 面辅料商月采购限额列表（原 {@code PDC/MtrCapacityMonth/_Data}）。
     * <p>原 SQL 限三类 VdType，并结合 VD_MtrVdReview 的 ParaValue4/5 计算是否超额；
     * 新库无对应配置参数时默认限额为空，仅按供应商自设限额判定。
     */
    @GetMapping("/monthly-po-limits")
    @Operation(summary = "面辅料商采购限额(月)清单")
    public Result<java.util.List<java.util.Map<String, Object>>> monthlyPoLimits(
            @RequestParam(required = false) String keyword) {
        boolean limitEnabled = vendorMapper.countMonthlyPoLimitEnabled() > 0;
        return Result.ok(vendorMapper.selectMonthlyPoLimits(
                limitEnabled, org.springframework.util.StringUtils.hasText(keyword) ? keyword : null));
    }

    /**
     * 更新单个或批量面辅料商月采购限额（原 {@code PDC/MtrCapacityMonth/_Edit}）。
     */
    @PutMapping("/monthly-po-limit")
    @Operation(summary = "更新面辅料商月采购限额（支持批量 ids）")
    public Result<Void> updateMonthlyPoLimit(@RequestBody MonthlyPoLimitRequest req) {
        java.util.List<String> ids = new java.util.ArrayList<>();
        if (org.springframework.util.StringUtils.hasText(req.ids())) {
            for (String part : req.ids().split(",")) {
                if (org.springframework.util.StringUtils.hasText(part.trim())) {
                    ids.add(part.trim());
                }
            }
            if (ids.size() > 1) {
                for (String id : ids) {
                    service.updateMonthlyPoLimit(
                            id,
                            req.mthCapacityAvgOfMtrPoAmt(),
                            req.mthCapacityAvgOfMtrPoAmtUpRatio(),
                            req.mthCapacityAvgOfMtrPoAmtRemark(),
                            true);
                }
                return Result.ok();
            }
        }
        if (!org.springframework.util.StringUtils.hasText(req.id())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商ID不能为空");
        }
        service.updateMonthlyPoLimit(
                req.id(),
                req.mthCapacityAvgOfMtrPoAmt(),
                req.mthCapacityAvgOfMtrPoAmtUpRatio(),
                req.mthCapacityAvgOfMtrPoAmtRemark(),
                false);
        return Result.ok();
    }

    /** 采购限额更新请求体（ids 为逗号分隔批量ID，单个时用 id） */
    record MonthlyPoLimitRequest(
            String id,
            String ids,
            Integer mthCapacityAvgOfMtrPoAmt,
            Double mthCapacityAvgOfMtrPoAmtUpRatio,
            String mthCapacityAvgOfMtrPoAmtRemark) {}

    /** 产能更新请求体 */
    record CapacityRequest(Integer mthCapacityAvg, Integer dayCapacityAvg, Double dayCapacityAvgUpRatio) {}

    /** 质检代码更新请求体 */
    record QcCodeRequest(String qcNo, String qcCode) {}
}
