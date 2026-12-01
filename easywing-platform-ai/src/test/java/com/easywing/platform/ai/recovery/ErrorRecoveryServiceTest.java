package com.easywing.platform.ai.recovery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.agent.AgentExecutor;
import com.easywing.platform.ai.agent.AgentRequest;
import com.easywing.platform.ai.agent.AgentResponse;
import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.recovery.ErrorRecoveryService.MaxRetriesExceededException;
import com.easywing.platform.ai.recovery.ErrorRecoveryService.UnrecoverableErrorException;
import com.easywing.platform.ai.tool.ToolDefinition;
import com.easywing.platform.ai.tool.ToolExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;

/**
 * {@link ErrorRecoveryService} 测试
 * <p>
 * 覆盖失败响应（非异常）也能触发恢复、工具不可用时剔除并改用替代工具、
 * 超过最大重试、不可恢复错误、以及恢复轨迹写入元数据等路径。
 */
class ErrorRecoveryServiceTest {

    private AgentExecutor agentExecutor;
    private AiProviderRegistry providerRegistry;
    private ToolExecutor toolExecutor;
    private ErrorRecoveryService service;

    @BeforeEach
    void setUp() {
        agentExecutor = org.mockito.Mockito.mock(AgentExecutor.class);
        providerRegistry = org.mockito.Mockito.mock(AiProviderRegistry.class);
        toolExecutor = org.mockito.Mockito.mock(ToolExecutor.class);
        service = new ErrorRecoveryService(agentExecutor, providerRegistry, toolExecutor, new ObjectMapper());
    }

    @Test
    @DisplayName("首次即成功时不触发恢复")
    void noRecoveryWhenFirstAttemptSucceeds() {
        when(agentExecutor.execute(any())).thenReturn(success("答案"));

        AgentResponse response = service.executeWithRecovery(request("你好")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("答案");
        assertThat(response.getMetadata()).isNull();
        verify(agentExecutor, times(1)).execute(any());
    }

    @Test
    @DisplayName("失败响应（completed=false）同样触发诊断与重试")
    void failedResponseTriggersRecovery() {
        // 第一次返回失败响应（AgentExecutor 内部已把异常收敛为响应）
        when(agentExecutor.execute(any()))
                .thenReturn(failed("抱歉，执行过程中出现错误: 操作超时了"))
                .thenReturn(success("重试成功"));

        AgentResponse response = service.executeWithRecovery(request("查询")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("重试成功");
        verify(agentExecutor, times(2)).execute(any());

        // 恢复轨迹写入元数据
        assertThat(response.getMetadata()).containsKey("recoveryAttempts");
        assertThat(response.getMetadata().get("recoveredAfterAttempts")).isEqualTo(1);
    }

    @Test
    @DisplayName("工具不可用时剔除该工具并给出替代提示")
    void unavailableToolIsRemovedAndAlternativeOffered() {
        when(toolExecutor.getAvailableTools())
                .thenReturn(List.of(tool("calculator"), tool("http_request"), tool("time")));

        AtomicInteger calls = new AtomicInteger();
        when(agentExecutor.execute(any())).thenAnswer(invocation -> {
            AgentRequest req = invocation.getArgument(0);
            int n = calls.incrementAndGet();
            if (n == 1) {
                return failed("抱歉，执行过程中出现错误: 工具未找到: calculator");
            }
            // 第二次：验证白名单已剔除 calculator
            assertThat(req.getConfig().getTools()).containsExactly("http_request", "time");
            assertThat(req.getPrompt()).contains("calculator 当前不可用");
            return success("用替代工具完成");
        });

        AgentResponse response = service.executeWithRecovery(request("计算")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("用替代工具完成");
        verify(agentExecutor, times(2)).execute(any());
    }

    @Test
    @DisplayName("无替代工具时退回不使用工具的模式")
    void fallsBackToNoToolModeWhenNothingLeft() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("calculator")));

        when(agentExecutor.execute(any()))
                .thenReturn(failed("抱歉，执行过程中出现错误: 工具未找到: calculator"))
                .thenReturn(success("直接回答"));

        AgentResponse response = service.executeWithRecovery(request("计算")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("直接回答");

        ArgumentCaptor<AgentRequest> captor = ArgumentCaptor.forClass(AgentRequest.class);
        verify(agentExecutor, times(2)).execute(captor.capture());
        AgentRequest retried = captor.getAllValues().get(1);
        assertThat(retried.getConfig().getMaxToolCalls()).isZero();
        assertThat(retried.getPrompt()).contains("不要尝试调用任何工具");
    }

    @Test
    @DisplayName("超过最大重试次数时抛出 MaxRetriesExceededException")
    void stopsAfterMaxRetries() {
        // TIMEOUT 的 maxRetries 为 3
        when(agentExecutor.execute(any())).thenReturn(failed("抱歉，执行过程中出现错误: 请求超时 timeout"));

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> service.executeWithRecovery(request("慢查询")).block())
                .isInstanceOf(MaxRetriesExceededException.class);

        // 初始 1 次 + 3 次重试 = 4 次执行
        verify(agentExecutor, times(4)).execute(any());
    }

