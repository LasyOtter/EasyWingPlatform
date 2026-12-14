package com.easywing.platform.scm.item;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.service.ItemSkcService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 商品「设计 + 颜色」级联校验 端到端测试
 * <p>
 * 原系统商品表单中 DsId/ColorId 为隐藏域：先选设计，再选该设计下开发 BOM 的颜色。
 * 校验规则：二者须同时维护或同时为空；维护时颜色必须属于该设计的 BOM。
 * 夹具以 {@code ic-} 前缀创建并清理（同时清理 BOM 夹具）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ItemSkcDesignColorE2ETest {

    private static final String P = "ic-";

    @Autowired
    private ItemSkcService service;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(ItemSkc::getItemSkc, P).remove();
        jdbc.update("DELETE FROM DS_DevBomHeader WHERE DsId LIKE ?", P + "%");
    }

    private ItemSkc base() {
        ItemSkc e = new ItemSkc();
        e.setItemSkc(uid());
        e.setItemName("测试商品");
        e.setItemStatus(ScmStatus.DRAFT);
        e.setTagPrice(100d);
        return e;
    }

    /** 造一条开发 BOM 头（DsId + ColorId） */
    private void bomHeader(String dsId, String colorId) {
        jdbc.update("""
                INSERT INTO DS_DevBomHeader (HeadId, DsId, ColorId, BomStatus, Category)
                VALUES (?, ?, ?, '大货', '齐色样')
                """, uid(), dsId, colorId);
    }

    @Test
    @DisplayName("未维护设计/颜色可正常保存（二者同时为空）")
    void saveWithoutDesignColor() {
        ItemSkc e = assertDoesNotThrow(() -> {
            ItemSkc x = base();
            service.save(x);
            return x;
        });
        assertNotNull(e.getId());
    }

    @Test
    @DisplayName("只填设计不填颜色 → 拒绝")
    void rejectOnlyDesign() {
        ItemSkc e = base();
        e.setDsId(uid());
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("须同时维护"));
    }

    @Test
    @DisplayName("只填颜色不填设计 → 拒绝")
    void rejectOnlyColor() {
        ItemSkc e = base();
        e.setColorId(uid());
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("须同时维护"));
    }

    @Test
    @DisplayName("颜色不属于该设计 BOM → 拒绝")
    void rejectColorNotInBom() {
        String dsId = uid();
        String otherColor = uid();
        bomHeader(dsId, uid()); // BOM 里是另一个颜色

        ItemSkc e = base();
        e.setDsId(dsId);
        e.setColorId(otherColor);

        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("不属于该设计的开发 BOM"));
    }

    @Test
    @DisplayName("设计与颜色匹配 BOM → 允许保存，且字段落库")
    void saveMatchedDesignColor() {
        String dsId = uid();
        String colorId = uid();
        bomHeader(dsId, colorId);

        ItemSkc e = base();
        e.setDsId(dsId);
        e.setColorId(colorId);
        service.save(e);

        ItemSkc saved = service.getById(e.getId());
        assertEquals(dsId, saved.getDsId(), "DsId 应落库");
        assertEquals(colorId, saved.getColorId(), "ColorId 应落库");
    }

    @Test
    @DisplayName("更新时同样校验：清空设计但保留颜色 → 拒绝")
    void updateValidation() {
        String dsId = uid();
        String colorId = uid();
        bomHeader(dsId, colorId);

        ItemSkc e = base();
        e.setDsId(dsId);
        e.setColorId(colorId);
        service.save(e);

        ItemSkc patch = new ItemSkc();
        patch.setId(e.getId());
        patch.setItemSkc(e.getItemSkc());
        patch.setItemName(e.getItemName());
        patch.setDsId(null);
        patch.setColorId(colorId);

        BizException ex = assertThrows(BizException.class, () -> service.updateById(patch));
        assertTrue(ex.getMessage().contains("须同时维护"));
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, msg);
    }
}
