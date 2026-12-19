package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.scm.inventory.entity.InvWarning;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.MtrCodeSafeInv;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.mapper.MtrCodeSafeInvMapper;
import com.easywing.platform.scm.inventory.service.InvWarningService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 库存预警 端到端测试（Task 62）
 * <p>
 * 覆盖缺货预警与超储预警（最高库存存 MtrCodeSafeInv.Att2）的生成、分级与去重。
 * 夹具以 {@code iw-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class InvWarningE2ETest {

    private static final String P = "iw-";
    private static final String OUT_OF_STOCK = "OUT_OF_STOCK";
    private static final String OVER_STOCK = "OVER_STOCK";

    @Autowired
    private InvWarningService warningService;

    @Autowired
    private MtrCodeSafeInvMapper safeInvMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        warningService.lambdaUpdate().likeRight(InvWarning::getMtrCodeId, P).remove();
        safeInvMapper.delete(new LambdaQueryWrapper<MtrCodeSafeInv>().likeRight(MtrCodeSafeInv::getMtrCodeId, P));
        inventoryMapper.delete(new LambdaQueryWrapper<Inventory>().likeRight(Inventory::getMtrCodeId, P));
    }

    private void safeInv(String mtr, Double safe, Double max) {
        MtrCodeSafeInv s = new MtrCodeSafeInv();
        s.setMtrCodeId(mtr);
        s.setSafeInvQty(safe);
        s.setAtt2(max);
        s.setIsEnabled(true);
        safeInvMapper.insert(s);
    }

    private void stock(String mtr, double qty) {
        Inventory i = new Inventory();
        i.setMtrCodeId(mtr);
        i.setQuantity(qty);
        inventoryMapper.insert(i);
    }

    private List<InvWarning> warningsOf(String mtr, String type) {
        return warningService
                .lambdaQuery()
                .eq(InvWarning::getMtrCodeId, mtr)
                .eq(InvWarning::getWarningType, type)
                .list();
    }

    @Test
    @DisplayName("缺货预警：低于安全库存生成并按比例分级，已足够则不生成")
    void outOfStock() {
        String low = uid();
        safeInv(low, 100d, null);
        stock(low, 40d); // 40% → CRITICAL
        String ok = uid();
        safeInv(ok, 100d, null);
        stock(ok, 150d);

        warningService.generate();

        List<InvWarning> w = warningsOf(low, OUT_OF_STOCK);
        assertEquals(1, w.size());
        assertEquals("CRITICAL", w.get(0).getWarningLevel());
        assertEquals(40d, w.get(0).getCurrentQty());
        assertTrue(warningsOf(ok, OUT_OF_STOCK).isEmpty(), "库存充足不应生成缺货预警");
    }

    @Test
    @DisplayName("超储预警：高于最高库存(Att2)生成并按超出比例分级")
    void overStock() {
        String over = uid();
        safeInv(over, 10d, 100d);
        stock(over, 180d); // 1.8 倍 → CRITICAL

        String mild = uid();
        safeInv(mild, 10d, 100d);
        stock(mild, 110d); // 1.1 倍 → TIP

        String normal = uid();
        safeInv(normal, 10d, 100d);
        stock(normal, 90d);

        warningService.generate();

        List<InvWarning> w1 = warningsOf(over, OVER_STOCK);
        assertEquals(1, w1.size(), "超储应生成预警");
        assertEquals("CRITICAL", w1.get(0).getWarningLevel());
        assertEquals(180d, w1.get(0).getCurrentQty());
        assertEquals(100d, w1.get(0).getSafeInvQty(), "SafeInvQty 记录最高库存基准");

        List<InvWarning> w2 = warningsOf(mild, OVER_STOCK);
        assertEquals(1, w2.size());
        assertEquals("TIP", w2.get(0).getWarningLevel());

        assertTrue(warningsOf(normal, OVER_STOCK).isEmpty(), "未超最高库存不应生成");
    }

    @Test
    @DisplayName("未配置最高库存(Att2 为空)时不生成超储预警")
    void overStockRequiresMax() {
        String mtr = uid();
        safeInv(mtr, 10d, null);
        stock(mtr, 999d);

        warningService.generate();

        assertTrue(warningsOf(mtr, OVER_STOCK).isEmpty(), "无最高库存配置不应生成超储预警");
    }

    @Test
    @DisplayName("去重：同一物料同类型已有未处理预警时不重复生成")
    void deduplicate() {
        String mtr = uid();
        safeInv(mtr, 10d, 100d);
        stock(mtr, 500d);

        warningService.generate();
        warningService.generate();

        assertEquals(1, warningsOf(mtr, OVER_STOCK).size(), "重复扫描不应生成多条超储预警");
    }

    @Test
    @DisplayName("缺货与超储可并存判断，互不影响（以阈值为界）")
    void bothTypesIndependent() {
        // 安全 100，最高 200，库存 150 → 既不缺货也不超储
        String mid = uid();
        safeInv(mid, 100d, 200d);
        stock(mid, 150d);
        warningService.generate();
        assertTrue(warningsOf(mid, OUT_OF_STOCK).isEmpty());
        assertTrue(warningsOf(mid, OVER_STOCK).isEmpty());

        // 安全 300，最高 400，库存 250 → 缺货但未超储
        String conflict = uid();
        safeInv(conflict, 300d, 400d);
        stock(conflict, 250d);
        warningService.generate();
        assertEquals(1, warningsOf(conflict, OUT_OF_STOCK).size(), "低于安全库存应缺货预警");
        assertTrue(warningsOf(conflict, OVER_STOCK).isEmpty(), "未超 400 不应超储预警");

        // 安全 100，最高 200，库存 250 → 未缺货但已超储
        String overOnly = uid();
        safeInv(overOnly, 100d, 200d);
        stock(overOnly, 250d);
        warningService.generate();
        assertTrue(warningsOf(overOnly, OUT_OF_STOCK).isEmpty());
        assertEquals(1, warningsOf(overOnly, OVER_STOCK).size());
    }

    @Test
    @DisplayName("停用的安全库存配置不参与预警生成")
    void disabledConfigIgnored() {
        String mtr = uid();
        MtrCodeSafeInv s = new MtrCodeSafeInv();
        s.setMtrCodeId(mtr);
        s.setSafeInvQty(100d);
        s.setAtt2(10d);
        s.setIsEnabled(false);
        safeInvMapper.insert(s);
        stock(mtr, 5d);

        warningService.generate();

        assertTrue(warningService
                .lambdaQuery()
                .eq(InvWarning::getMtrCodeId, mtr)
                .list()
                .isEmpty());
    }
}