    @Test
    @DisplayName("未知且不可恢复的错误直接失败")
    void unrecoverableErrorFailsFast() {
        when(agentExecutor.execute(any())).thenReturn(failed("抱歉，执行过程中出现错误: 某种未知故障"));
        // LLM 分析返回不可恢复
        when(providerRegistry.chat(any()))
                .thenReturn(
                        Mono.just(llmDiagnosis("{\"errorType\":\"UNKNOWN\",\"severity\":\"HIGH\",\"recoverable\":false,"
                                + "\"rootCause\":\"未知故障\",\"suggestedFix\":\"人工介入\"}")));

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> service.executeWithRecovery(request("故障任务")).block())
                .isInstanceOf(UnrecoverableErrorException.class);

        verify(agentExecutor, times(1)).execute(any());
    }

    @Test
    @DisplayName("参数错误时把修复建议回灌进提示词")
    void parameterErrorCarriesFixGuidance() {
        when(agentExecutor.execute(any()))
                .thenReturn(failed("抱歉，执行过程中出现错误: 缺少必需参数 expression"))
                .thenReturn(success("补全参数后成功"));

        service.executeWithRecovery(request("计算")).block();

        ArgumentCaptor<AgentRequest> captor = ArgumentCaptor.forClass(AgentRequest.class);
        verify(agentExecutor, times(2)).execute(captor.capture());
        AgentRequest retried = captor.getAllValues().get(1);
        assertThat(retried.getPrompt()).contains("参数问题失败");
        assertThat(retried.getPrompt()).contains("修正参数格式和内容");
    }

    @Test
    @DisplayName("执行抛异常时同样进入恢复流程")
    void thrownErrorAlsoTriggersRecovery() {
        when(agentExecutor.execute(any()))
                .thenReturn(Mono.error(new IllegalStateException("工具未找到: legacy_tool")))
                .thenReturn(success("恢复后完成"));
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("a"), tool("legacy_tool")));

        AgentResponse response = service.executeWithRecovery(request("任务")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("恢复后完成");
        verify(agentExecutor, times(2)).execute(any());
    }

    @Test
    @DisplayName("恢复不污染调用方传入的配置实例")
    void originalConfigIsNotMutated() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(tool("bad"), tool("good")));
        when(agentExecutor.execute(any()))
                .thenReturn(failed("抱歉，执行过程中出现错误: 工具未找到: bad"))
                .thenReturn(success("ok"));

        AgentRequest request = request("任务");
        AgentRequest.AgentConfig config = AgentRequest.AgentConfig.builder()
                .maxIterations(5)
                .maxToolCalls(10)
                .model("gpt-4o")
                .temperature(0.7)
                .tools(List.of("bad", "good"))
                .build();
        request.setConfig(config);

        service.executeWithRecovery(request).block();

        // 调用方持有的白名单保持原样
        assertThat(config.getTools()).containsExactly("bad", "good");
    }

    private static AgentRequest request(String prompt) {
        return AgentRequest.builder()
                .agentId("test-agent")
                .prompt(prompt)
                .config(AgentRequest.AgentConfig.builder()
                        .maxIterations(5)
                        .maxToolCalls(10)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build())
                .build();
    }

    private static ToolDefinition tool(String name) {
        return ToolDefinition.builder().name(name).description(name).build();
    }

    private static Mono<AgentResponse> success(String content) {
        return Mono.just(AgentResponse.builder()
                .agentId("test-agent")
                .message(
                        ChatMessage.builder().role("assistant").content(content).build())
                .completed(true)
                .finishReason("completed")
                .build());
    }

    private static Mono<AgentResponse> failed(String reason) {
        return Mono.just(AgentResponse.builder()
                .agentId("test-agent")
                .message(ChatMessage.builder().role("assistant").content(reason).build())
                .completed(false)
                .finishReason(reason)
                .build());
    }

    private static ChatCompletionResponse llmDiagnosis(String jsonContent) {
        return ChatCompletionResponse.builder()
                .choices(List.of(ChatCompletionResponse.Choice.builder()
                        .index(0)
                        .message(ChatMessage.builder()
                                .role("assistant")
                                .content(jsonContent)
                                .build())
                        .finishReason("stop")
                        .build()))
                .build();
    }
}
