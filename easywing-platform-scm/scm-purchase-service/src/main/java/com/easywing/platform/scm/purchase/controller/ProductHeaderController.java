package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import com.easywing.platform.scm.purchase.mapper.ProductHeaderMapper;
import com.easywing.platform.scm.purchase.service.ProductHeaderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 采购订单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/orders")
@Tag(name = "采购订单")
public class ProductHeaderController {

    private final ProductHeaderService service;
    private final com.easywing.platform.scm.purchase.client.SystemWorkflowClient workflowClient;
    private final ProductHeaderMapper productHeaderMapper;

    public ProductHeaderController(
            ProductHeaderService service,
            com.easywing.platform.scm.purchase.client.SystemWorkflowClient workflowClient,
            ProductHeaderMapper productHeaderMapper) {
        this.service = service;
        this.workflowClient = workflowClient;
        this.productHeaderMapper = productHeaderMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ProductHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ProductHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ProductHeader::getHeadId);
        Page<ProductHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ProductHeader> detail(@PathVariable String id) {
        ProductHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ProductHeader> create(@RequestBody ProductHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ProductHeader> update(@PathVariable String id, @RequestBody ProductHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过")
    public Result<Void> approve(@PathVariable String id, @RequestBody(required = false) ApproveRequest req) {
        String user = req != null ? req.getApproveUser() : null;
        String opinion = req != null ? req.getOpinion() : null;
        service.approve(id, user, opinion);
        return Result.ok();
    }

    @GetMapping("/{id}/audits")
    @Operation(summary = "审批记录时间线（SYS_AuditHis，含审批意见/驳回原因）")
    public Result<Object> audits(@PathVariable String id) {
        Result<Object> remote = workflowClient.auditsByBsn(id);
        if (remote == null || !remote.isSuccess()) {
            throw new BizException(
                    ErrorCode.OPERATION_NOT_ALLOWED, "审批记录查询失败: " + (remote == null ? "无响应" : remote.getMessage()));
        }
        return remote;
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核驳回")
    public Result<Void> reject(@PathVariable String id, @RequestBody RejectRequest req) {
        service.reject(id, req.getRejectUser(), req.getReason());
        return Result.ok();
    }

    /**
     * 采购单打印数据（原 {@code Print_PurOrder}、{@code Print_PurOrder2}、{@code CostOrder_Print}）。
     * <p>返回抬头 + 明细行 + 合计，前端据此渲染打印模板；不在此处生成 PDF，
     * 避免后端与打印样式耦合（原系统也是「页面 + 打印样式」实现）。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "采购单打印数据（抬头+明细+合计）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        ProductHeader head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        java.util.List<java.util.Map<String, Object>> lines = productHeaderMapper.selectPrintLines(id);
        double qtyTotal = 0d;
        double amtTotal = 0d;
        for (java.util.Map<String, Object> l : lines) {
            qtyTotal += toDouble(l.get("qtyTotal"));
            amtTotal += toDouble(l.get("lineAmt"));
        }
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("lines", lines);
        java.util.Map<String, Object> summary = new java.util.LinkedHashMap<>();
        summary.put("qtyTotal", qtyTotal);
        summary.put("amtTotal", amtTotal);
        out.put("summary", summary);
        return Result.ok(out);
    }

    /**
     * 采购合同（撞款）打印数据（原 {@code PO/Product/Print_PoContract_ZK}）。
     * <p>与采购单打印的差异：这是**带甲乙方与合同条款的外发合同**，需要
     * ① 甲方固定抬头（原系统硬编码「广州市云格电子商务有限公司」及地址）
     * ② 乙方取订单分配到的供应商（名称优先 FncVdName）
     * ③ 单价 = 成本单(NewCost/BillCost) × Sys_Config `PO_PRODUCT_COM`.ParaValue2 倍数
     * ④ 按制单号+SKC 反查订单（原 ZK 撞款场景：只给 SKC 也要能打出合同）
     *
     * @param orderNum 制单号；为空时按 {@code skcCode} 反查最近一张已审、生产中、已分配工厂的制单
     * @param skcCode  大货款号或 SKC
     */
    @GetMapping("/contract-print-data")
    @Operation(summary = "采购合同（撞款）打印数据（甲乙方+条款+单价倍数）")
    public Result<java.util.Map<String, Object>> contractPrintData(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String orderNum,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String skcCode) {
        String resolved = orderNum;
        if (!org.springframework.util.StringUtils.hasText(resolved)) {
            if (!org.springframework.util.StringUtils.hasText(skcCode)) {
                throw new BizException(ErrorCode.MISSING_PARAMETER, "制单号与款号至少传一个");
            }
            List<String> found = productHeaderMapper.selectOrderNumBySkc(skcCode.trim());
            if (found.isEmpty()) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该款号对应的已审核采购单");
            }
            resolved = found.get(0);
        }

        List<java.util.Map<String, Object>> lines = productHeaderMapper.selectContractPrintLines(resolved);
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "无数据！");
        }

        List<java.util.Map<String, Object>> vds = productHeaderMapper.selectContractVendor(resolved);
        if (vds.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到供应商信息！");
        }

        java.util.Map<String, Object> summary = new java.util.LinkedHashMap<>();
        String[] sizeKeys = {"qtyXS", "qtyS", "qtyM", "qtyL", "qtyXL", "qtyXXL", "qtyXXXL", "qtyTotal"};
        for (String k : sizeKeys) {
            double sum = 0d;
            for (java.util.Map<String, Object> l : lines) {
                sum += toDouble(l.get(k));
            }
            summary.put(k, sum);
        }
        double amtTotal = 0d;
        for (java.util.Map<String, Object> l : lines) {
            amtTotal += toDouble(l.get("poAmt"));
        }
        summary.put("poAmtTotal", Math.round(amtTotal * 100d) / 100d);

        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("orderNum", resolved);
        // 甲方抬头：原系统固定地址与名称（OrgInfo 注释掉改为硬编码）
        java.util.Map<String, Object> partyA = new java.util.LinkedHashMap<>();
        partyA.put("printName", "广州市云格电子商务有限公司");
        partyA.put("printAddr", "广州市海珠区大干围海珠创意产业园10栋3楼");
        out.put("partyA", partyA);
        out.put("partyB", vds.get(0));
        out.put("lines", lines);
        out.put("summary", summary);
        return Result.ok(out);
    }

    private static double toDouble(Object v) {
        return v instanceof Number n ? n.doubleValue() : 0d;
    }

    /** 审核请求 */
    public static class ApproveRequest {
        private String approveUser;
        private String opinion;

        public String getApproveUser() {
            return approveUser;
        }

        public void setApproveUser(String approveUser) {
            this.approveUser = approveUser;
        }

        public String getOpinion() {
            return opinion;
        }

        public void setOpinion(String opinion) {
            this.opinion = opinion;
        }
    }

    /** 驳回请求 */
    public static class RejectRequest {
        private String rejectUser;
        private String reason;

        public String getRejectUser() {
            return rejectUser;
        }

        public void setRejectUser(String rejectUser) {
            this.rejectUser = rejectUser;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
