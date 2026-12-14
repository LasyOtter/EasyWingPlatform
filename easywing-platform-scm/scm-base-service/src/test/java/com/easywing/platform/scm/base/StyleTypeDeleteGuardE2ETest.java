package com.easywing.platform.scm.base;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.base.client.DesignClient;
import com.easywing.platform.scm.base.entity.StyleType;
import com.easywing.platform.scm.base.service.StyleTypeService;
import com.easywing.platform.scm.common.api.Result;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 款式类型删除保护 端到端测试
 * <p>
 * 删除前须同时确认：无下级分类、无关联设计档案（Feign 查 DS_Design.StyleType1）。
 * 设计服务客户端以 Mock 替代。夹具以 {@code st-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class StyleTypeDeleteGuardE2ETest {

    private static final String P = "st-";

    @Autowired
    private StyleTypeService service;

    @MockBean
    private DesignClient designClient;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        // 默认：无关联设计
        when(designClient.listByStyleType(anyString(), anyLong(), anyLong()))
                .thenReturn(Result.ok(Map.of("total", 0)));
    }

    @AfterEach
    void clean() {
        service.lambdaUpdate().likeRight(StyleType::getCode, P).remove();
    }

    private StyleType newType(String code, String parentId) {
        StyleType t = new StyleType();
        t.setName("类型-" + code);
        t.setCode(code);
        t.setParentId(parentId);
        t.setIsEnabled(true);
        service.save(t);
        return t;
    }

    @Test
    @DisplayName("无引用、无子类时可正常删除")
    void deleteWhenNoReference() {
        StyleType t = newType(uid(), null);

        service.removeById(t.getId());

        assertNull(service.getById(t.getId()));
    }

    @Test
    @DisplayName("存在关联设计档案时禁止删除")
    void blockWhenReferencedByDesign() {
        StyleType t = newType(uid(), null);
        when(designClient.listByStyleType(anyString(), anyLong(), anyLong()))
                .thenReturn(Result.ok(Map.of("total", 3)));

        BizException e = assertThrows(BizException.class, () -> service.removeById(t.getId()));
        assertTrue(e.getMessage().contains("关联设计档案"));
        assertNotNull(service.getById(t.getId()), "拦截后不应删除");
    }

    @Test
    @DisplayName("存在下级分类时优先提示下级分类，且不删除")
    void blockWhenHasChildren() {
        StyleType parent = newType(uid(), null);
        newType(uid(), parent.getId());

        BizException e = assertThrows(BizException.class, () -> service.removeById(parent.getId()));
        assertTrue(e.getMessage().contains("下级分类"));
        assertNotNull(service.getById(parent.getId()));
    }

    @Test
    @DisplayName("设计服务不可用时降级放行（保持既有行为，避免跨服务故障阻断基础资料维护）")
    void degradeWhenDesignServiceDown() {
        StyleType t = newType(uid(), null);
        when(designClient.listByStyleType(anyString(), anyLong(), anyLong()))
                .thenReturn(Result.fail(503, "设计服务降级"));

        service.removeById(t.getId());

        assertNull(service.getById(t.getId()), "降级时应放行删除");
    }

    @Test
    @DisplayName("删除保护不影响被引用分类的状态字段")
    void guardDoesNotMutateEntity() {
        StyleType t = newType(uid(), null);
        when(designClient.listByStyleType(anyString(), anyLong(), anyLong()))
                .thenReturn(Result.ok(Map.of("total", 1)));

        assertThrows(BizException.class, () -> service.removeById(t.getId()));
        StyleType after = service.getById(t.getId());
        assertEquals(true, after.getIsEnabled());
        assertEquals(t.getCode(), after.getCode());
    }
}
