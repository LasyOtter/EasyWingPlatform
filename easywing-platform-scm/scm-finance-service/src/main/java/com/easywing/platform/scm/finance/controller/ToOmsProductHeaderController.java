package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.ToOmsProductHeader;
import com.easywing.platform.scm.finance.service.ToOmsProductHeaderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * ToOmsProductHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/to-oms-product-headers")
@Tag(name = "ToOmsProductHeader")
public class ToOmsProductHeaderController {

    private final ToOmsProductHeaderService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;
    private final com.easywing.platform.scm.finance.integration.OutboundConnector outboundConnector;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public ToOmsProductHeaderController(ToOmsProductHeaderService service,
                                        org.springframework.jdbc.core.JdbcTemplate jdbcTemplate,
                                        com.easywing.platform.scm.finance.integration.OutboundConnector outboundConnector,
                                        com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
        this.outboundConnector = outboundConnector;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ToOmsProductHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ToOmsProductHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ToOmsProductHeader::getHeadId);
        Page<ToOmsProductHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ToOmsProductHeader> detail(@PathVariable String id) {
        ToOmsProductHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ToOmsProductHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ToOmsProductHeader> create(@RequestBody ToOmsProductHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ToOmsProductHeader> update(@PathVariable String id, @RequestBody ToOmsProductHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ToOmsProductHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ToOmsProductHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    /**
     * 大货款号同步 OMS（原 {@code DS/ItemToOms/ToOms} / {@code ToOms2}）。
     * <p>原系统流程：按明细行取 ItemSpu → 调 OMS 接口 → 回写同步状态。
     * 新系统 OMS 尚是占位端点（用户已确认预留），这里保留完整的业务编排，
     * 状态与报文如实落库，等真实 OMS 地址接入后无需改动业务代码。
     *
     * @param request {@code lineIds} 指定明细行（为空则同步全部待同步行）
     */
    @PostMapping("/sync-to-oms")
    @Operation(summary = "同步大货款号到 OMS（原 ToOms / ToOms2）")
    public Result<Map<String, Object>> syncToOms(@RequestBody(required = false) SyncToOmsRequest request) {
        List<String> lineIds = request == null ? null : request.lineIds();
        if (lineIds != null && lineIds.isEmpty()) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "参数不能为空");
        }

        // 取待同步行：指定行则按行取，否则取全部未成功同步的行
        String sql = """
                SELECT l.LineId AS lineId, l.HeadId AS headId, l.ItemSpu AS itemSpu, l.ColorCode AS colorCode
                FROM LOG_ToOmsProductLine l
                JOIN LOG_ToOmsProductHeader h ON h.HeadId = l.HeadId
                """;
        List<Map<String, Object>> lines;
        if (lineIds != null && !lineIds.isEmpty()) {
            String placeholders = String.join(",", java.util.Collections.nCopies(lineIds.size(), "?"));
            lines = jdbcTemplate.queryForList(sql + " WHERE l.LineId IN (" + placeholders + ")", lineIds.toArray());
        } else {
            lines = jdbcTemplate.queryForList(sql + " WHERE h.Status IS NULL OR h.Status <> 1");
        }
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }

        int success = 0;
        int fail = 0;
        List<String> errors = new java.util.ArrayList<>();
        Map<String, List<Map<String, Object>>> byHead = new java.util.LinkedHashMap<>();
        for (Map<String, Object> l : lines) {
            Object headId = valueOf(l, "HeadId");
            byHead.computeIfAbsent(String.valueOf(headId), k -> new java.util.ArrayList<>()).add(l);
        }

        for (Map.Entry<String, List<Map<String, Object>>> en : byHead.entrySet()) {
            String headId = en.getKey();
            List<String> spus = new java.util.ArrayList<>();
            for (Map<String, Object> l : en.getValue()) {
                Object spu = valueOf(l, "ItemSpu");
                if (spu != null && StringUtils.hasText(String.valueOf(spu))) {
                    spus.add(String.valueOf(spu));
                }
            }
            String content = String.join(",", spus);
            com.easywing.platform.scm.finance.integration.OutboundConnector.CallResult result;
            try {
                // OMS 端点为占位配置；接入真实地址后无需改代码
                String payload = objectMapper.writeValueAsString(Map.of("itemSpus", spus));
                result = outboundConnector.call("OMS", "product.sync", payload);
            } catch (Exception ex) {
                result = com.easywing.platform.scm.finance.integration.OutboundConnector.CallResult
                        .fail(ex.getMessage() == null ? ex.toString() : ex.getMessage());
            }
            boolean ok = result != null && result.success();
            // 回写同步结果（原系统同样回写状态与报文）
            jdbcTemplate.update("""
                    UPDATE LOG_ToOmsProductHeader
                    SET Status = ?, ToOmsContent = ?, OmsReturnContent = ?, SynLog = ?, ModifyDate = ?
                    WHERE HeadId = ?
                    """, ok ? 1 : 0, content,
                    result == null ? null : result.response(),
                    ok ? "同步成功" : (result == null ? "无响应" : result.error()),
                    java.time.LocalDateTime.now(), headId);
            if (ok) {
                success += spus.size();
            } else {
                fail += spus.size();
                errors.add(headId + ": " + (result == null ? "无响应" : result.error()));
            }
        }

        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("successCount", success);
        out.put("failCount", fail);
        out.put("allSuccess", fail == 0);
        out.put("messages", errors);
        return Result.ok(out);
    }

    /** 大小写无关读取 Map 值（MySQL 驱动键名大小写不保证） */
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

    /** 同步请求体 */
    record SyncToOmsRequest(List<String> lineIds) {}
}
