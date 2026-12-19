package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.DesignVendorPriceClient;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielHeader;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielLine;
import com.easywing.platform.scm.purchase.service.ApplyMaterielHeaderService;
import com.easywing.platform.scm.purchase.service.ApplyMaterielLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 询价/比价 控制器（Task 47 询价 + Task 48 比价）
 * <p>
 * 询价单复用 PO_ApplyMaterielHeader（OrderCatagory=INQUIRY），状态存 Att4；
 * 比价数据源 CST_VdMtrPrice 属 scm-design-service，经 Feign 查询后按询价明细物料过滤、
 * 剔除已过期报价、按比较价（itemPriceCpt，缺失回退 itemPrice）升序并标注各物料最低价行；
 * 定标校验中标物料属于询价单明细，并携带价格/税点/有效期写入设计服务（有效期重叠校验在设计服务）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/inquiries")
@Tag(name = "询价比价")
public class InquiryController {

    /** 询价单类别 */
    private static final String CATEGORY_INQUIRY = "INQUIRY";

    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ApplyMaterielHeaderService service;
    private final ApplyMaterielLineService lineService;
    private final DesignVendorPriceClient vendorPriceClient;

    public InquiryController(
            ApplyMaterielHeaderService service,
            ApplyMaterielLineService lineService,
            DesignVendorPriceClient vendorPriceClient) {
        this.service = service;
        this.lineService = lineService;
        this.vendorPriceClient = vendorPriceClient;
    }

