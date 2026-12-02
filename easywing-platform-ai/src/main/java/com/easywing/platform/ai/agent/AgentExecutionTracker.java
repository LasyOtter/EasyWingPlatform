package com.easywing.platform.ai.agent;

/** 跟踪单次 Agent 执行的迭代与工具调用限额。 */
final class AgentExecutionTracker {

    /** 单轮允许模型请求的最大工具数，防止一次响应耗尽资源。 */
    static final int MAX_TOOL_CALLS_PER_ROUND = 20;

    private final AgentRequest.AgentConfig config;
    private int toolCallCount;
    private String limitReason;

    AgentExecutionTracker(AgentRequest.AgentConfig config) {
        this.config = config;
    }

    /** 是否还能发起下一轮模型调用。 */
    boolean canContinue(int currentIteration) {
        if (currentIteration >= config.getMaxIterations()) {
            limitReason = "max_iterations";
            return false;
        }
        return true;
    }

    /** 在执行整批工具调用前校验总调用量与单轮调用量。 */
    boolean allowToolCalls(int requested) {
        if (requested <= 0) {
            return true;
        }
        if (requested > MAX_TOOL_CALLS_PER_ROUND) {
            limitReason = "tool_calls_per_round";
            return false;
        }
        if (requested > config.getMaxToolCalls() - toolCallCount) {
            limitReason = "max_tool_calls";
            return false;
        }
        return true;
    }

    void recordToolCalls(int count) {
        toolCallCount += Math.max(0, count);
    }

    int toolCallCount() {
        return toolCallCount;
    }

    boolean hasLimit() {
        return limitReason != null;
    }

    String limitReason() {
        return limitReason;
    }

    String limitMessage() {
        return switch (limitReason) {
            case "max_iterations" -> "已达到最大迭代次数限制，无法完成任务。";
            case "max_tool_calls" -> "已达到最大工具调用次数限制，无法完成任务。";
            case "tool_calls_per_round" -> "单轮工具调用数量超过限制，已拒绝执行该批调用。";
            default -> "执行已达到配置上限。";
        };
    }
}
