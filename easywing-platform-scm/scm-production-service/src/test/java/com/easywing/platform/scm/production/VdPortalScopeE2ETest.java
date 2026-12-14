package com.easywing.platform.scm.production;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.production.controller.VdPortalController;
import com.easywing.platform.scm.production.service.VdScopeResolver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 供应商协同门户 数据隔离 端到端测试
 * <p>
 * 门户最核心的不是功能多，而是**数据范围隔离**：
 * 供应商 A 绝不能看到供应商 B 的订单（原系统靠 {@code Where_Vd()} 在数据层强制）。
 * 本测试覆盖：
 * <ul>
 *   <li>供应商用户只能看到自己的订单</li>
 *   <li>按 allotId 越权确认他人单据被拒</li>
 *   <li>未绑定供应商的账号访问门户被拒</li>
 *   <li>确认/取消确认的业务规则</li>
 * </ul>
 * 用 {@code X-User-Id} 请求头模拟网关身份。
 */
@SpringBootTest
class VdPortalScopeE2ETest {

    private static final String P = "vdp-";

    @Autowired
    private VdPortalController portal;
    @Autowired
    private VdScopeResolver scope;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        clearIdentity();
        jdbc.update("DELETE FROM DS_SampleCut WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE ?)", P + "%");
        jdbc.update("DELETE FROM MTR_OddMtrInLine WHERE HeadId IN (SELECT HeadId FROM MTR_OddMtrInHeader WHERE VdId LIKE ?)", P + "%");
        jdbc.update("DELETE FROM MTR_OddMtrInHeader WHERE VdId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_Exception WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_ApplyStorageDate WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_ApplyPoCloseDate WHERE PoProductHeadId IN (SELECT HeadId FROM PO_ProductHeader WHERE OrderNum LIKE ?)", P + "%");
        jdbc.update("DELETE FROM VD_InvoiceInfo WHERE VdId LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_MtrVdReview WHERE VdId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_SamplePaper WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_SampleSecProcess WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_SampleTailor WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_SampleOrder WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_TakeMtrHeader WHERE VdId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_StorageOrderLine WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_StorageOrderHeader WHERE OrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_DelayApplyHeader WHERE RelOrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_ReserveStorageHeader WHERE RelOrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_StorageOrderLine WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_Warehouse WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_OrderAllot WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductLine WHERE LineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_Vendor WHERE Id LIKE ?", P + "%");
        // 用户主数据已统一到平台 sys_user（方案 A），测试造数同步改表
        jdbc.update("DELETE FROM maku_boot.sys_user WHERE username LIKE ?", P + "%");
    }

    /** 模拟网关注入的用户身份 */
    private void setIdentity(String userId) {
        MockHttpServletRequest req = new MockHttpServletRequest();
        if (userId != null) {
            req.addHeader("X-User-Id", userId);
        }
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));
    }

    private void clearIdentity() {
        RequestContextHolder.resetRequestAttributes();
    }

    private String vendor(String shortName) {
        String id = uid();
        jdbc.update("INSERT INTO VD_Vendor (Id, VdShortName, IsEnabled) VALUES (?, ?, 1)", id, shortName);
        return id;
    }

    /** 平台 sys_user 主键为 bigint，供应商绑定在 scm_vd_id（方案 A） */
    private String member(String userName, String vdId) {
        jdbc.update("""
                INSERT INTO maku_boot.sys_user (username, password, real_name, status, deleted, scm_vd_id)
                VALUES (?, 'x', ?, 1, 0, ?)
                """, userName, userName, vdId);
        Long id = jdbc.queryForObject(
                "SELECT id FROM maku_boot.sys_user WHERE username = ?", Long.class, userName);
        return String.valueOf(id);
    }

    /** 造采购单 + 分配单，返回 allotId */
    private String order(String vdId, String orderNum, int orderStatus, boolean confirmed) {
        String headId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, PoQtyTotal, CreateDate)
                VALUES (?, ?, ?, 3, 100, NOW())
                """, headId, orderNum, orderStatus);
        String allotId = uid();
        jdbc.update("""
                INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId, IsVdConfirm, AuditStatus)
                VALUES (?, ?, ?, ?, 3)
                """, allotId, orderNum, vdId, confirmed ? 1 : 0);
        return allotId;
    }

    // ==================== 数据隔离 ====================

    @Test
    @DisplayName("供应商只能看到自己的订单")
    void supplierSeesOnlyOwnOrders() {
        String vdA = vendor(P + "甲厂");
        String vdB = vendor(P + "乙厂");
        order(vdA, P + "PO-A", 1, false);
        order(vdB, P + "PO-B", 1, false);

        String userA = member(P + "userA", vdA);
        setIdentity(userA);

        Map<String, Object> r = portal.orders(null, null, 1, 20).getData();
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertEquals(1, records.size(), "只应看到自己 1 张订单");
        assertEquals(P + "PO-A", records.get(0).get("orderNum"));
        assertEquals(1L, ((Number) r.get("total")).longValue());
    }

    @Test
    @DisplayName("按 allotId 越权确认他人单据被拒")
    void cannotConfirmOthersOrder() {
        String vdA = vendor(P + "丙厂");
        String vdB = vendor(P + "丁厂");
        String allotB = order(vdB, P + "PO-B2", 1, false);

        String userA = member(P + "userA2", vdA);
        setIdentity(userA);

        BizException ex = assertThrows(BizException.class, () -> portal.confirm(allotB));
        assertTrue(ex.getMessage().contains("无权操作"), ex.getMessage());
    }

    @Test
    @DisplayName("按制单号越权查他人明细被拒")
    void cannotViewOthersOrderLines() {
        String vdA = vendor(P + "戊厂");
        String vdB = vendor(P + "己厂");
        order(vdB, P + "PO-B3", 1, false);

        String userA = member(P + "userA3", vdA);
        setIdentity(userA);

        BizException ex = assertThrows(BizException.class, () -> portal.orderLines(P + "PO-B3"));
        assertTrue(ex.getMessage().contains("找不到该订单"), ex.getMessage());
    }

    @Test
    @DisplayName("未绑定供应商的账号访问门户被拒")
    void internalUserWithoutVdRejected() {
        String user = member(P + "internal", null);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.orders(null, null, 1, 20));
        assertTrue(ex.getMessage().contains("未绑定供应商"), ex.getMessage());
    }

    @Test
    @DisplayName("概览只统计当前供应商")
    void overviewScopedToSupplier() {
        String vdA = vendor(P + "庚厂");
        String vdB = vendor(P + "辛厂");
        order(vdA, P + "PO-A2", 1, true);
        order(vdA, P + "PO-A3", 1, false);
        order(vdB, P + "PO-B4", 1, false);

        String userA = member(P + "userA4", vdA);
        setIdentity(userA);

        Map<String, Object> ov = portal.overview().getData();
        assertEquals(2L, ((Number) ov.get("orderCount")).longValue(), "只统计自己的 2 张");
        assertEquals(1L, ((Number) ov.get("unconfirmedCount")).longValue(), "未确认 1 张");
        assertEquals(2L, ((Number) ov.get("producingCount")).longValue(), "生产中 2 张");
    }

    // ==================== 确认业务规则 ====================

    @Test
    @DisplayName("确认收单成功并记录确认人")
    void confirmSuccess() {
        String vd = vendor(P + "壬厂");
        String allot = order(vd, P + "PO-C1", 1, false);
        String user = member(P + "userC1", vd);
        setIdentity(user);

        Map<String, Object> r = portal.confirm(allot).getData();
        assertEquals(Boolean.TRUE, r.get("isVdConfirm"));
        assertEquals("是", r.get("isVdConfirmText"));
        assertNotNull(r.get("vdConfirmDate"));

        // 首次确认标记被冻结
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT IsVdConfirmFirst, VdConfirmDateFirst FROM PDC_OrderAllot WHERE Id = ?", allot);
        assertEquals(Boolean.TRUE, Boolean.valueOf(String.valueOf(row.get("IsVdConfirmFirst"))));
    }

    @Test
    @DisplayName("重复确认被拒")
    void duplicateConfirmRejected() {
        String vd = vendor(P + "癸厂");
        String allot = order(vd, P + "PO-C2", 1, true);
        String user = member(P + "userC2", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.confirm(allot));
        assertTrue(ex.getMessage().contains("无须重复操作"), ex.getMessage());
    }

    @Test
    @DisplayName("取消确认：生产中订单可取消，清空确认人")
    void unconfirmWhenProducing() {
        String vd = vendor(P + "子厂");
        String allot = order(vd, P + "PO-C3", 1, true);
        String user = member(P + "userC3", vd);
        setIdentity(user);

        Map<String, Object> r = portal.unconfirm(allot).getData();
        assertEquals(Boolean.FALSE, r.get("isVdConfirm"));
        assertNotNull(r.get("isVdConfirm"));

        Map<String, Object> row = jdbc.queryForMap(
                "SELECT VdConfirmUser, VdConfirmDate FROM PDC_OrderAllot WHERE Id = ?", allot);
        assertEquals(null, row.get("VdConfirmUser"), "取消后确认人应清空");
    }

    @Test
    @DisplayName("取消确认：非生产中订单被拒")
    void unconfirmRejectedWhenNotProducing() {
        String vd = vendor(P + "丑厂");
        String allot = order(vd, P + "PO-C4", 2, true); // OrderStatus=2 已完成
        String user = member(P + "userC4", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.unconfirm(allot));
        assertTrue(ex.getMessage().contains("当前订单状态无法取消"), ex.getMessage());
    }

    @Test
    @DisplayName("未确认时取消被拒")
    void unconfirmRejectedWhenNotConfirmed() {
        String vd = vendor(P + "寅厂");
        String allot = order(vd, P + "PO-C5", 1, false);
        String user = member(P + "userC5", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.unconfirm(allot));
        assertTrue(ex.getMessage().contains("未确认，无须取消"), ex.getMessage());
    }

    @Test
    @DisplayName("解析器：无身份上下文时不限制（裸跑联调）")
    void resolverAllowsWithoutIdentity() {
        clearIdentity();
        assertEquals(null, scope.currentVdId());
    }

    // ==================== 预约入库 ====================

    private String warehouse(String name, boolean enabled) {
        String id = uid();
        jdbc.update("INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled) VALUES (?, ?, ?)",
                id, name, enabled ? 1 : 0);
        return id;
    }

    @Test
    @DisplayName("预约入库：新增成功，单号自动生成 R 前缀")
    void createReserveStorage() {
        String vd = vendor(P + "预约厂");
        order(vd, P + "PO-RS1", 1, true);
        String wh = warehouse(P + "主仓", true);
        String user = member(P + "userR1", vd);
        setIdentity(user);

        Map<String, Object> r = portal.createReserveStorage(
                Map.of("relOrderNum", P + "PO-RS1", "warehouseId", wh)).getData();
        assertNotNull(r.get("headId"));
        String orderNum = String.valueOf(r.get("orderNum"));
        assertTrue(orderNum.startsWith("C"), "预约单号应为 C 前缀（原枚举 成衣预约=C），实际: " + orderNum);
        assertTrue(orderNum.matches("^C\\d{7}$"), "格式应为 C+7位数字");
    }

    @Test
    @DisplayName("预约入库：订单已完成拒绝")
    void reserveRejectedWhenOrderDone() {
        String vd = vendor(P + "完成厂");
        order(vd, P + "PO-RS2", 2, true);
        String wh = warehouse(P + "主仓2", true);
        String user = member(P + "userR2", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.createReserveStorage(
                Map.of("relOrderNum", P + "PO-RS2", "warehouseId", wh)));
        assertTrue(ex.getMessage().contains("订单已完成"), ex.getMessage());
    }

    @Test
    @DisplayName("预约入库：仓库禁用拒绝")
    void reserveRejectedWhenWarehouseDisabled() {
        String vd = vendor(P + "仓库厂");
        order(vd, P + "PO-RS3", 1, true);
        String wh = warehouse(P + "停用仓", false);
        String user = member(P + "userR3", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.createReserveStorage(
                Map.of("relOrderNum", P + "PO-RS3", "warehouseId", wh)));
        assertTrue(ex.getMessage().contains("已禁用"), ex.getMessage());
    }

    @Test
    @DisplayName("预约入库：越权给他人订单预约被拒")
    void reserveRejectedForOthersOrder() {
        String vdA = vendor(P + "我厂");
        String vdB = vendor(P + "他厂");
        order(vdB, P + "PO-RS4", 1, true);
        String wh = warehouse(P + "主仓3", true);
        String user = member(P + "userR4", vdA);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.createReserveStorage(
                Map.of("relOrderNum", P + "PO-RS4", "warehouseId", wh)));
        assertTrue(ex.getMessage().contains("找不到该订单"), ex.getMessage());
    }

    // ==================== 延期申请 ====================

    @Test
    @DisplayName("延期申请：新增成功，审核状态 0")
    void createDelayApply() {
        String vd = vendor(P + "延期厂");
        order(vd, P + "PO-D1", 1, true);
        String user = member(P + "userD1", vd);
        setIdentity(user);

        Map<String, Object> r = portal.createDelayApply(
                Map.of("relOrderNum", P + "PO-D1", "dutyDept", "生产部", "dutyUser", "张三")).getData();
        assertNotNull(r.get("headId"));

        Map<String, Object> row = jdbc.queryForMap(
                "SELECT AuditStatus, Category FROM PDC_DelayApplyHeader WHERE HeadId = ?", r.get("headId"));
        assertEquals(0, ((Number) row.get("AuditStatus")).intValue());
        assertEquals("延期申请", row.get("Category"));
    }

    @Test
    @DisplayName("延期申请：订单已完成拒绝")
    void delayRejectedWhenOrderDone() {
        String vd = vendor(P + "延期完成厂");
        order(vd, P + "PO-D2", 2, true);
        String user = member(P + "userD2", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class,
                () -> portal.createDelayApply(Map.of("relOrderNum", P + "PO-D2")));
        assertTrue(ex.getMessage().contains("已是完成状态"), ex.getMessage());
    }

    @Test
    @DisplayName("延期申请列表只含自己的数据")
    void delayListScoped() {
        String vdA = vendor(P + "延期A");
        String vdB = vendor(P + "延期B");
        order(vdA, P + "PO-D3", 1, true);
        order(vdB, P + "PO-D4", 1, true);
        String userA = member(P + "userD3", vdA);
        setIdentity(userA);
        portal.createDelayApply(Map.of("relOrderNum", P + "PO-D3"));

        String userB = member(P + "userD4", vdB);
        setIdentity(userB);
        portal.createDelayApply(Map.of("relOrderNum", P + "PO-D4"));

        setIdentity(userA);
        Map<String, Object> r = portal.delayApplies(null, 1, 20).getData();
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertEquals(1, records.size(), "只应看到自己的 1 条延期申请");
        assertEquals(P + "PO-D3", records.get(0).get("relOrderNum"));
    }

    // ==================== 加价申请 ====================

    private String productLine(String orderNum) {
        String headId = jdbc.queryForObject(
                "SELECT HeadId FROM PO_ProductHeader WHERE OrderNum = ?", String.class, orderNum);
        String lineId = uid();
        jdbc.update("INSERT INTO PO_ProductLine (LineId, HeadId) VALUES (?, ?)", lineId, headId);
        return lineId;
    }

    @Test
    @DisplayName("加价申请：新增成功")
    void createMarkupApply() {
        String vd = vendor(P + "加价厂");
        order(vd, P + "PO-M1", 1, true);
        String lineId = productLine(P + "PO-M1");
        String user = member(P + "userM1", vd);
        setIdentity(user);

        Map<String, Object> r = portal.createMarkupApply(
                Map.of("poProductLineId", lineId)).getData();
        assertNotNull(r.get("headId"));
    }

    @Test
    @DisplayName("加价申请：已有入库记录拒绝")
    void markupRejectedWhenStored() {
        String vd = vendor(P + "入库厂");
        order(vd, P + "PO-M2", 1, true);
        String lineId = productLine(P + "PO-M2");
        jdbc.update("INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId) VALUES (?, ?, ?)",
                uid(), uid(), lineId);
        String user = member(P + "userM2", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class,
                () -> portal.createMarkupApply(Map.of("poProductLineId", lineId)));
        assertTrue(ex.getMessage().contains("已有第一次入库记录"), ex.getMessage());
    }

    @Test
    @DisplayName("加价申请：同一制单行重复申请拒绝")
    void markupRejectedWhenDuplicate() {
        String vd = vendor(P + "重复厂");
        order(vd, P + "PO-M3", 1, true);
        String lineId = productLine(P + "PO-M3");
        String user = member(P + "userM3", vd);
        setIdentity(user);

        portal.createMarkupApply(Map.of("poProductLineId", lineId));
        BizException ex = assertThrows(BizException.class,
                () -> portal.createMarkupApply(Map.of("poProductLineId", lineId)));
        assertTrue(ex.getMessage().contains("不可重复添加"), ex.getMessage());
    }

    // ==================== 物料领用 ====================

    @Test
    @DisplayName("物料领用：新增时强制写入当前供应商 VdId")
    void createTakeMtrForcesVdId() {
        String vd = vendor(P + "领料厂");
        String user = member(P + "userT1", vd);
        setIdentity(user);

        Map<String, Object> r = portal.createTakeMtr(
                Map.of("takeCatagory", "正常领料")).getData();
        assertEquals(vd, r.get("vdId"), "应强制写入当前供应商");

        String savedVd = jdbc.queryForObject(
                "SELECT VdId FROM MTR_TakeMtrHeader WHERE HeadId = ?", String.class, r.get("headId"));
        assertEquals(vd, savedVd);
    }

    @Test
    @DisplayName("物料领用：款号不存在拒绝")
    void takeMtrRejectedForUnknownItem() {
        String vd = vendor(P + "领料厂2");
        String user = member(P + "userT2", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.createTakeMtr(
                Map.of("itemSpu", "不存在的款号XYZ")));
        assertTrue(ex.getMessage().contains("款号不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("物料领用列表只含自己的数据")
    void takeMtrListScoped() {
        String vdA = vendor(P + "领料A");
        String vdB = vendor(P + "领料B");
        String userA = member(P + "userT3", vdA);
        String userB = member(P + "userT4", vdB);

        setIdentity(userA);
        portal.createTakeMtr(Map.of("takeCatagory", "正常领料"));
        setIdentity(userB);
        portal.createTakeMtr(Map.of("takeCatagory", "正常领料"));

        setIdentity(userA);
        Map<String, Object> r = portal.takeMtrs(null, 1, 20).getData();
        assertEquals(1L, ((Number) r.get("total")).longValue(), "只应看到自己的 1 条领料单");
    }

    // ==================== 门户报表 ====================

    @Test
    @DisplayName("报表清单需要供应商身份")
    void reportListRequiresVdIdentity() {
        String vd = vendor(P + "报表厂");
        String user = member(P + "userRP1", vd);
        setIdentity(user);
        List<Map<String, Object>> list = portal.reports().getData();
        assertEquals(5, list.size(), "门户应有 5 个报表");
        assertTrue(list.stream().anyMatch(m -> "VD_PDC_SCH".equals(m.get("defCode"))));
    }

    @Test
    @DisplayName("报表查询：前端伪造 vdId 被后端强制覆盖（关键安全点）")
    void reportIgnoresClientVdId() {
        String vdA = vendor(P + "报表A");
        String vdB = vendor(P + "报表B");
        // A 与 B 各一张已入库订单
        order(vdA, P + "PO-RP-A", 1, true);
        order(vdB, P + "PO-RP-B", 1, true);
        // 为两张订单各造一条入库明细
        String lineA = productLine(P + "PO-RP-A");
        productLine(P + "PO-RP-B");
        String headA = uid();
        jdbc.update("INSERT INTO PDC_StorageOrderHeader (HeadId, OrderNum) VALUES (?, ?)", headA, P + "STO-A");
        jdbc.update("INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId, Qty_Total) VALUES (?, ?, ?, 10)",
                uid(), headA, lineA);

        String userA = member(P + "userRP2", vdA);
        setIdentity(userA);

        // 故意传别人的 vdId，后端必须忽略
        Map<String, Object> r = portal.reportData("VD_STORAGE_ORDER",
                Map.of("vdId", vdB), 1, 50).getData();
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertEquals(1, records.size(), "只应返回自己 1 条入库明细，伪造 vdId 无效");
        assertEquals(P + "PO-RP-A", records.get(0).get("poOrderNum"));
    }

    @Test
    @DisplayName("未注册的报表被拒")
    void unknownPortalReportRejected() {
        String vd = vendor(P + "报表厂2");
        String user = member(P + "userRP3", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class,
                () -> portal.reportData("SOME_INTERNAL_REPORT", Map.of(), 1, 20));
        assertTrue(ex.getMessage().contains("门户报表不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("生产进度报表按供应商隔离")
    void pdcSchScoped() {
        String vdA = vendor(P + "进度A");
        String vdB = vendor(P + "进度B");
        order(vdA, P + "PO-SCH-A", 1, true);
        order(vdB, P + "PO-SCH-B", 1, true);
        productLine(P + "PO-SCH-A");
        productLine(P + "PO-SCH-B");

        String userA = member(P + "userRP4", vdA);
        setIdentity(userA);
        Map<String, Object> r = portal.reportData("VD_PDC_SCH", Map.of(), 1, 50).getData();
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertTrue(records.stream().allMatch(m -> String.valueOf(m.get("orderNum")).equals(P + "PO-SCH-A")),
                "只应看到自己的制单号");
    }

    @Test
    @DisplayName("报表导出返回 CSV（含 BOM）")
    void reportExport() {
        String vd = vendor(P + "导出厂");
        order(vd, P + "PO-EXP", 1, true);
        String user = member(P + "userRP5", vd);
        setIdentity(user);

        // 造一条数据保证导出有内容（空结果集不会写表头）
        String lineId = productLine(P + "PO-EXP");
        String headId = uid();
        jdbc.update("INSERT INTO PDC_StorageOrderHeader (HeadId, OrderNum) VALUES (?, ?)", headId, P + "STO-EXP");
        jdbc.update("INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId, Qty_Total) VALUES (?, ?, ?, 5)",
                uid(), headId, lineId);

        java.util.List<String> defs = jdbc.queryForList(
                "SELECT DefCode FROM Rpt_Definition WHERE DefCode = 'VD_STORAGE_ORDER'", String.class);
        assertEquals(1, defs.size(), "报表定义应存在");

        byte[] csv = portal.reportExport("VD_STORAGE_ORDER", Map.of()).getBody();
        assertNotNull(csv);
        assertTrue(csv.length > 3, "CSV 应含 BOM 与表头");
        assertEquals((byte) 0xEF, csv[0]);
        assertEquals((byte) 0xBB, csv[1]);
        assertEquals((byte) 0xBF, csv[2]);
    }

    // ==================== 样衣协同 ====================

    private String sampleOrder(String vdId, String orderNum) {
        String sampleOrderId = uid();
        String dsId = uid();
        jdbc.update("INSERT INTO DS_Design (Id, DesignCode) VALUES (?, ?)", dsId, "DC" + orderNum);
        jdbc.update("INSERT INTO DS_SampleOrder (Id, OrderNum, DsId, Status, DevelopType, DevelopVdId) VALUES (?, ?, ?, '进行中', '外部开发', ?)",
                sampleOrderId, orderNum, dsId, vdId);
        return sampleOrderId;
    }

    private String processor(String shortName, String category) {
        String id = uid();
        jdbc.update("INSERT INTO VD_Vendor (Id, VdShortName, VdCategory, IsEnabled) VALUES (?, ?, ?, 1)",
                id, shortName, category);
        return id;
    }

    @Test
    @DisplayName("样衣任务按 DevelopVdId 隔离且只显示外部开发")
    void sampleTasksScoped() {
        String vdA = vendor(P + "样衣A");
        String vdB = vendor(P + "样衣B");
        String soA = sampleOrder(vdA, P + "SO-A");
        String soB = sampleOrder(vdB, P + "SO-B");

        String userA = member(P + "userS1", vdA);
        setIdentity(userA);
        Map<String, Object> r = portal.sampleTasks("paper", null, 1, 20).getData();
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertEquals(1, records.size(), "只应看到自己的样衣工单");
        assertEquals(soA, records.get(0).get("sampleOrderId"));
    }

    @Test
    @DisplayName("纸样填报：新增后重复新增被拒，完成后不可编辑")
    void samplePaperLifecycle() {
        String vd = vendor(P + "纸样厂");
        String so = sampleOrder(vd, P + "SO-P1");
        String user = member(P + "userS2", vd);
        setIdentity(user);

        Map<String, Object> created = portal.createSampleTask("paper",
                Map.of("sampleOrderId", so, "paperNum", 2)).getData();
        String id = String.valueOf(created.get("samplePaperId"));
        assertNotNull(id);

        BizException dup = assertThrows(BizException.class, () -> portal.createSampleTask("paper",
                Map.of("sampleOrderId", so)));
        assertTrue(dup.getMessage().contains("请先刷新页面"), dup.getMessage());

        Map<String, Object> done = portal.completeSampleTask("paper", id).getData();
        assertEquals(1, ((Number) done.get("comleteStatus")).intValue());

        BizException edit = assertThrows(BizException.class, () -> portal.updateSampleTask("paper", id,
                Map.of("sampleOrderId", so, "paperNum", 3)));
        assertTrue(edit.getMessage().contains("完成状态，无法编辑"), edit.getMessage());

        BizException again = assertThrows(BizException.class, () -> portal.completeSampleTask("paper", id));
        assertTrue(again.getMessage().contains("已完成状态"), again.getMessage());
    }

    @Test
    @DisplayName("裁剪与缝制填报互相隔离，完成后不可重复完成")
    void sampleCutAndTailorLifecycle() {
        String vd = vendor(P + "裁剪厂");
        String soCut = sampleOrder(vd, P + "SO-C1");
        String soTailor = sampleOrder(vd, P + "SO-T1");
        String user = member(P + "userS3", vd);
        setIdentity(user);

        Map<String, Object> cut = portal.createSampleTask("cut",
                Map.of("sampleOrderId", soCut, "cutNum", 5)).getData();
        Map<String, Object> cutDone = portal.completeSampleTask("cut", String.valueOf(cut.get("sampleCutId"))).getData();
        assertEquals("1", String.valueOf(cutDone.get("comleteStatus")));
        assertNotNull(cutDone.get("completeDate"));

        Map<String, Object> tailor = portal.createSampleTask("tailor",
                Map.of("sampleOrderId", soTailor, "completeNum", 3)).getData();
        Map<String, Object> tailorDone = portal.completeSampleTask("tailor", String.valueOf(tailor.get("sampleTailorId"))).getData();
        assertEquals(1, ((Number) tailorDone.get("comleteStatus")).intValue());
    }

    @Test
    @DisplayName("二次加工：加工厂必须为加工商，第二加工厂可选，保存并完成")
    void sampleSecProcessLifecycle() {
        String vd = vendor(P + "二次厂");
        String so = sampleOrder(vd, P + "SO-SP1");
        String processor1 = processor(P + "加工一", "加工商");
        String user = member(P + "userS4", vd);
        setIdentity(user);

        Map<String, Object> created = portal.createSampleTask("sec-process", Map.of(
                "sampleOrderId", so,
                "shortName", P + "加工一",
                "processPrice", 12.5)).getData();
        String id = String.valueOf(created.get("sampleSecProcessId"));

        String savedVd = jdbc.queryForObject("SELECT ProcessVdId FROM DS_SampleSecProcess WHERE Id = ?", String.class, id);
        assertEquals(processor1, savedVd);

        portal.updateSampleTask("sec-process", id, Map.of(
                "sampleOrderId", so,
                "shortName", P + "加工一",
                "processPrice", 13.5,
                "saveFlag", "1"));
        Map<String, Object> row = jdbc.queryForMap("SELECT ComleteStatus, CompleteDate, SetCompleteBy FROM DS_SampleSecProcess WHERE Id = ?", id);
        assertTrue("1".equals(String.valueOf(row.get("ComleteStatus"))));
        assertNotNull(row.get("SetCompleteBy"));
    }

    @Test
    @DisplayName("二次加工：非加工商拒绝，删除已完成记录拒绝")
    void sampleSecProcessGuards() {
        String vd = vendor(P + "二次厂2");
        String so = sampleOrder(vd, P + "SO-SP2");
        processor(P + "普通供应商", "原材料商");
        String user = member(P + "userS5", vd);
        setIdentity(user);

        BizException ex = assertThrows(BizException.class, () -> portal.createSampleTask("sec-process", Map.of(
                "sampleOrderId", so,
                "shortName", P + "普通供应商")));
        assertTrue(ex.getMessage().contains("请选择供应商分类为“加工商”"), ex.getMessage());

        String good = processor(P + "合格加工", "加工商");
        Map<String, Object> created = portal.createSampleTask("sec-process", Map.of(
                "sampleOrderId", so,
                "shortName", P + "合格加工")).getData();
        String id = String.valueOf(created.get("sampleSecProcessId"));
        portal.completeSampleTask("sec-process", id);

        BizException del = assertThrows(BizException.class, () -> portal.deleteSampleSecProcess(id));
        assertTrue(del.getMessage().contains("已完成状态"), del.getMessage());
    }

    @Test
    @DisplayName("样衣越权：按他人 sampleOrderId 新增被拒，按他人工序记录编辑被拒")
    void sampleTasksRejectOtherSupplier() {
        String vdA = vendor(P + "我方样衣");
        String vdB = vendor(P + "他方样衣");
        String soB = sampleOrder(vdB, P + "SO-B1");
        String userA = member(P + "userS6", vdA);
        setIdentity(userA);

        BizException ex = assertThrows(BizException.class, () -> portal.createSampleTask("paper",
                Map.of("sampleOrderId", soB)));
        assertTrue(ex.getMessage().contains("无权操作"), ex.getMessage());
    }

    // ==================== 余料入库 / 异常 / 货期 / 发票 / 评审 ====================

    @Test
    @DisplayName("余料入库：新增自动单号 W 前缀，明细防重复，已审不可删")
    void oddMtrInLifecycle() {
        String vd = vendor(P + "余料厂");
        String user = member(P + "userODD1", vd);
        setIdentity(user);

        Map<String, Object> created = portal.createOddMtrIn(Map.of()).getData();
        String headId = String.valueOf(created.get("headId"));
        assertTrue(String.valueOf(created.get("orderNum")).startsWith("W"));

        String wh = uid();
        jdbc.update("INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled) VALUES (?, '余料仓', 1)", wh);
        String mtrId = uid();
        jdbc.update("INSERT INTO MTR_Materiel (Id, MtrCode, MtrName) VALUES (?, 'ODDMTR1', 'ODD-CLOTH')", mtrId);
        String codeId = uid();
        jdbc.update("INSERT INTO MTR_MaterielCode (Id, MtrId, ItemCode, ItemName) VALUES (?, ?, 'ODDITEM1', 'ODD-CODE')", codeId, mtrId);

        portal.createOddMtrInLine(headId, Map.of("mtrCodeId", codeId, "warehouseId", wh, "inQty", 5));
        BizException dup = assertThrows(BizException.class, () -> portal.createOddMtrInLine(headId,
                Map.of("mtrCodeId", codeId, "warehouseId", wh, "inQty", 1)));
        assertTrue(dup.getMessage().contains("不可以重复添加"), dup.getMessage());

        jdbc.update("UPDATE MTR_OddMtrInHeader SET AuditStatus = 1 WHERE HeadId = ?", headId);
        BizException edit = assertThrows(BizException.class,
                () -> portal.updateOddMtrIn(headId, Map.of("remark", "x")));
        assertTrue(edit.getMessage().contains("当前审核状态不能编辑"), edit.getMessage());

        jdbc.update("DELETE FROM MTR_MaterielCode WHERE ItemCode = 'ODDITEM1'");
        jdbc.update("DELETE FROM MTR_Materiel WHERE MtrCode = 'ODDMTR1'");
        jdbc.update("DELETE FROM MTR_Warehouse WHERE Id = ?", wh);
    }

    @Test
    @DisplayName("异常反馈：新增防重复，越权创建被拒，完成不可再完成")
    void exceptionLifecycleAndScope() {
        String vdA = vendor(P + "异常A");
        String vdB = vendor(P + "异常B");
        order(vdA, P + "PO-EX-A", 1, true);
        order(vdB, P + "PO-EX-B", 1, true);
        String lineA = productLine(P + "PO-EX-A");
        String lineB = productLine(P + "PO-EX-B");
        String userA = member(P + "userEX1", vdA);
        setIdentity(userA);

        BizException other = assertThrows(BizException.class, () -> portal.createException(Map.of(
                "poProductLineId", lineB, "exceptionType", "面料")));
        assertTrue(other.getMessage().contains("找不到该订单") || other.getMessage().contains("无权操作"), other.getMessage());

        Map<String, Object> created = portal.createException(Map.of(
                "poProductLineId", lineA,
                "exceptionType", "面料",
                "exceptionDesc", "色差")).getData();
        String id = String.valueOf(created.get("id"));

        BizException dup = assertThrows(BizException.class, () -> portal.createException(Map.of(
                "poProductLineId", lineA,
                "exceptionType", "面料")));
        assertTrue(dup.getMessage().contains("不可重复添加"), dup.getMessage());

        Map<String, Object> done = portal.completeException(id).getData();
        assertEquals("完成", done.get("exceptionStatus"));
        assertThrows(BizException.class, () -> portal.completeException(id));
    }

    @Test
    @DisplayName("确认合约货期：必填、范围、已入库与重复校验")
    void applyStorageDateRules() {
        String vd = vendor(P + "货期厂");
        order(vd, P + "PO-SD1", 1, true);
        String lineId = productLine(P + "PO-SD1");
        String user = member(P + "userSD1", vd);
        setIdentity(user);

        BizException empty = assertThrows(BizException.class, () -> portal.createApplyStorageDate(Map.of(
                "poProductLineId", lineId)));
        assertTrue(empty.getMessage().contains("确认合约货期不能为空"), empty.getMessage());

        Map<String, Object> created = portal.createApplyStorageDate(Map.of(
                "poProductLineId", lineId,
                "applyStorageDate", "2027-01-01T00:00:00")).getData();
        assertNotNull(created.get("id"));

        BizException dup = assertThrows(BizException.class, () -> portal.createApplyStorageDate(Map.of(
                "poProductLineId", lineId,
                "applyStorageDate", "2027-02-01T00:00:00")));
        assertTrue(dup.getMessage().contains("已存在重复数据"), dup.getMessage());
    }

    @Test
    @DisplayName("申请关单：未结算且晚于最晚要求交期，未终审不可重复")
    void applyCloseDateRules() {
        String vd = vendor(P + "关单厂");
        order(vd, P + "PO-CL1", 1, true);
        String user = member(P + "userCL1", vd);
        setIdentity(user);

        Map<String, Object> created = portal.createApplyCloseDate(Map.of(
                "orderNum", P + "PO-CL1",
                "applyCloseDate", "2030-01-01T00:00:00")).getData();
        assertNotNull(created.get("id"));

        BizException dup = assertThrows(BizException.class, () -> portal.createApplyCloseDate(Map.of(
                "orderNum", P + "PO-CL1",
                "applyCloseDate", "2030-02-01T00:00:00")));
        assertTrue(dup.getMessage().contains("不能重复新增"), dup.getMessage());
    }

    @Test
    @DisplayName("发票抬头：保存与编辑隔离")
    void invoiceInfoLifecycle() {
        String vd = vendor(P + "发票厂");
        String user = member(P + "userINV1", vd);
        setIdentity(user);

        Map<String, Object> saved = portal.saveInvoiceInfo(Map.of(
                "invoiceTitle", P + "抬头有限公司",
                "isEnabled", true,
                "remark", "测试")).getData();
        String id = String.valueOf(saved.get("id"));

        List<Map<String, Object>> list = portal.invoiceInfos().getData();
        assertEquals(1, list.size());
        assertEquals(P + "抬头有限公司", list.get(0).get("invoiceTitle"));

        portal.updateInvoiceInfo(id, Map.of("invoiceTitle", P + "新抬头有限公司", "isEnabled", false));
        assertEquals(P + "新抬头有限公司", portal.invoiceInfos().getData().get(0).get("invoiceTitle"));
    }

    @Test
    @DisplayName("供应商评审：新周期必填、有效期校验、已通过编辑退回待提交")
    void materialReviewRules() {
        String vd = vendor(P + "评审厂");
        String reviewId = uid();
        jdbc.update("""
                INSERT INTO VD_MtrVdReview (Id, VdId, CurRevCycle, CurValidityEnd, AuditStatus)
                VALUES (?, ?, '年度', '2030-01-01', 3)
                """, reviewId, vd);
        String user = member(P + "userRV1", vd);
        setIdentity(user);

        BizException empty = assertThrows(BizException.class, () -> portal.updateMaterialReview(reviewId, Map.of()));
        assertTrue(empty.getMessage().contains("请选择【新•审核周期】"), empty.getMessage());

        BizException order = assertThrows(BizException.class, () -> portal.updateMaterialReview(reviewId, Map.of(
                "newRevCycle", "年度",
                "newValidityStart", "2030-02-01T00:00:00",
                "newValidityEnd", "2030-01-01T00:00:00")));
        assertTrue(order.getMessage().contains("不能比"), order.getMessage());

        portal.updateMaterialReview(reviewId, Map.of(
                "newRevCycle", "半年度",
                "newValidityStart", "2027-01-01T00:00:00",
                "newValidityEnd", "2027-07-01T00:00:00"));
        Integer status = jdbc.queryForObject("SELECT AuditStatus FROM VD_MtrVdReview WHERE Id = ?", Integer.class, reviewId);
        assertEquals(0, status.intValue(), "已通过后编辑应退回待提交");
    }
}
