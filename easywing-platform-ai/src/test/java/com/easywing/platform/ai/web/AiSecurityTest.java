package com.easywing.platform.ai.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AI 服务鉴权集成测试
 * <p>
 * 走完整 Spring Security 过滤器链，验证受保护端点对匿名请求返回 401，
 * 以及健康检查端点保持匿名可访问。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AiSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("未携带令牌的聊天请求返回 401")
    void chatRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/ai/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"model\":\"gpt-4o\",\"messages\":[]}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"));
    }

    @Test
    @DisplayName("未携带令牌的 Agent 执行请求返回 401")
    void agentExecuteRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/ai/agent/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agentId\":\"default\",\"prompt\":\"hi\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("未携带令牌的工具执行请求返回 401")
    void toolExecuteRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/ai/tools/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toolName\":\"calculator\",\"arguments\":{}}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("健康检查端点匿名可访问（状态码层面）")
    void healthIsPublic() throws Exception {
        // Controller 返回 Mono，MockMvc 的 servlet 栈不会为其阻塞求值，响应体为空；
        // 此处断言鉴权结果（放行即 200，拦截即 401），这是该端点的安全契约。
        mockMvc.perform(get("/api/v1/ai/health"))
                .andExpect(status().isOk());
    }


    @Test
    @DisplayName("无效令牌返回 401")
    void invalidTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/ai/models")
                        .header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }
}
