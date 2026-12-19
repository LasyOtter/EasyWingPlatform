package com.easywing.platform.scm.finance.integration;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * 基于 HTTP 的第三方出站实现（OMS / POS 预留接口）
 * <p>
 * 端点通过配置注入，外部系统就绪后只需填 URL 即可打通，无需改代码：
 * <pre>
 * scm.integration.oms.url: https://oms.example.com/api
 * scm.integration.pos.url: https://pos.example.com/api
 * </pre>
 * 未配置 URL 时返回明确失败原因（不抛异常），调用方据此记录调用日志与同步状态。
 * <p>
 * 请求形态约定（可按真实接口调整 {@link #buildUrl} 与请求体）：
 * {@code POST {baseUrl}/{method}}，请求体为原始 payload（JSON）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class HttpOutboundConnector implements OutboundConnector {

    private final RestClient restClient;
    private final String omsUrl;
    private final String posUrl;

    public HttpOutboundConnector(
            @Value("${scm.integration.oms.url:}") String omsUrl, @Value("${scm.integration.pos.url:}") String posUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = RestClient.builder().requestFactory(factory).build();
        this.omsUrl = omsUrl;
        this.posUrl = posUrl;
    }

    @Override
    public CallResult call(String system, String method, String payload) {
        String base = baseUrlOf(system);
        if (!StringUtils.hasText(base)) {
            return OutboundConnector.CallResult.fail(
                    system + " 接口地址未配置（scm.integration." + system.toLowerCase() + ".url）");
        }
        String url = buildUrl(base, method);
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("system", system);
        detail.put("method", method);
        detail.put("url", url);
        try {
            String resp = restClient
                    .post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload == null ? "{}" : payload)
                    .retrieve()
                    .body(String.class);
            log.info("[Outbound] {} {} 调用成功", system, method);
            return OutboundConnector.CallResult.ok(resp);
        } catch (RestClientResponseException e) {
            String body = e.getResponseBodyAsString();
            String err = "HTTP " + e.getStatusCode().value() + ": " + truncate(body);
            log.warn("[Outbound] {} {} 调用失败: {}", system, method, err);
            return new OutboundConnector.CallResult(false, truncate(body), err, detail);
        } catch (Exception e) {
            String err = "调用异常: " + e.getMessage();
            log.warn("[Outbound] {} {} {}", system, method, err);
            return new OutboundConnector.CallResult(false, null, err, detail);
        }
    }

    private String baseUrlOf(String system) {
        if ("OMS".equalsIgnoreCase(system)) {
            return omsUrl;
        }
        if ("POS".equalsIgnoreCase(system)) {
            return posUrl;
        }
        return null;
    }

    /** 拼接端点：{base}/{method}，自动处理多余斜杠 */
    String buildUrl(String base, String method) {
        String b = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        String m = method == null ? "" : (method.startsWith("/") ? method.substring(1) : method);
        return m.isEmpty() ? b : b + "/" + m;
    }

    private String truncate(String s) {
        if (s == null) return "";
        return s.length() > 500 ? s.substring(0, 500) + "..." : s;
    }
}
