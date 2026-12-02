package com.easywing.platform.ai.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.model.ChatCompletionRequest;
import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.model.OpenAiToolCall;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.tool.ParallelToolExecutor;
import com.easywing.platform.ai.tool.ToolDefinition;
import com.easywing.platform.ai.tool.ToolExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;

/**
 * {@link FunctionCallingAgent} 测试
 * <p>
 * 覆盖多轮工具调用循环：模型请求 {@code tool_calls} → 并行执行 → 结果按 call_id 回填 → 继续推理；
 * 以及无工具调用时的单轮直出、并行多工具、工具透传等路径。
 */
class FunctionCallingAgentTest {

    private AiProviderRegistry providerRegistry;
    private ToolExecutor toolExecutor;
    private FunctionCallingAgent agent;

    @BeforeEach
    void setUp() {
        providerRegistry = org.mockito.Mockito.mock(AiProviderRegistry.class);
        toolExecutor = org.mockito.Mockito.mock(ToolExecutor.class);
        ObjectMapper objectMapper = new ObjectMapper();
        agent = new FunctionCallingAgent(
                providerRegistry, toolExecutor, new ParallelToolExecutor(toolExecutor), objectMapper);
    }

    @Test
    @DisplayName("模型请求工具时执行多轮循环并返回最终答案")
    void executesToolCallLoopUntilFinalAnswer() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "执行数学计算")));

        ChatMessage toolCallMessage = ChatMessage.builder()
                .role("assistant")
                .content("")
                .toolCalls(List.of(OpenAiToolCall.builder()
                        .id("call_1")
                        .type("function")
                        .function(OpenAiToolCall.FunctionCall.builder()
                                .name("calculator")
                                .arguments("{\"expression\":\"2+2\"}")
                                .build())
                        .build()))
                .build();

        when(providerRegistry.chat(any(ChatCompletionRequest.class)))
                .thenReturn(response(toolCallMessage), response(assistant("计算结果是 4")));

        when(toolExecutor.executeTool(eq("calculator"), anyMap(), any())).thenReturn(Mono.just(successResult("4")));

        AgentRequest request = AgentRequest.builder()
                .agentId("test-agent")
                .prompt("计算 2+2")
                .config(AgentRequest.AgentConfig.builder()
                        .maxIterations(5)
                        .maxToolCalls(10)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build())
                .build();

        AgentResponse result = agent.execute(request).block();

        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isTrue();
        assertThat(result.getMessage().getContent()).isEqualTo("计算结果是 4");

        // 消息序列：user → assistant(tool_calls) → tool → assistant(final)
        assertThat(result.getMessages())
                .extracting(ChatMessage::getRole)
                .containsExactly("user", "assistant", "tool", "assistant");
        assertThat(result.getMessages().get(2).getToolCallId()).isEqualTo("call_1");
        assertThat(result.getMessages().get(2).getContent()).contains("4");

        // 两轮迭代：第一轮工具调用，第二轮最终答案
        assertThat(result.getMetadata().get("mode")).isEqualTo("function_calling");
        assertThat(result.getMetadata().get("iterationCount")).isEqualTo(2);

        verify(toolExecutor, times(1)).executeTool(eq("calculator"), anyMap(), any());
        verify(providerRegistry, times(2)).chat(any(ChatCompletionRequest.class));
    }

    @Test
    @DisplayName("工具与选择策略随请求透传给模型")
    void passesToolsAndToolChoiceToProvider() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "执行数学计算")));
        when(providerRegistry.chat(any(ChatCompletionRequest.class))).thenReturn(response(assistant("无需工具")));

        agent.execute(AgentRequest.builder()
                        .prompt("你好")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(3)
                                .maxToolCalls(5)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .build())
                        .build())
                .block();

        ArgumentCaptor<ChatCompletionRequest> captor = ArgumentCaptor.forClass(ChatCompletionRequest.class);
        verify(providerRegistry).chat(captor.capture());

        ChatCompletionRequest sent = captor.getValue();
        assertThat(sent.getTools()).hasSize(1);
        assertThat(sent.getTools().get(0).getFunction().getName()).isEqualTo("calculator");
        assertThat(sent.getToolChoice()).isEqualTo("auto");
    }

    @Test
    @DisplayName("并行执行同一轮的多个工具调用")
    void executesParallelToolCallsInOneRound() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "计算"), tool("time", "时间")));

        ChatMessage twoCalls = ChatMessage.builder()
                .role("assistant")
                .toolCalls(List.of(
                        toolCall("call_a", "calculator", "{\"expression\":\"1+1\"}"), toolCall("call_b", "time", "{}")))
                .build();

        when(providerRegistry.chat(any(ChatCompletionRequest.class)))
                .thenReturn(response(twoCalls), response(assistant("已完成两项查询")));
        when(toolExecutor.executeTool(eq("calculator"), anyMap(), any())).thenReturn(Mono.just(successResult("2")));
        when(toolExecutor.executeTool(eq("time"), anyMap(), any())).thenReturn(Mono.just(successResult("2026-11-30")));

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("查一下 1+1 和现在的时间")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(5)
                                .maxToolCalls(10)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .build())
                        .build())
                .block();

        assertThat(result).isNotNull();
        assertThat(result.getMessage().getContent()).isEqualTo("已完成两项查询");

        List<ChatMessage> toolMessages = result.getMessages().stream()
                .filter(m -> "tool".equals(m.getRole()))
                .toList();
        assertThat(toolMessages).hasSize(2);
        assertThat(toolMessages).extracting(ChatMessage::getToolCallId).containsExactly("call_a", "call_b");
    }

    @Test
    @DisplayName("白名单过滤后仅暴露允许的工具")
    void filtersToolsByAllowedWhitelist() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "计算"), tool("http", "请求")));
        when(providerRegistry.chat(any(ChatCompletionRequest.class))).thenReturn(response(assistant("ok")));

        agent.execute(AgentRequest.builder()
                        .prompt("只算数")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(3)
                                .maxToolCalls(5)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .tools(List.of("calculator"))
                                .build())
                        .build())
                .block();

        ArgumentCaptor<ChatCompletionRequest> captor = ArgumentCaptor.forClass(ChatCompletionRequest.class);
        verify(providerRegistry).chat(captor.capture());

        assertThat(captor.getValue().getTools())
                .singleElement()
                .extracting(t -> t.getFunction().getName())
                .isEqualTo("calculator");
    }

    @Test
    @DisplayName("模型伪造白名单外工具时执行阶段仍传递白名单并拒绝")
    void rejectsToolCallOutsideWhitelistAtExecution() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "计算")));
        ChatMessage forged = ChatMessage.builder()
                .role("assistant")
                .toolCalls(List.of(toolCall("call_forbidden", "http_request", "{}")))
                .build();
        when(providerRegistry.chat(any(ChatCompletionRequest.class)))
                .thenReturn(response(forged), response(assistant("已拒绝")));
        when(toolExecutor.executeTool(eq("http_request"), anyMap(), any()))
                .thenReturn(Mono.just(Map.of("success", false, "error", "工具不在当前 Agent 的允许列表中")));

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("调用禁止工具")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(3)
                                .maxToolCalls(5)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .tools(List.of("calculator"))
                                .build())
                        .build())
                .block();

        assertThat(result).isNotNull();
        verify(toolExecutor).executeTool(eq("http_request"), anyMap(), eq(List.of("calculator")));
        assertThat(result.getMessages()).anySatisfy(message -> {
            if ("tool".equals(message.getRole())) {
                assertThat(message.getContent()).contains("Error:");
            }
        });
    }

    @Test
    @DisplayName("达到最大迭代次数时停止循环")
    void stopsAtMaxIterations() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "计算")));

        ChatMessage toolCallMessage = ChatMessage.builder()
                .role("assistant")
                .toolCalls(List.of(toolCall("call_x", "calculator", "{}")))
                .build();

        // 模型每轮都请求工具：应在 maxIterations 处停止而非无限循环
        when(providerRegistry.chat(any(ChatCompletionRequest.class))).thenReturn(response(toolCallMessage));
        when(toolExecutor.executeTool(eq("calculator"), anyMap(), any())).thenReturn(Mono.just(successResult("1")));

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("循环调用")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(2)
                                .maxToolCalls(20)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .build())
                        .build())
                .block();

        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getFinishReason()).isEqualTo("max_iterations");
        verify(providerRegistry, times(2)).chat(any(ChatCompletionRequest.class));
    }

    @Test
    @DisplayName("工具调用上限按实际调用数统计，不按迭代数统计")
    void countsActualToolCallsAgainstLimit() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "计算")));
        ChatMessage twoCalls = ChatMessage.builder()
                .role("assistant")
                .toolCalls(List.of(toolCall("call_a", "calculator", "{}"), toolCall("call_b", "calculator", "{}")))
                .build();
        when(providerRegistry.chat(any(ChatCompletionRequest.class)))
                .thenReturn(response(twoCalls), response(assistant("不应到达")));
        when(toolExecutor.executeTool(eq("calculator"), anyMap(), any())).thenReturn(Mono.just(successResult("1")));

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("并行调用")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(5)
                                .maxToolCalls(1)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .build())
                        .build())
                .block();

        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getFinishReason()).isEqualTo("max_tool_calls");
        verify(providerRegistry, times(1)).chat(any(ChatCompletionRequest.class));
        verify(toolExecutor, times(0)).executeTool(any(), anyMap(), any());
    }

    @Test
    @DisplayName("单轮工具调用数超过上限时拒绝整批执行")
    void rejectsOversizedToolCallBatch() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator", "计算")));
        List<OpenAiToolCall> calls = new java.util.ArrayList<>();
        for (int i = 0; i < AgentExecutionTracker.MAX_TOOL_CALLS_PER_ROUND + 1; i++) {
            calls.add(toolCall("call_" + i, "calculator", "{}"));
        }
        ChatMessage tooMany =
                ChatMessage.builder().role("assistant").toolCalls(calls).build();
        when(providerRegistry.chat(any(ChatCompletionRequest.class))).thenReturn(response(tooMany));

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("大量调用")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(5)
                                .maxToolCalls(100)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .build())
                        .build())
                .block();

        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getFinishReason()).isEqualTo("tool_calls_per_round");
        verify(toolExecutor, times(0)).executeTool(any(), anyMap(), any());
    }

    @Test
    @DisplayName("整体超时返回失败状态而不是成功")
    void timeoutMarksExecutionAsIncomplete() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());
        when(providerRegistry.chat(any(ChatCompletionRequest.class))).thenReturn(Mono.never());

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("慢请求")
                        .config(AgentRequest.AgentConfig.builder()
                                .maxIterations(5)
                                .maxToolCalls(10)
                                .timeoutMs(50)
                                .model("gpt-4o")
                                .temperature(0.7)
                                .build())
                        .build())
                .block(Duration.ofSeconds(2));

        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getFinishReason()).isEqualTo("timeout");
    }

    @Test
    @DisplayName("仅配置模型时使用默认迭代与工具限额")
    void partialConfigUsesDefaultLimits() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());
        when(providerRegistry.chat(any(ChatCompletionRequest.class))).thenReturn(response(assistant("ok")));

        AgentResponse result = agent.execute(AgentRequest.builder()
                        .prompt("你好")
                        .config(AgentRequest.AgentConfig.builder()
                                .model("gpt-4o")
                                .build())
                        .build())
                .block();

        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isTrue();
        assertThat(result.getMessage().getContent()).isEqualTo("ok");
    }

    private static ToolDefinition tool(String name, String description) {
        return ToolDefinition.builder().name(name).description(description).build();
    }

    private static OpenAiToolCall toolCall(String id, String name, String arguments) {
        return OpenAiToolCall.builder()
                .id(id)
                .type("function")
                .function(OpenAiToolCall.FunctionCall.builder()
                        .name(name)
                        .arguments(arguments)
                        .build())
                .build();
    }

    private static ChatMessage assistant(String content) {
        return ChatMessage.builder().role("assistant").content(content).build();
    }

    private static Mono<ChatCompletionResponse> response(ChatMessage message) {
        return Mono.just(ChatCompletionResponse.builder()
                .id("resp-1")
                .object("chat.completion")
                .choices(List.of(ChatCompletionResponse.Choice.builder()
                        .index(0)
                        .message(message)
                        .finishReason(message.getToolCalls() == null ? "stop" : "tool_calls")
                        .build()))
                .build());
    }

    private static Map<String, Object> successResult(Object value) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("result", value);
        return result;
    }
}
