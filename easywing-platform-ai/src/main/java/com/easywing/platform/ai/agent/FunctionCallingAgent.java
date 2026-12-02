package com.easywing.platform.ai.agent;

import com.easywing.platform.ai.model.ChatCompletionRequest;
import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.model.OpenAiTool;
import com.easywing.platform.ai.model.OpenAiToolCall;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.tool.ParallelToolExecutor;
import com.easywing.platform.ai.tool.ToolDefinition;
import com.easywing.platform.ai.tool.ToolExecutor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Function Calling Agent - 使用 OpenAI Tools API 完成「模型请求工具 → 并行执行 → 结果回填 → 继续推理」的多轮循环。
 * <p>
 * 相比 ReAct 模式，工具调用由模型以结构化 {@code tool_calls} 返回，解析更可靠、轮次更省。
 * 单轮可能包含多个并行工具调用；当模型不再请求工具时，其回复即为最终答案。
 */
@Slf4j
@Component
public class FunctionCallingAgent {

    private final AiProviderRegistry providerRegistry;
    private final ToolExecutor toolExecutor;
    private final ParallelToolExecutor parallelToolExecutor;
    private final ObjectMapper objectMapper;

    public FunctionCallingAgent(
            AiProviderRegistry providerRegistry,
            ToolExecutor toolExecutor,
            ParallelToolExecutor parallelToolExecutor,
            ObjectMapper objectMapper) {
        this.providerRegistry = providerRegistry;
        this.toolExecutor = toolExecutor;
        this.parallelToolExecutor = parallelToolExecutor;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行 Function Calling Agent。
     */
    public Mono<AgentResponse> execute(AgentRequest request) {
        String sessionId = request.getSessionId() != null
                ? request.getSessionId()
                : UUID.randomUUID().toString();

        AgentRequest.AgentConfig config = request.getConfig() != null
                ? request.getConfig()
                : AgentRequest.AgentConfig.builder()
                        .maxIterations(10)
                        .maxToolCalls(20)
                        .timeoutMs(60000)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build();

        List<AgentIteration> iterations = new ArrayList<>();
        List<ChatMessage> messages = new ArrayList<>(request.getMessages() != null ? request.getMessages() : List.of());

        // 添加用户消息
        if (request.getPrompt() != null) {
            messages.add(ChatMessage.builder()
                    .role("user")
                    .content(request.getPrompt())
                    .build());
        }

        long startTime = System.currentTimeMillis();
        AgentExecutionTracker tracker = new AgentExecutionTracker(config);

        Mono<List<ChatMessage>> execution = executeFunctionCallingLoop(messages, config, iterations, 0, tracker);
        if (config.getTimeoutMs() > 0) {
            execution = execution.timeout(Duration.ofMillis(config.getTimeoutMs()));
        }

        return execution
                .map(finalMessages -> {
                    long totalTime = System.currentTimeMillis() - startTime;

                    ChatMessage lastMessage = finalMessages.stream()
                            .filter(m -> "assistant".equals(m.getRole()))
                            .reduce((first, second) -> second)
                            .orElse(ChatMessage.builder()
                                    .role("assistant")
                                    .content("执行完成")
                                    .build());
                    if (tracker.hasLimit()) {
                        lastMessage = ChatMessage.builder()
                                .role("assistant")
                                .content(tracker.limitMessage())
                                .build();
                        finalMessages.add(lastMessage);
                    }

                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("iterations", iterations);
                    metadata.put("iterationCount", iterations.size());
                    metadata.put("toolCallCount", tracker.toolCallCount());
                    metadata.put("totalExecutionTime", totalTime);
                    metadata.put("mode", "function_calling");

                    return AgentResponse.builder()
                            .id(UUID.randomUUID().toString())
                            .agentId(request.getAgentId())
                            .sessionId(sessionId)
                            .message(lastMessage)
                            .messages(finalMessages)
                            .completed(!tracker.hasLimit())
                            .finishReason(tracker.hasLimit() ? tracker.limitReason() : "completed")
                            .metadata(metadata)
                            .build();
                })
                .onErrorResume(TimeoutException.class, e -> {
                    log.warn("Function calling agent execution timed out after {}ms", config.getTimeoutMs());
                    return Mono.just(AgentResponse.builder()
                            .agentId(request.getAgentId())
                            .sessionId(sessionId)
                            .message(ChatMessage.builder()
                                    .role("assistant")
                                    .content("执行超时，任务未完成。")
                                    .build())
                            .completed(false)
                            .finishReason("timeout")
                            .build());
                })
                .onErrorResume(e -> {
                    log.error("Function calling agent execution failed", e);
                    return Mono.just(AgentResponse.builder()
                            .agentId(request.getAgentId())
                            .sessionId(sessionId)
                            .message(ChatMessage.builder()
                                    .role("assistant")
                                    .content("抱歉，执行过程中出现错误: " + e.getMessage())
                                    .build())
                            .completed(false)
                            .finishReason("error: " + e.getMessage())
                            .build());
                });
    }

    /**
     * Function Calling 循环执行：每轮调用模型，若返回 {@code tool_calls} 则并行执行工具并回填结果后继续，
     * 否则视为模型已给出最终答案并结束循环。
     */
    private Mono<List<ChatMessage>> executeFunctionCallingLoop(
            List<ChatMessage> messages,
            AgentRequest.AgentConfig config,
            List<AgentIteration> iterations,
            int currentIteration,
            AgentExecutionTracker tracker) {

        if (!tracker.canContinue(currentIteration)) {
            log.warn("Agent execution limit reached: {}", tracker.limitReason());
            return Mono.just(messages);
        }

        // 转换工具为 OpenAI Tools 格式（按当前 Agent 白名单过滤）
        List<ToolDefinition> tools = ToolExecutor.filterByAllowed(toolExecutor.getAvailableTools(), config.getTools());
        List<OpenAiTool> openAiTools = convertToOpenAiTools(tools);

        ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                .model(config.getModel())
                .messages(messages)
                .temperature(config.getTemperature())
                .tools(openAiTools)
                .toolChoice("auto") // 自动决定是否调用工具
                .userId(config.getUserId())
                .tenantId(config.getTenantId())
                .build();

        long iterationStartTime = System.currentTimeMillis();

        return providerRegistry.chat(completionRequest).flatMap(response -> {
            long iterationTime = System.currentTimeMillis() - iterationStartTime;

            ChatMessage assistantMessage = extractMessage(response);
            if (assistantMessage == null) {
                return Mono.just(messages);
            }

            messages.add(assistantMessage);

            // 模型未请求工具：本轮回复即最终答案
            List<OpenAiToolCall> toolCalls = assistantMessage.getToolCalls();
            if (toolCalls == null || toolCalls.isEmpty()) {
                AgentIteration iteration = AgentIteration.builder()
                        .iterationNumber(currentIteration)
                        .executionTimeMs(iterationTime)
                        .finalAnswer(true)
                        .answer(assistantMessage.getContent())
                        .build();
                iterations.add(iteration);

                return Mono.just(messages);
            }

            log.info("LLM requested {} tool calls", toolCalls.size());
            if (!tracker.allowToolCalls(toolCalls.size())) {
                iterations.add(AgentIteration.builder()
                        .iterationNumber(currentIteration)
                        .executionTimeMs(iterationTime)
                        .error(tracker.limitMessage())
                        .finalAnswer(false)
                        .build());
                return Mono.just(messages);
            }

            // 转换为并行工具调用格式
            List<ParallelToolExecutor.ToolCall> parallelCalls = toolCalls.stream()
                    .map(tc -> ParallelToolExecutor.ToolCall.builder()
                            .callId(tc.getId())
                            .toolName(tc.getFunction().getName())
                            .arguments(parseArguments(tc.getFunction().getArguments()))
                            .build())
                    .collect(Collectors.toList());

            // 并行执行所有工具
            return parallelToolExecutor
                    .executeParallel(parallelCalls, config.getTools())
                    .flatMap(results -> {
                        tracker.recordToolCalls(parallelCalls.size());
                        // 将工具执行结果按 call_id 回填为 tool 角色消息，供模型下一轮消费
                        for (ParallelToolExecutor.ToolExecutionResult result : results) {
                            ChatMessage toolMessage = ChatMessage.builder()
                                    .role("tool")
                                    .toolCallId(result.getCallId())
                                    .name(result.getToolName())
                                    .content(formatToolResult(result))
                                    .build();
                            messages.add(toolMessage);
                        }

                        // 记录本轮迭代
                        AgentIteration iteration = AgentIteration.builder()
                                .iterationNumber(currentIteration)
                                .executionTimeMs(iterationTime)
                                .action("parallel_tool_calls")
                                .finalAnswer(false)
                                .build();
                        iterations.add(iteration);

                        // 继续下一轮
                        return executeFunctionCallingLoop(messages, config, iterations, currentIteration + 1, tracker);
                    });
        });
    }

    /**
     * 转换工具为 OpenAI Tools 格式。
     */
    private List<OpenAiTool> convertToOpenAiTools(List<ToolDefinition> tools) {
        return tools.stream()
                .map(tool -> OpenAiTool.builder()
                        .type("function")
                        .function(OpenAiTool.FunctionDefinition.builder()
                                .name(tool.getName())
                                .description(tool.getDescription())
                                .parameters(
                                        tool.getParametersSchema() != null
                                                ? tool.getParametersSchema()
                                                : createDefaultParameters())
                                .build())
                        .build())
                .collect(Collectors.toList());
    }

    private Map<String, Object> createDefaultParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("type", "object");
        params.put("properties", new HashMap<>());
        return params;
    }

    /**
     * 解析模型给出的工具参数（JSON 字符串）。解析失败时返回空参数，由工具自身的校验兜底。
     */
    private Map<String, Object> parseArguments(String argumentsJson) {
        if (argumentsJson == null || argumentsJson.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(argumentsJson, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Failed to parse tool arguments: {}", argumentsJson, e);
            return Map.of();
        }
    }

    /**
     * 格式化工具结果为字符串。
     */
    private String formatToolResult(ParallelToolExecutor.ToolExecutionResult result) {
        if (!result.isSuccess()) {
            return String.format("Error: %s", result.getError());
        }
        try {
            return objectMapper.writeValueAsString(result.getResult());
        } catch (Exception e) {
            return String.valueOf(result.getResult());
        }
    }

    private ChatMessage extractMessage(ChatCompletionResponse response) {
        if (response.getChoices() != null && !response.getChoices().isEmpty()) {
            return response.getChoices().get(0).getMessage();
        }
        return null;
    }
}
