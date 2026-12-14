package com.easywing.platform.scm.item;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.item.client.SalesOrderClient;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.service.ItemSkcService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 商品下架校验 端到端测试
 * <p>
 * 下架前经销售服务确认无未完成订单；销售服务不可用时保守拒绝下架。
 * 销售服务客户端以 Mock 替代。夹具以 {@code is-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ItemSkcOffShelfE2ETest {

    private static final String P = "is-";

    @Autowired
    private ItemSkcService service;

    @MockBean
    private SalesOrderClient salesOrderClient;
    @MockBean
    private com.easywing.platform.scm.item.client.PurchaseItemSkcRefClient purchaseRefClient;
    @MockBean
    private com.easywing.platform.scm.item.client.InventoryItemSkcRefClient inventoryRefClient;
    @MockBean
    private com.easywing.platform.scm.item.client.ProductionItemSkcRefClient productionRefClient;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
    }

    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(ItemSkc::getItemSkc, P).remove();
    }

    private ItemSkc newItem(boolean enabled) {
        ItemSkc e = new ItemSkc();
        e.setItemSkc(uid());
        e.setItemName("测试商品");
        e.setItemStatus(ScmStatus.APPROVED);
        e.setTagPrice(199d);
        e.setStandardPrice(99d);
        e.setEnabled(enabled);
        service.save(e);
        return e;
    }

    private void orders(long count) {
        when(salesOrderClient.unfinishedBySkc(anyString()))
                .thenReturn(Result.ok(Map.of("unfinishedCount", count)));
    }

    @Test
    @DisplayName("存在未完成订单时禁止下架，且商品仍为上架状态")
    void blockOffShelfWithUnfinishedOrders() {
        ItemSkc e = newItem(true);
        orders(3);

        BizException ex = assertThrows(BizException.class, () -> service.changeStatus(e.getId(), false));
        assertTrue(ex.getMessage().contains("3 张未完成销售订单"));
        assertEquals(true, service.getById(e.getId()).getEnabled(), "校验失败不应改变上架状态");
    }

    @Test
    @DisplayName("无未完成订单时允许下架")
    void allowOffShelfWithoutOrders() {
        ItemSkc e = newItem(true);
        orders(0);

        service.changeStatus(e.getId(), false);

        assertEquals(false, service.getById(e.getId()).getEnabled());
    }

    @Test
    @DisplayName("销售服务不可用(503)时保守拒绝下架")
    void rejectWhenSalesServiceUnavailable() {
        ItemSkc e = newItem(true);
        when(salesOrderClient.unfinishedBySkc(anyString()))
                .thenReturn(Result.fail(503, "销售服务降级"));

        BizException ex = assertThrows(BizException.class, () -> service.changeStatus(e.getId(), false));
        assertTrue(ex.getMessage().contains("销售服务不可用"));
        assertEquals(true, service.getById(e.getId()).getEnabled());
    }

    @Test
    @DisplayName("上架不触发订单校验，但需已审核且有价格")
    void onShelfSkipsOrderCheck() {
        ItemSkc e = newItem(false);
        // 即使有未完成订单，上架也应放行
        orders(9);

        service.changeStatus(e.getId(), true);

        assertEquals(true, service.getById(e.getId()).getEnabled());
    }

    @Test
    @DisplayName("上架校验：未审核或无价格时拒绝")
    void onShelfGuards() {
        ItemSkc draft = newItem(false);
        draft.setItemStatus(ScmStatus.DRAFT);
        service.updateById(draft);
        assertThrows(BizException.class, () -> service.changeStatus(draft.getId(), true));

        ItemSkc noPrice = new ItemSkc();
        noPrice.setItemSkc(uid());
        noPrice.setItemName("无价商品");
        noPrice.setItemStatus(ScmStatus.APPROVED);
        noPrice.setEnabled(false);
        service.save(noPrice);
        assertThrows(BizException.class, () -> service.changeStatus(noPrice.getId(), true));
    }
}
