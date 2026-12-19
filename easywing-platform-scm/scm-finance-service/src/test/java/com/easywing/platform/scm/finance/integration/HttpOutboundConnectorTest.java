package com.easywing.platform.scm.finance.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 第三方出站接口 预留实现 测试（OMS / POS）
 * <p>
 * 验证未配置端点时返回明确失败原因、URL 拼接规则，以及不支持的系统标识。
 * 不产生真实外呼（端点为空或使用不可达的 mock 域名时仅校验返回语义）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
class HttpOutboundConnectorTest {

    @Test
    @DisplayName("未配置端点：OMS/POS 返回明确失败原因，不抛异常")
    void notConfigured() {
        HttpOutboundConnector c = new HttpOutboundConnector("", "");

        OutboundConnector.CallResult oms = c.call("OMS", "order.create", "{}");
        assertFalse(oms.success());
        assertTrue(oms.error().contains("OMS 接口地址未配置"));

        OutboundConnector.CallResult pos = c.call("POS", "sale.push", "{}");
        assertFalse(pos.success());
        assertTrue(pos.error().contains("POS 接口地址未配置"));
    }

    @Test
    @DisplayName("未知系统标识返回失败")
    void unknownSystem() {
        HttpOutboundConnector c = new HttpOutboundConnector("http://x", "http://y");
        OutboundConnector.CallResult r = c.call("WMS", "x", "{}");
        assertFalse(r.success());
        assertTrue(r.error().contains("接口地址未配置"));
    }

    @Test
    @DisplayName("URL 拼接：正确处理多余斜杠与方法前缀")
    void buildUrl() {
        HttpOutboundConnector c = new HttpOutboundConnector("http://x", "http://y");
        assertEquals("http://oms/api/order.create", c.buildUrl("http://oms/api", "order.create"));
        assertEquals("http://oms/api/order.create", c.buildUrl("http://oms/api/", "order.create"));
        assertEquals("http://oms/api/order.create", c.buildUrl("http://oms/api/", "/order.create"));
        assertEquals("http://oms/api", c.buildUrl("http://oms/api", ""));
        assertEquals("http://oms/api", c.buildUrl("http://oms/api/", null));
    }

    @Test
    @DisplayName("端点为不可达地址：返回失败并携带错误原因（不崩溃）")
    void unreachableEndpoint() {
        // 127.0.0.1:1 必然连接失败，验证异常被转换为失败结果
        HttpOutboundConnector c = new HttpOutboundConnector("http://127.0.0.1:1/api", "http://127.0.0.1:1/api");
        OutboundConnector.CallResult r = c.call("OMS", "order.create", "{}");
        assertFalse(r.success());
        assertNotNull(r.error());
        assertTrue(r.error().contains("调用失败") || r.error().contains("调用异常"));
    }
}
