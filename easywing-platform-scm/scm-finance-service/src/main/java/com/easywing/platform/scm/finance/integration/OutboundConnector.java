package com.easywing.platform.scm.finance.integration;

import java.util.Map;

/**
 * 第三方系统出站调用抽象（OMS / POS 预留接口）
 * <p>
 * 外部系统接口尚未提供，本抽象先固化调用契约；接入真实系统时
 * 只需替换 {@link HttpOutboundConnector} 的实现或新增实现类，业务侧无需改动。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface OutboundConnector {

    /**
     * 向外部系统推送数据。
     *
     * @param system  外部系统标识：OMS / POS
     * @param method  业务方法名，如 order.create
     * @param payload 请求报文（JSON 字符串）
     * @return 调用结果
     */
    CallResult call(String system, String method, String payload);

    /** 调用结果 */
    record CallResult(boolean success, String response, String error, Map<String, Object> detail) {

        public static CallResult ok(String response) {
            return new CallResult(true, response, null, Map.of());
        }

        public static CallResult fail(String error) {
            return new CallResult(false, null, error, Map.of());
        }
    }
}
