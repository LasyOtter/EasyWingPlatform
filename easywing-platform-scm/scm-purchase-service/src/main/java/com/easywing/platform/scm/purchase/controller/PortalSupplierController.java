package com.easywing.platform.scm.purchase.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.InventoryVendorMaterialClient;
import com.easywing.platform.scm.purchase.entity.Vendor;
import com.easywing.platform.scm.purchase.service.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 供应商协同门户 控制器（Task 82）
 * <p>
 * 供应商主数据 VD_Vendor 在采购服务本地；
 * 供应商物料 MTR_VdMateriel 在库存服务，Feign 查询后按供应商过滤。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/portal/supplier")
@Tag(name = "供应商协同门户")
public class PortalSupplierController {

    private final VendorService vendorService;
    private final InventoryVendorMaterialClient vendorMaterialClient;

    public PortalSupplierController(VendorService vendorService, InventoryVendorMaterialClient vendorMaterialClient) {
        this.vendorService = vendorService;
        this.vendorMaterialClient = vendorMaterialClient;
    }

    @GetMapping
    @Operation(summary = "供应商列表（本地 VD_Vendor）")
    public Result<List<Vendor>> list() {
        return Result.ok(vendorService.list());
    }

    @GetMapping("/{id}")
    @Operation(summary = "供应商详情（本地 VD_Vendor）")
    public Result<Vendor> detail(@PathVariable String id) {
        Vendor entity = vendorService.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/materials")
    @Operation(summary = "供应商物料清单（Feign 库存服务 MTR_VdMateriel 过滤）")
    public Result<List<Object>> materials(@PathVariable String id) {
        if (vendorService.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        Result<Object> remote = vendorMaterialClient.list(id);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "供应商物料查询失败: " + remote.getMessage());
        }
        if (remote.getData() instanceof List<?> list) {
            return Result.ok(list.stream()
                    .filter(o -> o instanceof Map<?, ?> m
                            && (id.equals(m.get("vdId")) || id.equals(m.get("vendorId"))))
                    .map(o -> (Object) o)
                    .toList());
        }
        return Result.ok(List.of());
    }
}
