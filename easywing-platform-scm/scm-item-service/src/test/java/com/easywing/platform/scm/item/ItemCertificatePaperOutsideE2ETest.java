package com.easywing.platform.scm.item;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.item.controller.ItemCertificateController;
import com.easywing.platform.scm.item.controller.ItemPaperController;
import com.easywing.platform.scm.item.controller.OutsideItemController;
import com.easywing.platform.scm.item.entity.ItemCertificate;
import com.easywing.platform.scm.item.entity.ItemPaper;
import com.easywing.platform.scm.item.entity.OutsideItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 商品域三项（合格证 / 图纸 / 外部款号）端到端测试，移植原 DS 控制器校验。
 */
@SpringBootTest
class ItemCertificatePaperOutsideE2ETest {

    private static final String P = "icp-";

    @Autowired private ItemCertificateController certificateController;
    @Autowired private ItemPaperController paperController;
    @Autowired private OutsideItemController outsideController;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_ItemCertificate WHERE ItemSku LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemPaper WHERE ItemSpu LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_OutsideItem WHERE DesignCode LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemSkc WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE DesignCode LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Size WHERE SizeCode LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
    }

    private String skc(String spu, String skc) {
        String id = uid();
        jdbc.update("""
                INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemSpu, ItemName, CreateDate)
                VALUES (?, ?, ?, ?, NOW())
                """, id, skc, spu, P + "款名");
        return id;
    }

    @Test
    @DisplayName("合格证：SKC 必须存在、尺码代码必须存在、SKU 唯一")
    void certificateRules() {
        String skcCode = P + "SKC001";
        skc(P + "SPU001", skcCode);
        String sizeCode = P + "S001";
        jdbc.update("INSERT INTO BASE_Size (Id, RankNo, SizeCode, SizeName, CreateDate) VALUES (?, 1, ?, ?, NOW())", uid(), sizeCode, P + "S");

        ItemCertificate ok = new ItemCertificate();
        ok.setItemSkc(skcCode);
        ok.setItemSku(P + "SKU001");
        ok.setSizeCode(sizeCode);
        ok.setSizeName(P + "S");
        certificateController.create(ok);

        ItemCertificate badSkc = new ItemCertificate();
        badSkc.setItemSkc(P + "NOT-EXIST");
        badSkc.setItemSku(P + "SKU002");
        BizException e1 = assertThrows(BizException.class, () -> certificateController.create(badSkc));
        assertTrue(e1.getMessage().contains("不存在大货款号管理中"));

        ItemCertificate badSize = new ItemCertificate();
        badSize.setItemSkc(skcCode);
        badSize.setItemSku(P + "SKU003");
        badSize.setSizeCode(P + "NO-SIZE");
        BizException e2 = assertThrows(BizException.class, () -> certificateController.create(badSize));
        assertTrue(e2.getMessage().contains("不存在尺码中"));

        ItemCertificate dup = new ItemCertificate();
        dup.setItemSkc(skcCode);
        dup.setItemSku(P + "SKU001");
        dup.setSizeCode(sizeCode);
        BizException e3 = assertThrows(BizException.class, () -> certificateController.create(dup));
        assertTrue(e3.getMessage().contains("已存在"));

        var list = certificateController.withDetail().getData();
        assertEquals(1, list.size());
        assertEquals(P + "款名", list.get(0).get("itemName"));
        assertEquals(P + "S", list.get(0).get("sizeName"));
    }

    @Test
    @DisplayName("图纸：大货款号必须存在且唯一")
    void paperRules() {
        String spu = P + "SPU100";
        skc(spu, P + "SKC100");

        ItemPaper ok = new ItemPaper();
        ok.setItemSpu(spu);
        ok.setItemPaperFileName(P + "图纸.pdf");
        paperController.create(ok);

        ItemPaper badSpu = new ItemPaper();
        badSpu.setItemSpu(P + "NO-SPU");
        BizException e1 = assertThrows(BizException.class, () -> paperController.create(badSpu));
        assertTrue(e1.getMessage().contains("不存在"));

        ItemPaper dup = new ItemPaper();
        dup.setItemSpu(spu);
        BizException e2 = assertThrows(BizException.class, () -> paperController.create(dup));
        assertTrue(e2.getMessage().contains("已存在"));

        var list = paperController.withDetail().getData();
        assertEquals(1, list.size());
        assertEquals(P + "图纸.pdf", list.get(0).get("itemPaperFileName"));
    }

    @Test
    @DisplayName("外部款号：不强制唯一（原逻辑已注释），但有 DsId 时须校验设计存在")
    void outsideItemRules() {
        OutsideItem noDesign = new OutsideItem();
        noDesign.setDesignCode(P + "DS001");
        noDesign.setItemSkc(P + "SKC200");
        outsideController.create(noDesign);
        // 同款号可再加一行（原系统未加唯一约束）
        outsideController.create(noDesign);

        OutsideItem badDesign = new OutsideItem();
        badDesign.setDesignCode(P + "DS002");
        badDesign.setDsId(P + "NOT-EXIST");
        BizException e = assertThrows(BizException.class, () -> outsideController.create(badDesign));
        assertTrue(e.getMessage().contains("找不到设计款号"));

        var list = outsideController.withDetail().getData();
        assertEquals(2, list.size());
    }
}
