package com.easywing.platform.scm.system.notify;

import java.util.Map;

/**
 * Webhook HTTP 投递抽象
 * <p>
 * 抽离网络层以便单测替换（生产用 {@link RestClientWebhookPoster}）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface WebhookPoster {

    /**
     * POST JSON。
     *
     * @param url      完整 URL（可含查询参数）
     * @param jsonBody JSON 请求体
     * @return 响应体全文（非 2xx 时实现应抛 {@link WebhookException}）
     */
    String postJson(String url, String jsonBody);

    /**
     * POST 表单（application/x-www-form-urlencoded），通用短信网关常用。
     *
     * @param url  完整 URL（可含查询参数）
     * @param form 表单键值（不需要预先编码，由实现负责）
     * @return 响应体全文（非 2xx 时实现应抛 {@link WebhookException}）
     */
    String postForm(String url, java.util.Map<String, String> form);

    /**
     * GET 请求（参数已拼在 url 上），通用短信网关另一种常见形态。
     *
     * @param url 完整 URL（含查询参数）
     * @return 响应体全文（非 2xx 时实现应抛 {@link WebhookException}）
     */
    String get(String url);

    /** 网络/HTTP 失败 */
    class WebhookException extends RuntimeException {
        private final Integer status;
        private final Map<String, Object> detail;

        public WebhookException(String message, Integer status, Map<String, Object> detail) {
            super(message);
            this.status = status;
            this.detail = detail == null ? Map.of() : detail;
        }

        public Integer getStatus() {
            return status;
        }

        public Map<String, Object> getDetail() {
            return detail;
        }
    }
}
