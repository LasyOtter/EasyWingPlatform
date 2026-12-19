package com.easywing.platform.scm.inventory.service;

import java.util.Map;

/**
 * PDA 移动作业 服务接口（Task 70）
 * <p>
 * 扫码入库/出库/盘点，落地 MTR_Inventory 与 MTR_Transaction；
 * 入库同物料同库位同批次合并累加，出库校验可用数量，盘点写 MTR_QtyCheck*。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface PdaService {

    /**
     * 作业任务列表：按仓库库位聚合在库物料为待作业任务，并回显今日已提交流水。
     *
     * @param warehouseId 仓库 id（可选，空则全仓）
     * @param limit       返回条数上限（默认 100，最大 500）
     */
    Map<String, Object> tasks(String warehouseId, Integer limit);

    /**
     * 扫码识别：按条码（MtrCodeId 或 MtrCode）识别物料，校验颜色与仓库匹配。
     *
     * @param code        条码内容
     * @param warehouseId 仓库 id（可选；指定时校验该仓库有库存）
     * @param colorId     作业指定颜色（可选；不匹配即报错）
     * @param sizeId      作业指定尺码（回显用，MTR_Inventory 无尺码列）
     */
    Map<String, Object> scan(String code, String warehouseId, String colorId, String sizeId);

    /**
     * 提交作业。
     *
     * @param type                INBOUND / OUTBOUND / COUNT
     * @param mtrCodeId           物料编码（MtrCodeId）
     * @param qty                 数量（>0）
     * @param warehouseLocationId 库位 id（出库必填）
     * @param lotNumber           批次（可选）
     * @param orderNum            单号/来源（可选，盘点头部单号）
     * @param user                操作人（可选）
     */
    Map<String, Object> submit(
            String type,
            String mtrCodeId,
            Double qty,
            String warehouseLocationId,
            String lotNumber,
            String orderNum,
            String user);

    /**
     * 幂等提交（断网重传去重）。
     * <p>PDA 客户端离线排队后重传时，同一个 {@code requestId} 只会真正落库一次；
     * 重复提交原样返回首次结果（含 {@code duplicated=true}），不会重复加减库存。
     *
     * @param requestId 客户端生成的唯一请求号（重传必须保持一致）
     */
    Map<String, Object> submitOnce(
            String requestId,
            String type,
            String mtrCodeId,
            Double qty,
            String warehouseLocationId,
            String lotNumber,
            String orderNum,
            String user);

    /**
     * 批量提交（离线队列一次性重传）。逐条走 {@link #submitOnce}，单条失败不影响其余。
     *
     * @param items 待提交项，每项必须含 requestId
     */
    Map<String, Object> submitBatch(java.util.List<java.util.Map<String, Object>> items);
}
