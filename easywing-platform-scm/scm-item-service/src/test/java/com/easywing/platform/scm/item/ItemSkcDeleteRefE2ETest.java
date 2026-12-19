package com.easywing.platform.scm.item;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.item.client.InventoryItemSkcRefClient;
import com.easywing.platform.scm.item.client.ProductionItemSkcRefClient;
import com.easywing.platform.scm.item.client.PurchaseItemSkcRefClient;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.service.ItemSkcService;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

/**
 * 商品删除引用校验 端到端测试
 * <p>
 * 删除前须反查采购/库存/生产三域引用；任一存在引用即拒绝，下游不可用时保守拒绝。
 * 三个下游客户端均以 Mock 替代。夹具以 {@code id-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ItemSkcDeleteRefE2ETest {

    private static final String P = "id-";

    @Autowired
    private ItemSkcService service;

    @MockBean
    private PurchaseItemSkcRefClient purchaseRefClient;

    @MockBean
    private InventoryItemSkcRefClient inventoryRefClient;

    @MockBean
    private ProductionItemSkcRefClient productionRefClient;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        stub(0, 0, 0);
    }

    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(ItemSkc::getItemSkc, P).remove();
    }

    private void stub(long purchase, long inventory, long production) {
        when(purchaseRefClient.count(anyString())).thenReturn(Result.ok(Map.of("count", purchase)));
        when(inventoryRefClient.count(anyString())).thenReturn(Result.ok(Map.of("count", inventory)));
        when(productionRefClient.count(anyString())).thenReturn(Result.ok(Map.of("count", production)));
    }

    private ItemSkc newItem() {
        ItemSkc e = new ItemSkc();
        e.setItemSkc(uid());
        e.setItemName("测试商品");
        e.setItemStatus(ScmStatus.DRAFT);
        e.setTagPrice(100d);
        e.setEnabled(false);
        service.save(e);
        return e;
    }

    @Test
    @DisplayName("三域均无引用时可删除")
    void deleteWhenNoReference() {
        ItemSkc e = newItem();

        service.removeById(e.getId());

        assertNull(service.getById(e.getId()));
    }

    @Test
    @DisplayName("采购域存在引用时禁止删除，提示各域明细")
    void blockByPurchase() {
        ItemSkc e = newItem();
        stub(2, 0, 0);

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getId()));
        assertTrue(ex.getMessage().contains("采购 2"), "应提示采购引用数");
        assertTrue(ex.getMessage().contains("库存 0"));
        assertNotNull(service.getById(e.getId()));
    }

    @Test
    @DisplayName("库存域存在引用时禁止删除")
    void blockByInventory() {
        ItemSkc e = newItem();
        stub(0, 5, 0);

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getId()));
        assertTrue(ex.getMessage().contains("库存 5"));
        assertNotNull(service.getById(e.getId()));
    }

    @Test
    @DisplayName("生产域存在引用时禁止删除")
    void blockByProduction() {
        ItemSkc e = newItem();
        stub(0, 0, 7);

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getId()));
        assertTrue(ex.getMessage().contains("生产 7"));
        assertNotNull(service.getById(e.getId()));
    }

    @Test
    @DisplayName("下游服务不可用时保守拒绝删除")
    void rejectWhenDownstreamDown() {
        ItemSkc e = newItem();
        when(purchaseRefClient.count(anyString())).thenReturn(Result.fail(503, "采购服务降级"));

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getId()));
        assertTrue(ex.getMessage().contains("采购服务不可用"));
        assertNotNull(service.getById(e.getId()), "无法确认时不应删除");
    }

    @Test
    @DisplayName("已审核商品即使无引用也不可删除（状态保护优先）")
    void approvedCannotDelete() {
        ItemSkc e = newItem();
        e.setItemStatus(ScmStatus.APPROVED);
        service.updateById(e);

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getId()));
        assertTrue(ex.getMessage().contains("已审核商品不可删除"));
    }
}
