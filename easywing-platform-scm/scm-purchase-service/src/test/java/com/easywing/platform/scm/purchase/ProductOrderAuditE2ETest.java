package com.easywing.platform.scm.purchase;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.SystemWorkflowClient;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import com.easywing.platform.scm.purchase.service.ProductHeaderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 采购订单审批记录 端到端测试
 * <p>
 * 验证审核通过/驳回时，审批意见与驳回原因经 {@link SystemWorkflowClient}
 * 写入系统服务 SYS_AuditHis（BsnId=采购单 Id）。Feign 客户端以 Mock 替代。
 * 夹具以 {@code po-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ProductOrderAuditE2ETest {

    private static final String P = "po-";

    @Autowired
    private ProductHeaderService service;

    @MockBean
    private SystemWorkflowClient workflowClient;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        // 默认：启动实例与推进审批均成功
        when(workflowClient.createInstance(anyMap())).thenReturn(Result.ok(new Object()));
        when(workflowClient.approveBsn(anyString(), anyMap())).thenReturn(Result.ok(Map.of("finished", true)));
    }

    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(ProductHeader::getHeadId, P).remove();
    }

    private ProductHeader newOrder() {
        ProductHeader h = new ProductHeader();
        h.setHeadId(uid());
        h.setItemSpu("SPU-TEST");
        h.setOrderStatus(1); // 待审核
        service.save(h);
        return h;
    }

    @Test
    @DisplayName("审核通过：状态置已审核，审批意见与审批人写入审批记录")
    void approveWritesAuditRecord() {
        ProductHeader order = newOrder();

        service.approve(order.getHeadId(), "zhangsan", "款式与数量核对无误");

        assertEquals(2, service.getById(order.getHeadId()).getOrderStatus());

        // 校验启动实例入参
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> startCap = ArgumentCaptor.forClass(Map.class);
        verify(workflowClient).createInstance(startCap.capture());
        Map<String, Object> start = startCap.getValue();
        assertEquals("PRODUCT_ORDER", start.get("flowCode"));
        assertEquals(order.getHeadId(), start.get("bsnId"));
        assertEquals("zhangsan", start.get("user"));

        // 校验推进审批入参（意见落库的关键）
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> bodyCap = ArgumentCaptor.forClass(Map.class);
        verify(workflowClient).approveBsn(org.mockito.ArgumentMatchers.eq(order.getHeadId()), bodyCap.capture());
        Map<String, Object> body = bodyCap.getValue();
        assertEquals(true, body.get("pass"));
        assertEquals("款式与数量核对无误", body.get("opinion"));
        assertEquals("zhangsan", body.get("user"));
    }

    @Test
    @DisplayName("审核驳回：状态置已驳回，驳回原因作为意见写入审批记录")
    void rejectWritesAuditRecord() {
        ProductHeader order = newOrder();

        service.reject(order.getHeadId(), "lisi", "单价高于合同约定");

        assertEquals(3, service.getById(order.getHeadId()).getOrderStatus());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> bodyCap = ArgumentCaptor.forClass(Map.class);
        verify(workflowClient).approveBsn(org.mockito.ArgumentMatchers.eq(order.getHeadId()), bodyCap.capture());
        Map<String, Object> body = bodyCap.getValue();
        assertEquals(false, body.get("pass"));
        assertEquals("单价高于合同约定", body.get("opinion"));
        assertEquals("lisi", body.get("user"));
    }

    @Test
    @DisplayName("通过未填意见时，默认意见为「审核通过」并落库")
    void approveWithoutOpinionUsesDefault() {
        ProductHeader order = newOrder();

        service.approve(order.getHeadId(), "wangwu", null);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> bodyCap = ArgumentCaptor.forClass(Map.class);
        verify(workflowClient).approveBsn(org.mockito.ArgumentMatchers.eq(order.getHeadId()), bodyCap.capture());
        assertEquals("审核通过", bodyCap.getValue().get("opinion"));
    }

    @Test
    @DisplayName("驳回原因必填，缺失时拒绝且不改状态")
    void rejectRequiresReason() {
        ProductHeader order = newOrder();

        BizException e = assertThrows(BizException.class,
                () -> service.reject(order.getHeadId(), "lisi", "  "));
        assertTrue(e.getMessage().contains("驳回原因"));
        assertEquals(1, service.getById(order.getHeadId()).getOrderStatus(), "校验失败不应改状态");
    }

    @Test
    @DisplayName("系统服务不可用时：状态仍流转，审批记录写入失败仅告警不抛错")
    void auditFailureDoesNotBlockStatusChange() {
        ProductHeader order = newOrder();
        when(workflowClient.createInstance(anyMap()))
                .thenReturn(Result.fail(503, "系统服务降级"));
        when(workflowClient.approveBsn(anyString(), anyMap()))
                .thenReturn(Result.fail(503, "系统服务降级"));

        // 不应抛异常
        service.approve(order.getHeadId(), "zhangsan", "同意");

        assertEquals(2, service.getById(order.getHeadId()).getOrderStatus(), "主单状态仍应流转");
    }

    @Test
    @DisplayName("非待审核状态不可再次审核/驳回")
    void statusGuards() {
        ProductHeader order = newOrder();
        service.approve(order.getHeadId(), "zhangsan", "同意");

        assertThrows(BizException.class, () -> service.approve(order.getHeadId(), "a", "b"));
        assertThrows(BizException.class, () -> service.reject(order.getHeadId(), "a", "原因"));
    }

    @Test
    @DisplayName("款式必填，缺款式无法创建")
    void itemSpuRequired() {
        ProductHeader h = new ProductHeader();
        h.setHeadId(uid());
        assertThrows(BizException.class, () -> service.save(h));
    }
}
