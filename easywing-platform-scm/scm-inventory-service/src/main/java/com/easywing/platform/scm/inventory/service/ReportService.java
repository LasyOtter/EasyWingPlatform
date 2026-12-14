package com.easywing.platform.scm.inventory.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 库存报表 服务接口（Task 67）
 * <p>
 * 基于 MTR_Transaction（流水）与 MTR_Inventory（现存）计算：
 * 收发存汇总（期初/入库/出库/期末）、流水明细、多维度统计。
 * 数据口径：期末 = 期初 + 入库 − 出库；存量行无期间归属，故期初由“当前存量 − 期间净变动”倒推。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ReportService {

    /**
     * 收发存汇总。
     *
     * @param start     期间开始（必填）
     * @param end       期间结束（必填，含当日）
     * @param warehouseId 仓库 id（可选，按库位归属过滤）
     * @param mtrCodeId   物料编码 id（可选）
     * @param groupBy     维度：none/mtr/warehouse/day/month
     */
    Map<String, Object> summary(LocalDate start, LocalDate end, String warehouseId,
                                String mtrCodeId, String groupBy);

    /** 流水明细（期间/仓库/物料过滤，分页） */
    Map<String, Object> detail(LocalDate start, LocalDate end, String warehouseId,
                               String mtrCodeId, Integer page, Integer size);

    /** 多维度统计（按物料/颜色/仓库/日/月聚合入库出库净额与现存） */
    List<Map<String, Object>> dimension(LocalDate start, LocalDate end, String dimension,
                                        String warehouseId);

    /**
     * 导出 CSV（UTF-8 BOM，Excel 可直接打开）。
     *
     * @param reportType summary/detail/dimension
     */
    String exportCsv(String reportType, LocalDate start, LocalDate end, String warehouseId,
                     String mtrCodeId, String groupBy);
}
