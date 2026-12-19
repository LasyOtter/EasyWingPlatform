package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.TakeMtrHeader;
import com.easywing.platform.scm.inventory.entity.TakeMtrOutHeader;
import com.easywing.platform.scm.inventory.mapper.InventoryLookupMapper;
import com.easywing.platform.scm.inventory.service.InvOrderNumGenerator;
import com.easywing.platform.scm.inventory.service.TakeMtrHeaderService;
import com.easywing.platform.scm.inventory.service.TakeMtrOutHeaderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 物料领料单（新）/ 出库单（新）业务端点（原 {@code MTR/TakeMtr2}、{@code MTR/TakeMtrOut2}）。
 * <p>补齐原系统的三条核心口径：
 * <ol>
 *   <li>领料单号由 {@code BASE_OrderNum} 自动生成（类别 H），不由前端传入</li>
 *   <li>领料单按明细统计出库状态：无明细为空、全部已出库为「已出库」、存在待出库为「待出库」</li>
 *   <li>出库单必须挂到存在的领料单（K 类单号自动生成），列表回填领料单号/品牌与物料编码串</li>
 * </ol>
 */
@RestController
@RequestMapping("/api/v1/mtr-biz")
@Tag(name = "物料领料与出库（新）")
public class TakeMtrBizController {

    private final TakeMtrHeaderService takeService;
    private final TakeMtrOutHeaderService outService;
    private final InvOrderNumGenerator orderNumGenerator;
    private final InventoryLookupMapper lookupMapper;

    public TakeMtrBizController(
            TakeMtrHeaderService takeService,
            TakeMtrOutHeaderService outService,
            InvOrderNumGenerator orderNumGenerator,
            InventoryLookupMapper lookupMapper) {
        this.takeService = takeService;
        this.outService = outService;
        this.orderNumGenerator = orderNumGenerator;
        this.lookupMapper = lookupMapper;
    }

    private static Object valueOf(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    @GetMapping("/take-mtrs")
    @Operation(summary = "领料单列表（原 TakeMtr2._Data：品牌回填 + 明细数/待出库数/出库状态）")
    public Result<PageResult<Map<String, Object>>> takeMtrs(
            PageQuery query,
            @RequestParam(required = false) String orderNum,
            @RequestParam(required = false) String takeUser) {
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum.trim() : null;
        String takeUserFilter = StringUtils.hasText(takeUser) ? takeUser.trim() : null;
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = lookupMapper.countTakeMtrs(orderNumFilter, takeUserFilter);
        List<Map<String, Object>> rows =
                lookupMapper.selectTakeMtrs(orderNumFilter, takeUserFilter, pageSize, (pageNum - 1) * pageSize);
        for (Map<String, Object> r : rows) {
            Object lines = valueOf(r, "lineCount");
            Object notOut = valueOf(r, "notOutCount");
            long lc = lines instanceof Number n ? n.longValue() : 0;
            long no = notOut instanceof Number n ? n.longValue() : 0;
            r.put("lineStatus", lc == 0 ? null : (no == 0 ? "已出库" : "待出库"));
        }
        return Result.ok(PageResult.of(rows, total));
    }

    /** 领料单新增请求体（原 TakeMtr2._Add 可编辑字段） */
    public record TakeMtrRequest(
            String vdId,
            String orderCatagory,
            String relOrderNum,
            String itemSpu,
            String takeUser,
            String takeCatagory,
            String remark) {}

    @PostMapping("/take-mtrs")
    @Operation(summary = "新增领料单（单号自动生成，类别 H）")
    public Result<TakeMtrHeader> createTakeMtr(@RequestBody TakeMtrRequest req) {
        TakeMtrHeader e = new TakeMtrHeader();
        e.setVdId(StringUtils.hasText(req.vdId()) ? req.vdId() : " ");
        e.setOrderNum(orderNumGenerator.next(InvOrderNumGenerator.CAT_TAKE_MTR));
        e.setOrderCatagory(req.orderCatagory());
        e.setRelOrderNum(req.relOrderNum());
        e.setItemSpu(req.itemSpu());
        e.setTakeUser(req.takeUser());
        e.setTakeCatagory(req.takeCatagory());
        e.setRemark(req.remark());
        takeService.save(e);
        return Result.ok(e);
    }

    @GetMapping("/take-mtrs/{headId}/lines")
    @Operation(summary = "领料单明细（回填物料编码、名称、颜色、申请/实领数量）")
    public Result<List<Map<String, Object>>> takeMtrLines(@PathVariable String headId) {
        return Result.ok(lookupMapper.selectTakeMtrLines(headId));
    }

    @GetMapping("/take-mtr-outs")
    @Operation(summary = "出库单列表（原 TakeMtrOut2._Data：回填领料单号/品牌/物料编码串）")
    public Result<PageResult<Map<String, Object>>> takeMtrOuts(
            PageQuery query, @RequestParam(required = false) String orderNum) {
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum.trim() : null;
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = lookupMapper.countTakeMtrOuts(orderNumFilter);
        List<Map<String, Object>> rows =
                lookupMapper.selectTakeMtrOuts(orderNumFilter, pageSize, (pageNum - 1) * pageSize);
        return Result.ok(PageResult.of(rows, total));
    }

    @PostMapping("/take-mtr-outs")
    @Operation(summary = "新增出库单（领料单必须存在，单号自动生成，类别 K）")
    public Result<TakeMtrOutHeader> createTakeMtrOut(@RequestBody Map<String, Object> body) {
        String takeMtrId = body.get("takeMtrId") == null ? null : String.valueOf(body.get("takeMtrId"));
        if (!StringUtils.hasText(takeMtrId) || takeService.getById(takeMtrId) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "领料单不存在！");
        }
        TakeMtrOutHeader e = new TakeMtrOutHeader();
        e.setTakeMtrId(takeMtrId);
        e.setOrderNum(orderNumGenerator.next(InvOrderNumGenerator.CAT_TAKE_MTR_OUT));
        e.setRemark(body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        outService.save(e);
        return Result.ok(e);
    }

    @DeleteMapping("/take-mtr-outs/{headId}")
    @Operation(summary = "删除出库单（明细一并清理）")
    public Result<Void> deleteTakeMtrOut(@PathVariable String headId) {
        if (outService.getById(headId) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "出库单不存在: " + headId);
        }
        lookupMapper.deleteTakeMtrOutLines(headId);
        outService.removeById(headId);
        return Result.ok();
    }

