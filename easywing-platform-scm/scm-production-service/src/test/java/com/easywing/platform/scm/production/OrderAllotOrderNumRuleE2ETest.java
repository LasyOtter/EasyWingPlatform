package com.easywing.platform.scm.production;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.production.entity.OrderAllot;
import com.easywing.platform.scm.production.service.OrderAllotService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 生产订单分配 · 制单号校验 端到端测试（移植原 {@code PDC/OrderAllot/_Add}）。
 * <p>原系统两条规则：制单号必须存在；已完成（OrderStatus≠1）不可再分配。
 */
@SpringBootTest
class OrderAllotOrderNumRuleE2ETest {

    private static final String P = "oa-";

    @Autowired private OrderAllotService service;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductHeader WHERE OrderNum LIKE ?", P + "%");
    }

    private String header(String orderNum, int orderStatus) {
        String headId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, CreateDate)
                VALUES (?, ?, ?, NOW())
                """, headId, orderNum, orderStatus);
        return headId;
    }

    private OrderAllot allot(String orderNum) {
        OrderAllot a = new OrderAllot();
        a.setOrderNum(orderNum);
        a.setVdId(uid());
        return a;
    }

    @Test
    @DisplayName("制单号不存在时报「找不到制单号」")
    void missingOrderNumRejected() {
        BizException e = assertThrows(BizException.class,
                () -> service.save(allot(P + "NOT-EXIST")));
        assertTrue(e.getMessage().contains("找不到制单号"), e.getMessage());
    }

    @Test
    @DisplayName("制单号已完成时报「已完成，无法操作」")
    void finishedOrderNumRejected() {
        String orderNum = P + "DONE";
        header(orderNum, 2);
        BizException e = assertThrows(BizException.class, () -> service.save(allot(orderNum)));
        assertTrue(e.getMessage().contains("已完成"), e.getMessage());
    }

    @Test
    @DisplayName("生产中制单号可正常分配")
    void producingOrderNumAllowed() {
        String orderNum = P + "OK";
        header(orderNum, 1);
        service.save(allot(orderNum));
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM PDC_OrderAllot WHERE OrderNum = ?", Integer.class, orderNum);
        assertTrue(n != null && n == 1);
    }
}
