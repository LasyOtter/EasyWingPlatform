package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.service.OrderNumGenerator;
import com.easywing.platform.scm.design.service.SampleOrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 样衣工单 业务规则 端到端测试（移植自原 `DS/SampleOrder` / `DS/SamplePutOut`）
 * <p>
 * 覆盖原系统 4 条规则：
 * <ol>
 *   <li>同一「设计 + 颜色 + 样板类别」唯一</li>
 *   <li>单号自动生成（格式：S + 年份后两位 + 5 位序号）</li>
 *   <li>样衣时间自动递增（同款第 N 次打样）</li>
 *   <li>状态为「完成」时自动写完成日期</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class SampleOrderRuleE2ETest {

    private static final String P = "so-";

    @Autowired
    private SampleOrderService service;
    @Autowired
    private OrderNumGenerator orderNumGenerator;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_SampleOrder WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
    }

    private String design() {
        String id = uid();
        jdbc.update("INSERT INTO DS_Design (Id, DesignCode) VALUES (?, ?)",
                id, "DC" + id.substring(3, 11));
        return id;
    }

    private String color() {
        String id = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (?, ?, ?, 1)",
                id, "色" + id.substring(3, 7), "C" + id.substring(3, 7));
        return id;
    }

    private SampleOrder order(String dsId, String colorId, String category) {
        SampleOrder e = new SampleOrder();
        e.setDsId(dsId);
        e.setColorId(colorId);
        e.setCategory(category);
        e.setSampleNum(1);
        return e;
    }

    @Test
    @DisplayName("新增自动生成单号，格式为 S + 年 + 5 位序号")
    void autoGenerateOrderNum() {
        SampleOrder e = order(design(), color(), "头样");
        service.save(e);

        SampleOrder saved = service.getById(e.getId());
        assertNotNull(saved.getOrderNum(), "应自动生成单号");
        assertTrue(saved.getOrderNum().matches("^S\\d{7}$"),
                "单号应为 S + 7 位数字，实际: " + saved.getOrderNum());
    }

    @Test
    @DisplayName("连续取号递增且不重复")
    void orderNumIncrements() {
        String dsId = design();
        SampleOrder a = order(dsId, color(), "头样");
        service.save(a);
        SampleOrder b = order(dsId, color(), "二样");
        service.save(b);

        assertNotNull(a.getOrderNum());
        assertNotNull(b.getOrderNum());
        assertTrue(!a.getOrderNum().equals(b.getOrderNum()), "两次取号不应重复");
    }

    @Test
    @DisplayName("单号生成器直接调用：格式正确且每次递增")
    void generatorDirect() {
        String n1 = orderNumGenerator.next(OrderNumGenerator.CAT_SAMPLE_ORDER);
        String n2 = orderNumGenerator.next(OrderNumGenerator.CAT_SAMPLE_ORDER);
        assertTrue(n1.matches("^S\\d{7}$"), "格式应为 S+7位数字: " + n1);
        long i1 = Long.parseLong(n1.substring(1));
        long i2 = Long.parseLong(n2.substring(1));
        assertEquals(i1 + 1, i2, "序号应连续递增");
    }

    @Test
    @DisplayName("样衣时间自动递增：同款第二次为 2")
    void sampleTimeIncrements() {
        String dsId = design();
        SampleOrder a = order(dsId, color(), "头样");
        service.save(a);
        assertEquals(1, a.getSampleTime(), "首次样衣时间为 1");

        SampleOrder b = order(dsId, color(), "二样");
        service.save(b);
        assertEquals(2, b.getSampleTime(), "第二次应为 2");
    }

    @Test
    @DisplayName("同设计+颜色+样板类别 重复 → 拒绝")
    void rejectDuplicateTriple() {
        String dsId = design();
        String colorId = color();
        service.save(order(dsId, colorId, "头样"));

        BizException ex = assertThrows(BizException.class,
                () -> service.save(order(dsId, colorId, "头样")));
        assertTrue(ex.getMessage().contains("不可重复添加"), ex.getMessage());
    }

    @Test
    @DisplayName("样板类别不同 → 允许")
    void allowDifferentCategory() {
        String dsId = design();
        String colorId = color();
        service.save(order(dsId, colorId, "头样"));
        SampleOrder second = order(dsId, colorId, "二样");
        service.save(second);
        assertNotNull(second.getId());
    }

    @Test
    @DisplayName("状态为「完成」时自动写完成日期")
    void autoCompleteDate() {
        SampleOrder e = order(design(), color(), "头样");
        e.setStatus("完成");
        service.save(e);

        SampleOrder saved = service.getById(e.getId());
        assertNotNull(saved.getCompleteDate(), "完成状态应自动写完成日期");
    }

    @Test
    @DisplayName("显式传入单号且重复 → 拒绝")
    void rejectExplicitDuplicateOrderNum() {
        String dsId = design();
        SampleOrder a = order(dsId, color(), "头样");
        a.setOrderNum("S99999999");
        service.save(a);

        SampleOrder b = order(dsId, color(), "二样");
        b.setOrderNum("S99999999");
        BizException ex = assertThrows(BizException.class, () -> service.save(b));
        assertTrue(ex.getMessage().contains("已存在"), ex.getMessage());
    }
}