    /**
     * 库存异动报表（原 {@code MTR/InvTransaction._Data}）。
     * <p>原视图关联多张单据表取单号；新库按异动类型从对应来源单取号，
     * 类型映射与原系统一致：1采购入库/2正常出库/3余料入库/4盘盈/5盘亏/6调拨出库/7调拨入库/8赠品入库。
     */
    @GetMapping("/inv-transactions")
    @Operation(summary = "库存异动报表（异动类型+来源单号+物料/颜色/仓库回填）")
    public Result<PageResult<Map<String, Object>>> invTransactions(
            PageQuery query,
            @RequestParam(required = false) String mtrCode,
            @RequestParam(required = false) String transactionType) {
        String mtrCodeFilter = StringUtils.hasText(mtrCode) ? mtrCode.trim() : null;
        String typeFilter = StringUtils.hasText(transactionType) ? transactionType.trim() : null;
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = lookupMapper.countInvTransactions(mtrCodeFilter, typeFilter);
        List<Map<String, Object>> rows =
                lookupMapper.selectInvTransactions(mtrCodeFilter, typeFilter, pageSize, (pageNum - 1) * pageSize);

        // 来源单号按异动类型从对应单据回填（原视图 JOIN 的等价实现）
        for (Map<String, Object> r : rows) {
            String type = String.valueOf(valueOf(r, "transactionType"));
            Object sourceHead = valueOf(r, "sourceHeadId");
            if (sourceHead == null) {
                r.put("sourceOrderNum", null);
                continue;
            }
            String table =
                    switch (type) {
                        case "2" -> "MTR_TakeMtrOutHeader";
                        case "3", "8" -> "MTR_OddMtrInHeader";
                        case "4", "5" -> "MTR_QtyCheckHeader";
                        case "6", "7" -> "MTR_InvTransferHeader";
                        default -> null;
                    };
            if (table == null) {
                r.put("sourceOrderNum", null);
                continue;
            }
            List<Map<String, Object>> src = lookupMapper.selectOrderNumOfSource(table, String.valueOf(sourceHead));
            r.put("sourceOrderNum", src.isEmpty() ? null : valueOf(src.get(0), "OrderNum"));
        }
        return Result.ok(PageResult.of(rows, total));
    }
}
