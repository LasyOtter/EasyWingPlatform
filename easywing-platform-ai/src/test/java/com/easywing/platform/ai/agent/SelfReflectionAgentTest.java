package com.easywing.platform.ai.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.agent.SelfReflectionAgent.Reflection;
import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;

/**
 * {@link SelfReflectionAgent} 测试
 * <p>
 * 覆盖「执行 → 评审 → 必要时带反馈重试」：高分直出、低分改进重试、反思轮次上限、
 * 模型不可用时视为可接受、以及简单对话响应无 metadata 时不抛空指针。
 */
class SelfReflectionAgentTest {

    private AgentExecutor agentExecutor;
    private AiProviderRegistry providerRegistry;
    private SelfReflectionAgent agent;

    @BeforeEach
    void setUp() {
        agentExecutor = org.mockito.Mockito.mock(AgentExecutor.class);
        providerRegistry = org.mockito.Mockito.mock(AiProviderRegistry.class);
        agent = new SelfReflectionAgent(agentExecutor, providerRegistry, new ObjectMapper());
    }

    @Test
    @DisplayName("评审通过时不重试，反思结果写入元数据")
    void noRetryWhenQualityIsGood() {
        when(agentExecutor.execute(any())).thenReturn(Mono.just(response("正确答案", null)));
        when(providerRegistry.chat(any()))
                .thenReturn(
                        Mono.just(
                                llm(
                                        """
                ```json
                {"qualityScore": 95, "needsImprovement": false, "issues": [], "suggestions": [],
                 "reasoning": "答案准确完整"}
                ```""")));

        AgentResponse result = agent.executeWithReflection(request("问题")).block();

        assertThat(result).isNotNull();
        assertThat(result.getMessage().getContent()).isEqualTo("正确答案");
        assertThat(result.getMetadata().get("reflection")).isInstanceOfSatisfying(Reflection.class, reflection -> {
            assertThat(reflection.getQualityScore()).isEqualTo(95);
            assertThat(reflection.isNeedsImprovement()).isFalse();
            assertThat(reflection.getReasoning()).isEqualTo("答案准确完整");
        });

        verify(agentExecutor, times(1)).execute(any());
    }

