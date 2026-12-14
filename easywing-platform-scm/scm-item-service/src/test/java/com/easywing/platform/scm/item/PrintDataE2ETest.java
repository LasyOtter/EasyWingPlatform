package com.easywing.platform.scm.item;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.item.controller.ItemBarCodeController;
import com.easywing.platform.scm.item.controller.ItemBomHeaderController;
import com.easywing.platform.scm.item.controller.ItemImportController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 打印数据与导入模板 端到端测试
 * <p>
 * 打印能力（原 {@code Print_MtrReport}、{@code Print_Certificate}、{@code Print_WaterMark}）
 * 后端只提供「打印数据」接口，本测试真实造数并调用 Controller，确保
 * 关联 JOIN 的列名在 MySQL 上真实存在（列名写错编译期无法发现）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class PrintDataE2ETest {

    private static final String P = "prt-";

    @Autowired
    private ItemBarCodeController barCodeController;
    @Autowired
    private ItemBomHeaderController itemBomController;
    @Autowired
    private ItemImportController importController;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_ItemBarCode WHERE ItemSkc LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemCertificate WHERE ItemSkc LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemBomLine WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemBomHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemSkc WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
    }

    /** 造商品 SKC（颜色经 ColorId 关联 BASE_Color，表本身无颜色名冗余列） */
    private String skc(String itemSkc) {
        String id = uid();
        String colorId = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (?, '黑色', 'BLK', 1)", colorId);
        jdbc.update("""
                INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemName, ItemSpu, ColorId, SizeGroup,
                                        TagPrice, StandardPrice, OnePrice, IsEnabled)
                VALUES (?, ?, '测试连衣裙', 'SPU-TEST', ?, 'A', 399.00, 199.00, 159.00, 1)
                """, id, itemSkc, colorId);
        return id;
    }

    @Test
    @DisplayName("条码标签打印：款号+尺码+条码 合并输出")
    void barCodePrintData() {
        String itemSkc = P + "SKC001";
        String skcId = skc(itemSkc);
        jdbc.update("INSERT INTO DS_ItemCertificate (Id, ItemSkc, ItemSku, SizeCode, SizeName) VALUES (?, ?, ?, 'M', '中')",
                uid(), itemSkc, itemSkc);
        jdbc.update("INSERT INTO DS_ItemBarCode (Id, ItemSkc, ItemSku, ItemBarCode, GuiGe) VALUES (?, ?, ?, '6901234567890', '常规')",
                uid(), itemSkc, itemSkc);

        Map<String, Object> data = barCodeController.printData(itemSkc, null).getData();
        assertNotNull(data);
        List<?> rows = (List<?>) data.get("rows");
        assertFalse(rows.isEmpty(), "应返回标签行");
        Map<?, ?> first = (Map<?, ?>) rows.get(0);
        assertEquals(itemSkc, first.get("itemSkc"));
        assertEquals("中", first.get("sizeName"));
        assertEquals("6901234567890", first.get("barCode"));
        assertEquals(399.00, ((Number) first.get("tagPrice")).doubleValue(), 0.001);
        assertNotNull(skcId);
    }

    @Test
    @DisplayName("条码标签打印：款号与 SKU 都不传 → 拒绝")
    void barCodePrintRequiresParam() {
        BizException ex = assertThrows(BizException.class, () -> barCodeController.printData(null, null));
        assertTrue(ex.getMessage().contains("至少填一个"), ex.getMessage());
    }

    @Test
    @DisplayName("大货BOM打印：抬头 SKC + 明细行")
    void itemBomPrintData() {
        String itemSkc = P + "SKC002";
        String skcId = skc(itemSkc);
        String headId = uid();
        jdbc.update("INSERT INTO DS_ItemBomHeader (HeadId, ItemSkcId) VALUES (?, ?)", headId, skcId);
        jdbc.update("""
                INSERT INTO DS_ItemBomLine (LineId, HeadId, MtrCatagory, UsePart, ItemUseNum, Wastage)
                VALUES (?, ?, '主面料', '大身', 1.25, 3.0)
                """, uid(), headId);

        Map<String, Object> data = itemBomController.printData(headId).getData();
        assertNotNull(data);
        Map<?, ?> skcMap = (Map<?, ?>) data.get("skc");
        assertEquals(itemSkc, skcMap.get("itemSkc"));
        List<?> lines = (List<?>) data.get("lines");
        assertEquals(1, lines.size());
        Map<?, ?> line = (Map<?, ?>) lines.get(0);
        assertEquals("主面料", line.get("mtrCatagory"));
        assertEquals(1.25, ((Number) line.get("itemUseNum")).doubleValue(), 0.001);
    }

    @Test
    @DisplayName("大货BOM打印：BOM 不存在 → 404 语义")
    void itemBomPrintNotFound() {
        BizException ex = assertThrows(BizException.class, () -> itemBomController.printData(uid()));
        assertTrue(ex.getMessage().contains("大货BOM不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("商品导入模板可下载且为合法 xlsx")
    void importTemplate() {
        byte[] body = assertDoesNotThrow(() -> importController.importTemplate().getBody());
        assertNotNull(body);
        assertTrue(body.length > 4);
        assertEquals((byte) 'P', body[0]);
        assertEquals((byte) 'K', body[1]);
    }
}
