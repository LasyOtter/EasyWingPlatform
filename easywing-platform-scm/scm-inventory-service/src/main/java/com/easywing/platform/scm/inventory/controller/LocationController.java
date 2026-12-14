package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 库位管理 控制器（Task 57）
 * <p>
 * 库位为 parentId 指向仓库的 Warehouse 行；编码在仓库内唯一；有库存库位不可停用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/warehouses/{id}/locations")
@Tag(name = "库位管理")
public class LocationController {

    private final WarehouseService warehouseService;

    public LocationController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping
    @Operation(summary = "库位列表")
    public Result<List<Warehouse>> list(@PathVariable String id) {
        return Result.ok(warehouseService.listLocations(id));
    }

    @PostMapping
    @Operation(summary = "新建库位（编码仓库内唯一）")
    public Result<Warehouse> create(@PathVariable String id, @RequestBody Warehouse location) {
        return Result.ok(warehouseService.createLocation(id, location));
    }

    @PutMapping("/{locationId}")
    @Operation(summary = "更新库位")
    public Result<Warehouse> update(@PathVariable String id,
            @PathVariable String locationId, @RequestBody Warehouse location) {
        return Result.ok(warehouseService.updateLocation(locationId, location));
    }

    @PutMapping("/{locationId}/disable")
    @Operation(summary = "停用库位（有库存禁止停用）")
    public Result<Void> disable(@PathVariable String id, @PathVariable String locationId) {
        warehouseService.disableLocation(locationId);
        return Result.ok();
    }
}