    @GetMapping
    @Operation(summary = "询价单列表（分页）")
    public Result<PageResult<ApplyMaterielHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ApplyMaterielHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApplyMaterielHeader::getOrderCatagory, CATEGORY_INQUIRY)
                .orderByDesc(ApplyMaterielHeader::getCreateDate);
        Page<ApplyMaterielHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "询价单详情")
    public Result<ApplyMaterielHeader> detail(@PathVariable String id) {
        ApplyMaterielHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "询价单不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新建询价单")
    public Result<ApplyMaterielHeader> create(@RequestBody ApplyMaterielHeader entity) {
        entity.setHeadId(null);
        entity.setOrderCatagory(CATEGORY_INQUIRY);
        service.save(entity);
        return Result.ok(entity);
    }

    @PostMapping("/{id}/issue")
    @Operation(summary = "发出询价（草稿 -> 询价中）")
    public Result<Void> issue(@PathVariable String id) {
        service.inquiryIssue(id);
        return Result.ok();
    }

    @PostMapping("/{id}/quote")
    @Operation(summary = "登记报价（询价中 -> 已报价）")
    public Result<Void> quote(@PathVariable String id) {
        service.inquiryQuote(id);
        return Result.ok();
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "询价关闭（已报价 -> 已关闭，报价锁定）")
    public Result<Void> close(@PathVariable String id) {
        service.inquiryClose(id);
        return Result.ok();
    }

    @GetMapping("/{id}/compare")
    @Operation(summary = "比价矩阵（按询价明细过滤、剔除过期、按比较价升序并标注最低价）")
    public Result<List<Object>> compare(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "询价单不存在: " + id);
        }
        List<ApplyMaterielLine> lines = inquiryLines(id);
        Set<String> materialKeys = materialKeys(lines);

        List<Map<String, Object>> quotes = fetchQuotes();
        // 按询价明细过滤：无明细时不做过滤（兼容存量询价单无行数据），有明细时仅保留本单物料报价
        List<Map<String, Object>> rows = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Map<String, Object> q : quotes) {
            if (isExpired(q, now)) continue;
            if (!materialKeys.isEmpty() && !matchesMaterial(q, materialKeys)) continue;
            rows.add(new LinkedHashMap<>(q));
        }
        rows.sort(Comparator.comparing((Map<String, Object> q) -> str(q.get("vdMtrId")))
                .thenComparingDouble(q -> comparePrice(q) == null ? Double.MAX_VALUE : comparePrice(q)));

        // 标注比较价及各物料最低价行
        Set<String> lowestSeen = new HashSet<>();
        for (Map<String, Object> r : rows) {
            Double cp = comparePrice(r);
            r.put("comparePrice", cp);
            String key = str(r.get("vdMtrId"));
            boolean lowest = cp != null && lowestSeen.add(key);
            r.put("isLowest", lowest);
        }
        return Result.ok(new ArrayList<>(rows));
    }

    @PutMapping("/{id}/compare")
    @Operation(summary = "定标（校验中标物料属本询价单，携带价格/有效期写入设计服务后关闭询价单）")
    public Result<Void> decide(@PathVariable String id, @RequestBody DecideRequest request) {
        ApplyMaterielHeader e = service.getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "询价单不存在: " + id);
        }
        if (e.getAtt4() == null || !"QUOTED".equals(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已报价的询价单可定标");
        }
        if (!StringUtils.hasText(request.vdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "中标供应商 vdId 必填");
        }
        List<ApplyMaterielLine> lines = inquiryLines(id);
        String vdMtrId = request.vdMtrId();
        if (!StringUtils.hasText(vdMtrId)) {
            // 未显式指定物料时，取询价单首条明细物料
            vdMtrId = lines.isEmpty()
                    ? null
                    : firstText(lines.get(0).getPoMaterielId(), lines.get(0).getMtrCodeId());
        }
        if (!StringUtils.hasText(vdMtrId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "中标物料 vdMtrId 必填");
        }
        // 校验中标物料属于本询价单明细（有明细数据时）
        if (!lines.isEmpty() && !materialKeys(lines).contains(vdMtrId)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "中标物料不属于本询价单明细: " + vdMtrId);
        }

        // 优先用请求携带的价格/有效期，缺失时回退到比价矩阵中该供应商该物料的最优报价
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("vdId", request.vdId());
        payload.put("vdMtrId", vdMtrId);
        payload.put("remark", "定标来源询价单: " + id);

        Map<String, Object> winning = findWinningQuote(request.vdId(), vdMtrId);

        Double itemPrice = request.itemPrice() != null ? request.itemPrice() : toDouble(winning, "itemPrice");
        Double taxPoint = request.taxPoint() != null ? request.taxPoint() : toDouble(winning, "taxPoint");
        Double itemPriceCpt =
                request.itemPriceCpt() != null ? request.itemPriceCpt() : toDouble(winning, "itemPriceCpt");
        if (itemPrice == null && !lines.isEmpty()) {
            itemPrice = lines.get(0).getUnitPrice();
        }
        if (itemPriceCpt == null) itemPriceCpt = itemPrice;
        payload.put("itemPrice", itemPrice);
        payload.put("taxPoint", taxPoint);
        payload.put("itemPriceCpt", itemPriceCpt);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = request.startDate() != null
                ? parseDateTime(request.startDate())
                : (winning != null ? parseDateTime(winning.get("startDate")) : null);
        LocalDateTime end = request.endDate() != null
                ? parseDateTime(request.endDate())
                : (winning != null ? parseDateTime(winning.get("endDate")) : null);
        if (start == null) start = now;
        if (end == null || end.isBefore(start)) end = start.plusYears(1);
        payload.put("startDate", start.format(DATETIME_FMT));
        payload.put("endDate", end.format(DATETIME_FMT));

        Result<Object> remote = vendorPriceClient.create(payload);
        if (remote == null || !remote.isSuccess()) {
            throw new BizException(
                    ErrorCode.OPERATION_NOT_ALLOWED, "中标价写入失败: " + (remote == null ? "无响应" : remote.getMessage()));
        }
        service.inquiryClose(id);
        return Result.ok();
    }

    /** 定标请求体：价格/有效期可由前端携带，缺失时由服务端按中标报价回填 */
    record DecideRequest(
            String vdMtrId,
            String vdId,
            Double itemPrice,
            Double taxPoint,
            Double itemPriceCpt,
            String startDate,
            String endDate) {}

    // ------------------------------------------------------------------ helpers

    private List<ApplyMaterielLine> inquiryLines(String headId) {
        return lineService
                .lambdaQuery()
                .eq(ApplyMaterielLine::getHeadId, headId)
                .list();
    }

    /** 询价明细物料键集合：供应商物料 id 候选（poMaterielId / mtrCodeId） */
    private Set<String> materialKeys(List<ApplyMaterielLine> lines) {
        Set<String> keys = new HashSet<>();
        for (ApplyMaterielLine l : lines) {
            if (StringUtils.hasText(l.getPoMaterielId())) keys.add(l.getPoMaterielId());
            if (StringUtils.hasText(l.getMtrCodeId())) keys.add(l.getMtrCodeId());
        }
        return keys;
    }

    private boolean matchesMaterial(Map<String, Object> q, Set<String> keys) {
        String vdMtrId = str(q.get("vdMtrId"));
        String mtrCodeId = str(q.get("mtrCodeId"));
        return (vdMtrId != null && keys.contains(vdMtrId)) || (mtrCodeId != null && keys.contains(mtrCodeId));
    }

    /** 拉取设计服务报价列表，兼容 PageResult.records(Map) 与直接 List 两种返回结构 */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchQuotes() {
        Result<Object> remote = vendorPriceClient.list(null, null);
        if (remote == null || !remote.isSuccess()) {
            throw new BizException(
                    ErrorCode.OPERATION_NOT_ALLOWED, "比价数据源调用失败: " + (remote == null ? "无响应" : remote.getMessage()));
        }
        Object data = remote.getData();
        if (data instanceof Map<?, ?> map && map.get("records") instanceof List<?> records) {
            List<Map<String, Object>> out = new ArrayList<>();
            for (Object o : records) {
                if (o instanceof Map<?, ?>) out.add((Map<String, Object>) o);
            }
            return out;
        }
        if (data instanceof List<?> list) {
            List<Map<String, Object>> out = new ArrayList<>();
            for (Object o : list) {
                if (o instanceof Map<?, ?>) out.add((Map<String, Object>) o);
            }
            return out;
        }
        return List.of();
    }

    private Map<String, Object> findWinningQuote(String vdId, String vdMtrId) {
        Map<String, Object> best = null;
        Double bestPrice = null;
        LocalDateTime now = LocalDateTime.now();
        for (Map<String, Object> q : fetchQuotes()) {
            if (vdId != null && !vdId.equals(str(q.get("vdId")))) continue;
            if (!vdMtrId.equals(str(q.get("vdMtrId"))) && !vdMtrId.equals(str(q.get("mtrCodeId")))) continue;
            if (isExpired(q, now)) continue;
            Double cp = comparePrice(q);
            if (best == null || (cp != null && (bestPrice == null || cp < bestPrice))) {
                best = q;
                bestPrice = cp;
            }
        }
        return best;
    }

    private boolean isExpired(Map<String, Object> q, LocalDateTime now) {
        LocalDateTime end = parseDateTime(q.get("endDate"));
        return end != null && end.isBefore(now);
    }

    /** 比较价：优先含税价 itemPriceCpt，缺失回退未税价 itemPrice */
    private Double comparePrice(Map<String, Object> q) {
        Double cpt = toDouble(q, "itemPriceCpt");
        return cpt != null ? cpt : toDouble(q, "itemPrice");
    }

    private Double toDouble(Map<String, Object> q, String field) {
        if (q == null) return null;
        Object v = q.get(field);
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s && StringUtils.hasText(s)) {
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private LocalDateTime parseDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDateTime ldt) return ldt;
        String s = v.toString().trim();
        if (s.isEmpty()) return null;
        try {
            return LocalDateTime.parse(s);
        } catch (Exception ignored) {
        }
        try {
            return LocalDateTime.parse(s, DATETIME_FMT);
        } catch (Exception ignored) {
        }
        return null;
    }

    private String str(Object v) {
        return v == null ? null : v.toString();
    }

    private String firstText(String... values) {
        for (String v : values) {
            if (StringUtils.hasText(v)) return v;
        }
        return null;
    }
}
