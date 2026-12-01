package com.easywing.platform.ai.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.agent.PlanningAgent.ExecutionPlan;
import com.easywing.platform.ai.agent.PlanningAgent.PlanStep;
import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.tool.ToolDefinition;
import com.easywing.platform.ai.tool.ToolExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

/**
 * {@link PlanningAgent} 测试
 * <p>
 * 覆盖「制定计划 → 逐步执行 → 汇总验证」三阶段：工具步骤直接调用工具并带出参数、
 * 普通步骤交给 Agent 执行、依赖未满足时跳过、以及工具参数缺失时按 schema 推断。
 */
class PlanningAgentTest {

    private AgentExecutor agentExecutor;
    private AiProviderRegistry providerRegistry;
    private ToolExecutor toolExecutor;
    private PlanningAgent agent;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        agentExecutor = org.mockito.Mockito.mock(AgentExecutor.class);
        providerRegistry = org.mockito.Mockito.mock(AiProviderRegistry.class);
        toolExecutor = org.mockito.Mockito.mock(ToolExecutor.class);
        objectMapper = new ObjectMapper();
        agent = new PlanningAgent(agentExecutor, providerRegistry, toolExecutor, objectMapper);
    }

    @Test
    @DisplayName("规划出的步骤按序执行并生成最终答案")
    void executesPlannedStepsInOrder() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());

        // 第一次 chat 返回计划，第二次返回最终答案
        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            String prompt = promptOf(invocation.getArgument(0));
            if (prompt.contains("制定详细的执行计划")) {
                return Mono.just(llm(PLAN_TWO_STEPS));
            }
            return Mono.just(llm("任务已完成：先算了 4，再查了时间"));
        });

        when(agentExecutor.execute(any()))
                .thenReturn(Mono.just(agentResponse("计算结果是 4")))
                .thenReturn(Mono.just(agentResponse("当前时间 2026-12-01")));

        AgentResponse response =
                agent.executeWithPlanning(request("先算 2+2 再查时间")).block();

        assertThat(response).isNotNull();
        assertThat(response.isCompleted()).isTrue();
        assertThat(response.getMessage().getContent()).contains("任务已完成");

        assertThat(response.getMetadata().get("mode")).isEqualTo("planning");
        ExecutionPlan plan = (ExecutionPlan) response.getMetadata().get("plan");
        assertThat(plan.getSteps()).hasSize(2);

        // 两个步骤各调用一次 Agent
        verify(agentExecutor, times(2)).execute(any());
    }

    @Test
    @DisplayName("工具步骤直接调用工具并透传规划给出的参数")
    void toolStepCallsToolWithPlannedArguments() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(calculatorTool()));
        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            String prompt = promptOf(invocation.getArgument(0));
            if (prompt.contains("制定详细的执行计划")) {
                return Mono.just(llm(PLAN_WITH_TOOL_ARGS));
            }
            return Mono.just(llm("最终答案：6"));
        });
        when(toolExecutor.executeTool(eq("calculator"), anyMap()))
                .thenReturn(Mono.just(Map.of("success", true, "result", 6)));

        AgentResponse response = agent.executeWithPlanning(request("计算 1+5")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("最终答案：6");

        @SuppressWarnings("unchecked")
        var captor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(toolExecutor).executeTool(eq("calculator"), captor.capture());
        assertThat(captor.getValue()).containsEntry("expression", "1+1+4");

        // 工具步骤不应再走 Agent 执行
        verify(agentExecutor, never()).execute(any());
    }

    @Test
    @DisplayName("工具步骤未给参数时按 schema 从步骤描述推断")
    void toolArgumentsAreInferredWhenMissing() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of(calculatorTool()));
        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            String prompt = promptOf(invocation.getArgument(0));
            if (prompt.contains("制定详细的执行计划")) {
                return Mono.just(llm(PLAN_WITH_TOOL_NO_ARGS));
            }
            return Mono.just(llm("完成"));
        });
        when(toolExecutor.executeTool(eq("calculator"), anyMap()))
                .thenReturn(Mono.just(Map.of("success", true, "result", 4)));

        agent.executeWithPlanning(request("计算平方和")).block();

        var captor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(toolExecutor).executeTool(eq("calculator"), captor.capture());
        // 描述被作为单参数工具的入参
        assertThat(captor.getValue()).containsEntry("expression", "计算 2+2 的结果");
    }

    @Test
    @DisplayName("依赖步骤失败时后续步骤标记为未成功")
    void skipsStepWhenDependencyFailed() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());
        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            String prompt = promptOf(invocation.getArgument(0));
            if (prompt.contains("制定详细的执行计划")) {
                return Mono.just(llm(PLAN_WITH_DEPENDENCY));
            }
            return Mono.just(llm("部分完成"));
        });

        // 步骤 1 失败（completed=false）
        when(agentExecutor.execute(any())).thenReturn(Mono.just(failedResponse("步骤 1 出错")));

        AgentResponse response = agent.executeWithPlanning(request("两步任务")).block();

        assertThat(response).isNotNull();

        @SuppressWarnings("unchecked")
        List<PlanningAgent.StepResult> results =
                (List<PlanningAgent.StepResult>) response.getMetadata().get("executionResults");
        assertThat(results).hasSize(2);
        assertThat(results.get(0).isSuccess()).isFalse();
        assertThat(results.get(1).isSuccess()).isFalse();
        assertThat(results.get(1).getError()).contains("依赖步骤 1 未成功");

        // 步骤 2 因依赖未满足被跳过，只执行了步骤 1
        verify(agentExecutor, times(1)).execute(any());
    }

    @Test
    @DisplayName("计划解析失败时回退为单步直接执行")
    void fallsBackToSingleStepPlanWhenPlanUnparseable() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());
        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            String prompt = promptOf(invocation.getArgument(0));
            if (prompt.contains("制定详细的执行计划")) {
                return Mono.just(llm("抱歉，我无法给出结构化计划"));
            }
            return Mono.just(llm("按回退计划完成"));
        });
        when(agentExecutor.execute(any())).thenReturn(Mono.just(agentResponse("直接执行成功")));

        AgentResponse response = agent.executeWithPlanning(request("模糊任务")).block();

        assertThat(response).isNotNull();
        assertThat(response.getMessage().getContent()).isEqualTo("按回退计划完成");

        ExecutionPlan plan = (ExecutionPlan) response.getMetadata().get("plan");
        assertThat(plan.getSteps())
                .singleElement()
                .extracting(PlanStep::getAction)
                .isEqualTo("execute");
    }

    @Test
    @DisplayName("步骤身份（用户/租户）随步骤请求透传")
    void propagatesIdentityToStepRequests() {
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());
        when(providerRegistry.chat(any())).thenAnswer(invocation -> {
            String prompt = promptOf(invocation.getArgument(0));
            if (prompt.contains("制定详细的执行计划")) {
                return Mono.just(llm(PLAN_TWO_STEPS));
            }
            return Mono.just(llm("done"));
        });
        when(agentExecutor.execute(any())).thenAnswer(invocation -> {
            AgentRequest stepRequest = invocation.getArgument(0);
            assertThat(stepRequest.getUserId()).isEqualTo("user-1");
            assertThat(stepRequest.getTenantId()).isEqualTo("tenant-1");
            return Mono.just(agentResponse("ok"));
        });

        AgentRequest request = AgentRequest.builder()
                .agentId("a1")
                .userId("user-1")
                .tenantId("tenant-1")
                .prompt("任务")
                .config(AgentRequest.AgentConfig.builder()
                        .maxIterations(5)
                        .maxToolCalls(10)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build())
                .build();

        agent.executeWithPlanning(request).block();

        verify(agentExecutor, times(2)).execute(any());
    }

    // ========== 测试数据 ==========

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

    private static final String PLAN_TWO_STEPS =
            """
            ```json
            {
              "goal": "先算数再查时间",
              "steps": [
                {"stepNumber": 1, "description": "计算 2+2", "action": "calculate"},
                {"stepNumber": 2, "description": "查询当前时间", "action": "time"}
              ],
              "estimatedTime": 10,
              "complexity": "simple"
            }
            ```""";

    private static final String PLAN_WITH_TOOL_ARGS =
            """
            ```json
            {
              "goal": "计算 1+1+4",
              "steps": [
                {"stepNumber": 1, "description": "调用计算器", "action": "calculate",
                 "tool": "calculator", "toolArguments": {"expression": "1+1+4"}}
              ],
              "estimatedTime": 5,
              "complexity": "simple"
            }
            ```""";

    private static final String PLAN_WITH_TOOL_NO_ARGS =
            """
            ```json
            {
              "goal": "计算 2+2",
              "steps": [
                {"stepNumber": 1, "description": "计算 2+2 的结果", "action": "calculate",
                 "tool": "calculator"}
              ],
              "estimatedTime": 5,
              "complexity": "simple"
            }
            ```""";

    private static final String PLAN_WITH_DEPENDENCY =
            """
            ```json
            {
              "goal": "两步任务",
              "steps": [
                {"stepNumber": 1, "description": "第一步", "action": "a"},
                {"stepNumber": 2, "description": "第二步", "action": "b", "dependencies": [1]}
              ],
              "estimatedTime": 10,
              "complexity": "simple"
            }
            ```""";

    private static ToolDefinition calculatorTool() {
        return ToolDefinition.builder()
                .name("calculator")
                .description("执行数学计算")
                .parametersSchema(objectSchema("expression"))
                .build();
    }

    private static com.fasterxml.jackson.databind.JsonNode objectSchema(String requiredProperty) {
        ObjectMapper mapper = new ObjectMapper();
        com.fasterxml.jackson.databind.node.ObjectNode schema = mapper.createObjectNode();
        schema.put("type", "object");
        schema.putObject("properties").putObject(requiredProperty).put("type", "string");
        schema.putArray("required").add(requiredProperty);
        return schema;
    }

    private static String promptOf(com.easywing.platform.ai.model.ChatCompletionRequest request) {
        return request.getMessages().get(request.getMessages().size() - 1).getContent();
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

    private static AgentResponse agentResponse(String content) {
        return AgentResponse.builder()
                .agentId("a1")
                .message(
                        ChatMessage.builder().role("assistant").content(content).build())
                .completed(true)
                .finishReason("completed")
                .build();
    }

    private static AgentResponse failedResponse(String content) {
        return AgentResponse.builder()
                .agentId("a1")
                .message(
                        ChatMessage.builder().role("assistant").content(content).build())
                .completed(false)
                .finishReason("error: " + content)
                .build();
    }
}
