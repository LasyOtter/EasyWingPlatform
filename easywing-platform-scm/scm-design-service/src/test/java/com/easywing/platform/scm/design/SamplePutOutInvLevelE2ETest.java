package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.design.controller.SampleController;
import com.easywing.platform.scm.design.controller.SampleOrderController;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.Sample;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.service.DesignService;
import com.easywing.platform.scm.design.service.SampleOrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 设计剩余功能 端到端测试：样衣外发列表、样衣入库/库存、修改级别、样衣指令删除保护。
 * <p>夹具 {@code dsp-} 前缀（GUID 列 ≤36 位）。
 */
@SpringBootTest
class SamplePutOutInvLevelE2ETest {

    private static final String P = "dsp-";

    @Autowired private SampleOrderController orderController;
    @Autowired private SampleController sampleController;
    @Autowired private SampleOrderService orderService;
    @Autowired private DesignService designService;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_SamplePaper WHERE SampleOrderId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_SampleOrder WHERE DsId LIKE ? OR Id LIKE ?", P + "%", P + "%");
        jdbc.update("DELETE FROM DS_Sample WHERE SampleNo LIKE ? OR DesignCode LIKE ?", P + "%", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE DesignCode LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_Warehouse WHERE Id LIKE ?", P + "%");
    }

    private PageQuery page() {
        PageQuery q = new PageQuery();
        q.setPage(1);
        q.setSize(20);
        return q;
    }

    private Object v(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private Design design(String code) {
        Design d = new Design();
        d.setDesignCode(code);
        d.setDesigner(P + "设计师");
        d.setStyleType1(P + "st1");
        designService.save(d);
        return d;
    }

    private SampleOrder order(String dsId, String colorId, String category) {
        SampleOrder o = new SampleOrder();
        o.setDsId(dsId);
        o.setColorId(colorId);
        o.setCategory(category);
        orderService.save(o);
        return o;
    }

    @Test
    @DisplayName("样衣外发列表：设计/颜色/开发工厂回填，并按款号过滤；指令删除在已有工序时被拒绝")
    void putOutListAndDeleteGuard() {
        String code = P + "款A";
        Design d = design(code);
        String colorId = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (?, ?, ?, 1)",
                colorId, P + "红", P + "R01");
        SampleOrder o = order(d.getId(), colorId, P + "头样");

        var pageData = orderController.putOut(page(), code).getData();
        assertEquals(1, pageData.getTotal());
        Map<String, Object> row = pageData.getRecords().get(0);
        assertEquals(code, v(row, "designCode"));
        assertEquals(P + "红", v(row, "colorName"));
        assertNotNull(v(row, "orderNum"), "单号应由后端自动生成");
        assertEquals(P + "头样", v(row, "category"));

        jdbc.update("""
                INSERT INTO DS_SamplePaper (Id, SampleOrderId, PaperUser, CreateDate)
                VALUES (?, ?, ?, NOW())
                """, uid(), o.getId(), P + "纸样师");
        BizException ex = assertThrows(BizException.class, () -> orderService.removeById(o.getId()));
        assertTrue(ex.getMessage().contains("纸样"), "错误信息应说明已有纸样: " + ex.getMessage());

        jdbc.update("DELETE FROM DS_SamplePaper WHERE SampleOrderId = ?", o.getId());
        assertTrue(orderService.removeById(o.getId()), "无工序记录时应可删除");
    }

    @Test
    @DisplayName("样衣入库：编号唯一、列表回填仓库名；重复编号拒绝")
    void sampleInvRules() {
        String code = P + "款B";
        design(code);
        String whId = uid();
        jdbc.update("INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled, CreateDate) VALUES (?, ?, 1, NOW())",
                whId, P + "样衣仓");

        Sample s = new Sample();
        s.setSampleNo(P + "SY001");
        s.setDesignCode(code);
        s.setWarehouseId(whId);
        Sample saved = sampleController.invIn(s).getData();
        assertNotNull(saved.getId());
        assertEquals(0, saved.getSampleStatus(), "原系统新入库状态为 0");

        var pageData = sampleController.withDetail(page(), code, null).getData();
        assertEquals(1, pageData.getTotal());
        assertEquals(P + "样衣仓", v(pageData.getRecords().get(0), "warehouseName"));

        Sample dup = new Sample();
        dup.setSampleNo(P + "SY001");
        dup.setDesignCode(code);
        BizException ex = assertThrows(BizException.class, () -> sampleController.invIn(dup));
        assertTrue(ex.getMessage().contains("已存在"));
    }

    @Test
    @DisplayName("修改级别：只改二级/三级分类、SE级别、波段；归档后拒绝")
    void editLevelRules() {
        String code = P + "款C";
        Design d = design(code);
        d.setStyleDesc(P + "描述");
        designService.updateById(d);

        designService.editLevel(d.getId(), P + "st2", P + "st3", "A", P + "band");
        Design after = designService.getById(d.getId());
        assertEquals(P + "st2", after.getStyleType2());
        assertEquals(P + "st3", after.getStyleType3());
        assertEquals("A", after.getSELevel());
        assertEquals(P + "band", after.getBandId());
        assertEquals(P + "描述", after.getStyleDesc(), "级别修改不应影响其它字段");

        designService.archive(d.getId(), P + "归档");
        assertThrows(BizException.class,
                () -> designService.editLevel(d.getId(), null, null, "B", null));
    }
}
