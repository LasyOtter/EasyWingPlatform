package com.easywing.platform.scm.production;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;
import com.easywing.platform.scm.production.entity.MerchandiserInfo;
import com.easywing.platform.scm.production.service.DelayApplyHeaderService;
import com.easywing.platform.scm.production.service.MerchandiserInfoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 生产跟单 + 延期/提前申请 业务规则 端到端测试
 * <p>
 * 移植自原 {@code PDC/MerchandiserController} 与
 * {@code PDC/DelayApplyController} / {@code PDC/EarlyDeliveryController}：
 * <ul>
 *   <li>跟单：面料实际到厂日期不得早于下单日期；每行唯一；跟单员按制单号下发</li>
 *   <li>延期/提前：单号自动生成；制单须存在且未完成；提前需先有延期</li>
 * </ul>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class MerchandiserAndDelayRuleE2ETest {

    private static final String P = "mr-";

    @Autowired
    private MerchandiserInfoService merchandiserService;
    @Autowired
    private DelayApplyHeaderService delayService;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM PDC_MerchandiserInfo WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_DelayApplyLine WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_DelayApplyHeader WHERE OrderNum LIKE ? OR RelOrderNum LIKE ?",
                P + "%", P + "%");
        jdbc.update("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductLine WHERE LineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductHeader WHERE HeadId LIKE ?", P + "%");
    }

    /** 造采购单头 + 行，返回行ID */
    private String productLine(String orderNum, LocalDateTime orderDate, int orderStatus) {
        String headId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, CreateDate)
                VALUES (?, ?, ?, ?)
                """, headId, orderNum, orderStatus, orderDate);
        String lineId = uid();
        jdbc.update("INSERT INTO PO_ProductLine (LineId, HeadId) VALUES (?, ?)", lineId, headId);
        return lineId;
    }

    private void orderAllot(String orderNum) {
        jdbc.update("INSERT INTO PDC_OrderAllot (Id, OrderNum) VALUES (?, ?)", uid(), orderNum);
    }

    private MerchandiserInfo info(String lineId) {
        MerchandiserInfo e = new MerchandiserInfo();
        e.setPoProductLineId(lineId);
        e.setPoItemSkcId(uid());
        return e;
    }

    private DelayApplyHeader delay(String relOrderNum, String category) {
        DelayApplyHeader e = new DelayApplyHeader();
        e.setRelOrderNum(relOrderNum);
        e.setCategory(category);
        e.setDutyUser("张三");
        return e;
    }

    // ==================== 生产跟单 ====================

    @Test
    @DisplayName("跟单正常新增")
    void merchandiserSave() {
        String line = productLine(P + "PO1", LocalDateTime.now().minusDays(10), 1);
        MerchandiserInfo e = info(line);
        merchandiserService.save(e);
        assertNotNull(merchandiserService.getById(e.getId()));
    }

    @Test
    @DisplayName("面料实际到厂日期早于下单日期 → 拒绝")
    void rejectReadyDateBeforeOrder() {
        LocalDateTime orderDate = LocalDateTime.now().minusDays(5);
        String line = productLine(P + "PO2", orderDate, 1);

        MerchandiserInfo e = info(line);
        e.setMtrActualReadyDate(orderDate.minusDays(3)); // 比下单早
        BizException ex = assertThrows(BizException.class, () -> merchandiserService.save(e));
        assertTrue(ex.getMessage().contains("不能小于大货下单日期"), ex.getMessage());
    }

    @Test
    @DisplayName("面料实际到厂日期晚于下单日期 → 允许")
    void allowReadyDateAfterOrder() {
        LocalDateTime orderDate = LocalDateTime.now().minusDays(5);
        String line = productLine(P + "PO3", orderDate, 1);

        MerchandiserInfo e = info(line);
        e.setMtrActualReadyDate(orderDate.plusDays(2));
        merchandiserService.save(e);
        assertNotNull(e.getId());
    }

    @Test
    @DisplayName("同一采购行重复建跟单 → 拒绝")
    void rejectDuplicateLine() {
        String line = productLine(P + "PO4", LocalDateTime.now().minusDays(1), 1);
        merchandiserService.save(info(line));

        BizException ex = assertThrows(BizException.class, () -> merchandiserService.save(info(line)));
        assertTrue(ex.getMessage().contains("数据已更新"), ex.getMessage());
    }

    @Test
    @DisplayName("设置跟单员：按制单号写入生产订单分配")
    void setMerchandiser() {
        String orderNum = P + "PO5";
        String line = productLine(orderNum, LocalDateTime.now().minusDays(1), 1);
        orderAllot(orderNum);

        String m = merchandiserService.setMerchandiser(line, "李四");
        assertEquals("李四", m);

        String saved = jdbc.queryForObject(
                "SELECT Merchandiser FROM PDC_OrderAllot WHERE OrderNum = ?", String.class, orderNum);
        assertEquals("李四", saved, "生产订单分配的跟单员应被更新");
    }

    @Test
    @DisplayName("设置跟单员：无生产订单分配 → 明确报错")
    void setMerchandiserNoAllot() {
        String line = productLine(P + "PO6", LocalDateTime.now().minusDays(1), 1);
        BizException ex = assertThrows(BizException.class,
                () -> merchandiserService.setMerchandiser(line, "王五"));
        assertTrue(ex.getMessage().contains("找不到生产订单分配"), ex.getMessage());
    }

    @Test
    @DisplayName("设置跟单员：采购行不存在 → 未新增数据")
    void setMerchandiserNoLine() {
        BizException ex = assertThrows(BizException.class,
                () -> merchandiserService.setMerchandiser(uid(), "王五"));
        assertTrue(ex.getMessage().contains("未新增数据"), ex.getMessage());
    }

    // ==================== 延期 / 提前申请 ====================

    @Test
    @DisplayName("延期申请：单号自动生成，格式 Y+7位数字")
    void delayAutoOrderNum() {
        String orderNum = P + "PO7";
        productLine(orderNum, LocalDateTime.now().minusDays(1), 1);
        orderAllot(orderNum);

        DelayApplyHeader e = delay(orderNum, DelayApplyHeaderServiceImplConst.CAT_DELAY);
        delayService.save(e);

        assertNotNull(e.getOrderNum(), "应自动生成单号");
        assertTrue(e.getOrderNum().matches("^Y\\d{7}$"), "单号格式应为 Y+7位: " + e.getOrderNum());
        assertEquals(0, e.getAuditStatus() == null ? 0 : e.getAuditStatus());
    }

    @Test
    @DisplayName("关联制单号不存在 → 拒绝")
    void rejectUnknownRelatedOrder() {
        BizException ex = assertThrows(BizException.class,
                () -> delayService.save(delay(P + "NOTEXIST", "延期申请")));
        assertTrue(ex.getMessage().contains("当前制单号不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("制单已完成 → 拒绝延期申请")
    void rejectWhenOrderDone() {
        String orderNum = P + "PO8";
        productLine(orderNum, LocalDateTime.now().minusDays(1), 2); // 2=完成
        orderAllot(orderNum);

        BizException ex = assertThrows(BizException.class,
                () -> delayService.save(delay(orderNum, "延期申请")));
        assertTrue(ex.getMessage().contains("已是完成状态"), ex.getMessage());
    }

    @Test
    @DisplayName("提前申请可复用同一表且类别不同")
    void earlyApplyUsesSameTable() {
        String orderNum = P + "PO9";
        productLine(orderNum, LocalDateTime.now().minusDays(1), 1);
        orderAllot(orderNum);

        DelayApplyHeader e = delay(orderNum, "提前申请");
        delayService.save(e);
        assertEquals("提前申请", delayService.getById(e.getHeadId()).getCategory());
    }

    @Test
    @DisplayName("提前申请前置校验：无延期申请时不可申请")
    void cannotApplyEarlyWithoutDelay() {
        String line = productLine(P + "PO10", LocalDateTime.now().minusDays(1), 1);
        assertFalse(delayService.canApplyEarly(line), "无延期申请时不应允许提前");
    }

    @Test
    @DisplayName("提前申请前置校验：已有延期申请后可申请")
    void canApplyEarlyWithDelay() {
        String line = productLine(P + "PO11", LocalDateTime.now().minusDays(1), 1);
        jdbc.update("INSERT INTO PDC_DelayApplyLine (LineId, HeadId, PoProductLineId) VALUES (?, ?, ?)",
                uid(), uid(), line);

        assertTrue(delayService.canApplyEarly(line), "有延期申请后应允许提前");
    }

    @Test
    @DisplayName("未填责任人 → 拒绝")
    void rejectMissingDutyUser() {
        DelayApplyHeader e = delay(null, "延期申请");
        e.setDutyUser(null);
        BizException ex = assertThrows(BizException.class, () -> delayService.save(e));
        assertTrue(ex.getMessage().contains("责任人"), ex.getMessage());
    }

    /** 引用实现类中的类别常量，避免测试里硬编码字符串 */
    private static final class DelayApplyHeaderServiceImplConst {
        static final String CAT_DELAY = "延期申请";
    }
}
