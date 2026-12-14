package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.client.SystemWorkflowClient;
import com.easywing.platform.scm.design.entity.TechAttr;
import com.easywing.platform.scm.design.service.TechAttrService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 工艺属性停用审批 端到端测试
 * <p>
 * 验证：启用直接生效；停用须经 SYS_FlowConfig 流程 {@code TECH_ATTR_DISABLE} 审批，
 * 末级通过才真正停用；多级未完成时保持启用。审批客户端以 Mock 替代。
 * 夹具以 {@code ta-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class TechAttrDisableApprovalE2ETest {

    private static final String P = "ta-";

    @Autowired
    private TechAttrService service;
    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbc;

    @MockBean
    private SystemWorkflowClient workflowClient;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        when(workflowClient.createInstance(anyMap())).thenReturn(Result.ok(new Object()));
        when(workflowClient.approveBsn(anyString(), anyMap()))
                .thenReturn(Result.ok(Map.of("finished", true, "passed", true)));
    }

    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(TechAttr::getDsId, P).remove();
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
    }

    private TechAttr newAttr(boolean enabled) {
        // 技术属性要求设计款号真实存在（原 DesignTeahAttrController._Add 规则）
        String dsId = uid();
        jdbc.update("INSERT INTO DS_Design (Id, DesignCode, OrgId, OrganizationId) VALUES (?, ?, 7, 9)",
                dsId, "DC-" + dsId.substring(3, 11));
        TechAttr a = new TechAttr();
        a.setDsId(dsId);
        a.setTechGPerMeter(1.5);
        a.setIsEnabled(enabled);
        service.save(a);
        return a;
    }

    @Test
    @DisplayName("停用：审批通过后真正置为停用，且流程编码与说明正确传出")
    void disableAfterApproval() {
        TechAttr a = newAttr(true);

        Map<String, Object> r = service.setEnabled(a.getId(), false, "工艺已淘汰", "zhangsan");

        assertEquals(false, r.get("enabled"));
        assertEquals(true, r.get("finished"));
        assertEquals(false, service.getById(a.getId()).getIsEnabled(), "审批通过应真正停用");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> startCap = ArgumentCaptor.forClass(Map.class);
        verify(workflowClient).createInstance(startCap.capture());
        assertEquals("TECH_ATTR_DISABLE", startCap.getValue().get("flowCode"));
        assertEquals(a.getId(), startCap.getValue().get("bsnId"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> bodyCap = ArgumentCaptor.forClass(Map.class);
        verify(workflowClient).approveBsn(org.mockito.ArgumentMatchers.eq(a.getId()), bodyCap.capture());
        assertEquals(true, bodyCap.getValue().get("pass"));
        assertEquals("工艺已淘汰", bodyCap.getValue().get("opinion"));
    }

    @Test
    @DisplayName("停用说明必填")
    void opinionRequired() {
        TechAttr a = newAttr(true);

        BizException e = assertThrows(BizException.class,
                () -> service.setEnabled(a.getId(), false, "  ", "zhangsan"));
        assertTrue(e.getMessage().contains("停用说明"));
        assertEquals(true, service.getById(a.getId()).getIsEnabled(), "校验失败不应停用");
    }

    @Test
    @DisplayName("已停用不可重复申请停用")
    void alreadyDisabled() {
        TechAttr a = newAttr(false);

        BizException e = assertThrows(BizException.class,
                () -> service.setEnabled(a.getId(), false, "重复", "zhangsan"));
        assertTrue(e.getMessage().contains("已是停用状态"));
    }

    @Test
    @DisplayName("启用无需审批，直接生效")
    void enableDirectly() {
        TechAttr a = newAttr(false);

        Map<String, Object> r = service.setEnabled(a.getId(), true, null, "zhangsan");

        assertEquals(true, r.get("enabled"));
        assertEquals(false, r.get("approvalRequired"));
        assertEquals(true, service.getById(a.getId()).getIsEnabled());
    }

    @Test
    @DisplayName("多级流程未到末级时保持启用，等待上级审批")
    void multiLevelNotFinished() {
        TechAttr a = newAttr(true);
        when(workflowClient.approveBsn(anyString(), anyMap()))
                .thenReturn(Result.ok(Map.of("finished", false, "passed", true)));

        Map<String, Object> r = service.setEnabled(a.getId(), false, "申请停用", "zhangsan");

        assertEquals(true, r.get("enabled"));
        assertEquals(false, r.get("finished"));
        assertEquals(true, service.getById(a.getId()).getIsEnabled(), "未到末级不应停用");
    }

    @Test
    @DisplayName("审批服务不可用时拒绝停用申请（不静默放行）")
    void failWhenWorkflowDown() {
        TechAttr a = newAttr(true);
        when(workflowClient.createInstance(anyMap()))
                .thenReturn(Result.fail(503, "系统服务降级"));

        BizException e = assertThrows(BizException.class,
                () -> service.setEnabled(a.getId(), false, "申请", "zhangsan"));
        assertTrue(e.getMessage().contains("启动停用审批失败"));
        assertEquals(true, service.getById(a.getId()).getIsEnabled());
    }

    @Test
    @DisplayName("工艺属性不存在时报 404 语义错误")
    void notFound() {
        BizException e = assertThrows(BizException.class,
                () -> service.setEnabled(uid(), false, "x", "y"));
        assertTrue(e.getMessage().contains("工艺属性不存在"));
    }

    @Test
    @DisplayName("新增：dsId 必填、GPerMeter 非负")
    void createValidation() {
        TechAttr noDs = new TechAttr();
        noDs.setTechGPerMeter(1d);
        assertThrows(BizException.class, () -> service.save(noDs));

        TechAttr neg = new TechAttr();
        neg.setDsId(uid());
        neg.setTechGPerMeter(-1d);
        assertThrows(BizException.class, () -> service.save(neg));
    }
}