    @Test
    @DisplayName("评审不通过时携带问题与建议重试")
    void retriesWithFeedbackWhenImprovementNeeded() {
        AtomicInteger executions = new AtomicInteger();
        when(agentExecutor.execute(any())).thenAnswer(invocation -> {
            AgentRequest req = invocation.getArgument(0);
            int n = executions.incrementAndGet();
            if (n == 1) {
                return Mono.just(response("不完整的答案", null));
            }
            // 第二次应带上上次结果与改进建议
            assertThat(req.getPrompt()).contains("【上次执行结果】").contains("不完整的答案");
            assertThat(req.getPrompt()).contains("【改进建议】").contains("补充数据来源");
            assertThat(req.getPrompt()).contains("【存在的问题】").contains("答案缺少依据");
            return Mono.just(response("改进后的答案", null));
        });

        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            int round = executions.get();
            String json = round <= 1
                    ? """
                      {"qualityScore": 40, "needsImprovement": true,
                       "issues": ["答案缺少依据"], "suggestions": ["补充数据来源"],
                       "reasoning": "论证不充分"}"""
                    : """
                      {"qualityScore": 88, "needsImprovement": false,
                       "issues": [], "suggestions": [], "reasoning": "已改善"}""";
            return Mono.just(llm(json));
        });

        AgentResponse result = agent.executeWithReflection(request("问题")).block();

        assertThat(result).isNotNull();
        assertThat(result.getMessage().getContent()).isEqualTo("改进后的答案");
        verify(agentExecutor, times(2)).execute(any());
    }

    @Test
    @DisplayName("反思轮次达到上限后停止重试")
    void stopsAtMaxReflectionRounds() {
        when(agentExecutor.execute(any())).thenReturn(Mono.just(response("始终一般的答案", null)));
        // 每轮都判定需要改进
        when(providerRegistry.chat(any()))
                .thenReturn(
                        Mono.just(
                                llm(
                                        """
                {"qualityScore": 30, "needsImprovement": true,
                 "issues": ["仍然不完整"], "suggestions": ["再补充"], "reasoning": "持续不达标"}""")));

        AgentResponse result = agent.executeWithReflection(request("问题")).block();

        assertThat(result).isNotNull();
        assertThat(result.getMessage().getContent()).isEqualTo("始终一般的答案");

        // 初始 1 次 + 最多 2 轮反思重试 = 3 次
        verify(agentExecutor, times(3)).execute(any());
        assertThat(result.getMetadata().get("reflectionRounds")).isEqualTo(3);
    }

    @Test
    @DisplayName("评审模型不可用时视为可接受，不重试")
    void treatsResultAsAcceptableWhenReflectionFails() {
        when(agentExecutor.execute(any())).thenReturn(Mono.just(response("答案", null)));
        when(providerRegistry.chat(any())).thenReturn(Mono.error(new IllegalStateException("provider down")));

        AgentResponse result = agent.executeWithReflection(request("问题")).block();

        assertThat(result).isNotNull();
        assertThat(result.getMessage().getContent()).isEqualTo("答案");
        assertThat(result.getMetadata().get("reflection")).isInstanceOfSatisfying(Reflection.class, reflection -> {
            assertThat(reflection.getQualityScore()).isEqualTo(70);
            assertThat(reflection.isNeedsImprovement()).isFalse();
        });

        verify(agentExecutor, times(1)).execute(any());
    }

    @Test
    @DisplayName("简单对话响应没有元数据时不会抛空指针")
    void handlesResponseWithoutMetadata() {
        // executeSimpleChat 返回的响应 metadata 为 null
        when(agentExecutor.execute(any()))
                .thenReturn(Mono.just(AgentResponse.builder()
                        .agentId("a1")
                        .message(ChatMessage.builder()
                                .role("assistant")
                                .content("纯对话答案")
                                .build())
                        .completed(true)
                        .finishReason("completed")
                        .build()));
        when(providerRegistry.chat(any()))
                .thenReturn(
                        Mono.just(
                                llm(
                                        """
                {"qualityScore": 92, "needsImprovement": false, "issues": [], "suggestions": [],
                 "reasoning": "良好"}""")));

        AgentResponse result = agent.executeWithReflection(request("闲聊")).block();

        assertThat(result).isNotNull();
        assertThat(result.getMetadata()).containsKey("reflection");
        assertThat(result.getMetadata().get("reflectionRounds")).isEqualTo(1);
    }

    @Test
    @DisplayName("重试时保留原始用户与租户身份")
    void preservesIdentityAcrossReflectionRounds() {
        AtomicInteger executions = new AtomicInteger();
        when(agentExecutor.execute(any())).thenAnswer(invocation -> {
            AgentRequest req = invocation.getArgument(0);
            assertThat(req.getUserId()).isEqualTo("user-9");
            assertThat(req.getTenantId()).isEqualTo("tenant-9");
            int n = executions.incrementAndGet();
            return n == 1 ? Mono.just(response("first", null)) : Mono.just(response("second", null));
        });
        when(providerRegistry.chat(any()))
                .thenAnswer(
                        invocation -> Mono.just(
                                llm(
                                        executions.get() <= 1
                                                ? "{\"qualityScore\": 20,\"needsImprovement\":true,\"issues\":[],\"suggestions\":[],\"reasoning\":\"x\"}"
                                                : "{\"qualityScore\": 90,\"needsImprovement\":false,\"issues\":[],\"suggestions\":[],\"reasoning\":\"ok\"}")));

        AgentRequest request = AgentRequest.builder()
                .agentId("a1")
                .userId("user-9")
                .tenantId("tenant-9")
                .prompt("任务")
                .config(AgentRequest.AgentConfig.builder()
                        .maxIterations(5)
                        .maxToolCalls(10)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build())
                .build();

        agent.executeWithReflection(request).block();

        ArgumentCaptor<AgentRequest> captor = ArgumentCaptor.forClass(AgentRequest.class);
        verify(agentExecutor, times(2)).execute(captor.capture());
        assertThat(captor.getAllValues().get(1).getUserId()).isEqualTo("user-9");
    }

    private static AgentRequest request(String prompt) {
        return AgentRequest.builder()
                .agentId("a1")
                .prompt(prompt)
                .config(AgentRequest.AgentConfig.builder()
                        .maxIterations(5)
                        .maxToolCalls(10)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build())
                .build();
    }

    private static AgentResponse response(String content, java.util.Map<String, Object> metadata) {
        return AgentResponse.builder()
                .agentId("a1")
                .message(
                        ChatMessage.builder().role("assistant").content(content).build())
                .completed(true)
                .finishReason("completed")
                .metadata(metadata)
                .build();
    }

    private static ChatCompletionResponse llm(String content) {
        return ChatCompletionResponse.builder()
                .choices(List.of(ChatCompletionResponse.Choice.builder()
                        .index(0)
                        .message(ChatMessage.builder()
                                .role("assistant")
                                .content(content)
                                .build())
                        .finishReason("stop")
                        .build()))
                .build();
    }
}
