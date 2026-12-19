package com.easywing.platform.scm.purchase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.purchase.controller.VendorController;
import com.easywing.platform.scm.purchase.mapper.PurchaseTestFixtureMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 供应商常用信息修改 端到端测试（移植原 {@code PDC/VdMerchandiser}）。
 * <p>覆盖：省份/城市名回填、城市名非法拒绝、面辅料商等级只允许 A 的三条分支。
 */
@SpringBootTest
class VendorMerchandiserInfoE2ETest {

    private static final String P = "vmi-";

    @Autowired
    private VendorController controller;

    @Autowired
    private PurchaseTestFixtureMapper fixture;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        fixture.deleteVendorByIdPrefix(P + "%");
        fixture.deleteRegionByNamePrefix(P + "%");
    }

    private Object v(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private String vendor(String level) {
        String id = uid();
        fixture.insertVendorForMerchandiser(id, P + "供应商", P + "VD001", level);
        return id;
    }

    private VendorController.MerchandiserInfoRequest req(Integer provinceId, String cityName, String level) {
        return new VendorController.MerchandiserInfoRequest(
                true,
                P + "销售",
                P + "经理",
                "13800000000",
                "021-12345678",
                P + "采购",
                P + "跟单",
                P + "开发",
                P + "QC",
                P + "成分检测",
                provinceId,
                cityName,
                P + "地址",
                null,
                null,
                level);
    }

    /** 地区表 Id 为自增 int，插入后回读 */
    private int insertRegion(String name, Integer parentId) {
        fixture.insertRegion(name, parentId == null ? null : String.valueOf(parentId), parentId == null ? "1" : "2");
        return fixture.selectMaxRegionIdByName(name);
    }

    @Test
    @DisplayName("省份/城市名回填，城市名按省份定位成功")
    void cityResolved() {
        int province = insertRegion(P + "省", null);
        int city = insertRegion(P + "市", province);
        String vd = vendor(null);

        var out = controller
                .updateMerchandiserInfo(vd, req(province, P + "市", null))
                .getData();
        assertEquals(city, ((Number) v(out, "cityId")).intValue());

        var list = controller.merchandiserInfo(P + "供应商").getData();
        assertEquals(1, list.size());
        assertEquals(P + "省", v(list.get(0), "provinceName"));
        assertEquals(P + "市", v(list.get(0), "cityName"));
    }

    @Test
    @DisplayName("城市名不存在 → 明确报「城市不合法」")
    void invalidCityRejected() {
        int province = insertRegion(P + "省", null);
        String vd = vendor(null);
        BizException ex = assertThrows(
                BizException.class, () -> controller.updateMerchandiserInfo(vd, req(province, P + "不存在市", null)));
        assertTrue(ex.getMessage().contains("不合法"));
    }

    @Test
    @DisplayName("真实地区数据：河北省下的石家庄市可被定位（迁移后联动生效）")
    void realRegionDataWorks() {
        Integer provinceId = fixture.selectHebeiProvinceId();
        Integer cityId = fixture.selectShijiazhuangCityId(String.valueOf(provinceId));
        org.junit.jupiter.api.Assumptions.assumeTrue(
                provinceId != null && cityId != null, "地区主数据未导入时跳过（已由 BASE_Region 迁移提供）");

        String vd = vendor(null);
        assertEquals(
                cityId,
                ((Number) v(
                                controller
                                        .updateMerchandiserInfo(vd, req(provinceId, "石家庄市", null))
                                        .getData(),
                                "cityId"))
                        .intValue());
    }

    @Test
    @DisplayName("面辅料商等级只允许 A：A 置空、非 A 保留原等级、A 照常写入")
    void levelARules() {
        String vdA = vendor("A");
        assertNull(
                v(controller.updateMerchandiserInfo(vdA, req(null, null, null)).getData(), "mtrVdLevel"),
                "原为 A 且本次为空时应清空");

        String vdB = vendor("B");
        assertEquals(
                "B",
                v(controller.updateMerchandiserInfo(vdB, req(null, null, "C")).getData(), "mtrVdLevel"),
                "填非 A 时应保留原等级");

        String vdC = vendor(null);
        assertEquals(
                "A",
                v(controller.updateMerchandiserInfo(vdC, req(null, null, "A")).getData(), "mtrVdLevel"));
    }
}
