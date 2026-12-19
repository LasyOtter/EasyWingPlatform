package com.easywing.platform.scm.system.notify;

import java.time.Duration;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * 基于 Spring RestClient 的 Webhook 投递实现
 * <p>
 * 默认连接 3s、读 10s 超时；非 2xx 统一转 {@link WebhookException} 并携带响应体，便于记录失败原因。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class RestClientWebhookPoster implements WebhookPoster {

    private final RestClient restClient;

    public RestClientWebhookPoster() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public String postJson(String url, String jsonBody) {
        try {
            return restClient
                    .post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonBody)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException e) {
            throw wrap(e);
        } catch (Exception e) {
            throw new WebhookException("调用失败: " + e.getMessage(), null, Map.of());
        }
    }

    @Override
    public String postForm(String url, Map<String, String> form) {
        try {
            org.springframework.util.MultiValueMap<String, String> body =
                    new org.springframework.util.LinkedMultiValueMap<>();
            form.forEach((k, v) -> body.add(k, v == null ? "" : v));
            return restClient
                    .post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException e) {
            throw wrap(e);
        } catch (Exception e) {
            throw new WebhookException("调用失败: " + e.getMessage(), null, Map.of());
        }
    }

    @Override
    public String get(String url) {
        try {
            return restClient.get().uri(url).retrieve().body(String.class);
        } catch (RestClientResponseException e) {
            throw wrap(e);
        } catch (Exception e) {
            throw new WebhookException("调用失败: " + e.getMessage(), null, Map.of());
        }
    }

    private WebhookException wrap(RestClientResponseException e) {
        return new WebhookException(
                "HTTP " + e.getStatusCode().value() + ": " + truncate(e.getResponseBodyAsString()),
                e.getStatusCode().value(),
                Map.of("body", truncate(e.getResponseBodyAsString())));
    }

    private String truncate(String s) {
        if (s == null) return "";
        return s.length() > 300 ? s.substring(0, 300) + "..." : s;
    }
}
