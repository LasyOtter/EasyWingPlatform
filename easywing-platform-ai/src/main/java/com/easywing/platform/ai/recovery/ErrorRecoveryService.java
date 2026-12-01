package com.easywing.platform.ai.recovery;

import com.easywing.platform.ai.agent.AgentExecutor;
import com.easywing.platform.ai.agent.AgentRequest;
import com.easywing.platform.ai.agent.AgentResponse;
import com.easywing.platform.ai.model.ChatCompletionRequest;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.tool.ToolDefinition;
import com.easywing.platform.ai.tool.ToolExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * 智能错误恢复服务 - 自动诊断和恢复错误
 * <p>
 * 既处理 {@link AgentExecutor} 抛出的异常，也处理其内部已收敛为
 * {@code completed=false} 的失败响应（两种 Agent 实现都通过 {@code onErrorResume}
 * 把异常转成响应，若只监听异常则本服务永远不会触发）。
 */
@Slf4j
@Service
public class ErrorRecoveryService {

    private final AgentExecutor agentExecutor;
    private final AiProviderRegistry providerRegistry;
    private final ToolExecutor toolExecutor;
    private final ObjectMapper objectMapper;
    private final Map<String, ErrorPattern> knownErrors = new HashMap<>();

    /**
     * {@code ToolExecutor} 未找到工具时的错误文案前缀。
     * 只捕获合法的标识符字符，避免把紧随其后的标点（如根因摘要里的中文括号）当成工具名的一部分。
     */
    private static final Pattern MISSING_TOOL_PATTERN = Pattern.compile("工具未找到:\\s*([A-Za-z0-9_\\-\\.]+)");

    /** 总重试上限：各错误类型有自己的 maxRetries，这里兜底防止交替出现不同错误时无限重试。 */
    private static final int MAX_TOTAL_ATTEMPTS = 8;

    public ErrorRecoveryService(
            AgentExecutor agentExecutor,
            AiProviderRegistry providerRegistry,
            ToolExecutor toolExecutor,
            ObjectMapper objectMapper) {
        this.agentExecutor = agentExecutor;
        this.providerRegistry = providerRegistry;
        this.toolExecutor = toolExecutor;
        this.objectMapper = objectMapper;
        initializeErrorPatterns();
    }

    /**
     * 初始化已知错误模式
     */
    private void initializeErrorPatterns() {
        // 参数错误
        knownErrors.put(
                "PARAMETER_ERROR",
                ErrorPattern.builder()
                        .type("PARAMETER_ERROR")
                        .keywords(List.of("参数", "缺少", "无效", "parameter", "invalid"))
                        .severity(ErrorSeverity.MEDIUM)
                        .recoveryStrategy(RecoveryStrategy.FIX_PARAMETERS)
                        .maxRetries(2)
                        .build());

        // 工具不可用
        knownErrors.put(
                "TOOL_UNAVAILABLE",
                ErrorPattern.builder()
                        .type("TOOL_UNAVAILABLE")
                        .keywords(List.of("工具未找到", "tool not found", "不可用"))
                        .severity(ErrorSeverity.HIGH)
                        .recoveryStrategy(RecoveryStrategy.USE_ALTERNATIVE)
                        .maxRetries(1)
                        .build());

        // 超时错误
        knownErrors.put(
                "TIMEOUT",
                ErrorPattern.builder()
                        .type("TIMEOUT")
                        .keywords(List.of("超时", "timeout", "time out"))
                        .severity(ErrorSeverity.HIGH)
                        .recoveryStrategy(RecoveryStrategy.RETRY_WITH_BACKOFF)
                        .maxRetries(3)
                        .build());

        // API 限流
        knownErrors.put(
                "RATE_LIMIT",
                ErrorPattern.builder()
                        .type("RATE_LIMIT")
                        .keywords(List.of("限流", "rate limit", "too many requests"))
                        .severity(ErrorSeverity.HIGH)
                        .recoveryStrategy(RecoveryStrategy.EXPONENTIAL_BACKOFF)
                        .maxRetries(5)
                        .build());

        // 解析错误
        knownErrors.put(
                "PARSE_ERROR",
                ErrorPattern.builder()
                        .type("PARSE_ERROR")
                        .keywords(List.of("解析", "parse", "format", "json"))
                        .severity(ErrorSeverity.MEDIUM)
                        .recoveryStrategy(RecoveryStrategy.SIMPLIFY_OUTPUT)
                        .maxRetries(2)
                        .build());
    }

    /**
     * 带错误恢复的执行
     */
    public Mono<AgentResponse> executeWithRecovery(AgentRequest request) {
        return executeWithRecovery(request, 0, new ArrayList<>());
    }

    /**
     * 递归错误恢复执行
     */
    private Mono<AgentResponse> executeWithRecovery(
            AgentRequest request, int attemptNumber, List<RecoveryAttempt> attempts) {

        log.info("Executing with recovery, attempt: {}", attemptNumber + 1);

        return agentExecutor
                .execute(request)
                .flatMap(response -> {
                    // AgentExecutor 会把异常收敛为 completed=false 的响应，这里同样视为需要恢复
                    if (response.isCompleted() || response.getFinishReason() == null) {
                        recordRecoveryMetadata(response, attempts, attemptNumber);
                        return Mono.just(response);
                    }
                    return handleFailure(
                                    request,
                                    response.getFinishReason(),
                                    response.getFinishReason(),
                                    attemptNumber,
                                    attempts)
                            .flatMap(recovered -> executeWithRecovery(recovered, attemptNumber + 1, attempts));
                })
                .onErrorResume(error -> {
                    // 已诊断并判定无法恢复的错误直接透传，避免重复分析
                    if (error instanceof MaxRetriesExceededException || error instanceof UnrecoverableErrorException) {
                        return Mono.error(error);
                    }
                    return handleFailure(
                                    request,
                                    error.getMessage(),
                                    error.getClass().getSimpleName(),
                                    attemptNumber,
                                    attempts)
                            .flatMap(recovered -> executeWithRecovery(recovered, attemptNumber + 1, attempts));
                });
    }

    /**
     * 诊断一次失败并应用恢复策略；无法恢复时返回错误信号。
     */
    private Mono<AgentRequest> handleFailure(
            AgentRequest request,
            String errorMessage,
            String errorClass,
            int attemptNumber,
            List<RecoveryAttempt> attempts) {

        log.error("Execution failed, analyzing error: {}", errorMessage);

        return diagnoseError(errorMessage, errorClass).flatMap(diagnosis -> {
            log.info("Error diagnosed: type={}, severity={}", diagnosis.getErrorType(), diagnosis.getSeverity());

            RecoveryAttempt attempt = RecoveryAttempt.builder()
                    .attemptNumber(attemptNumber)
                    .errorType(diagnosis.getErrorType())
                    .errorMessage(errorMessage)
                    .diagnosis(diagnosis)
                    .timestamp(System.currentTimeMillis())
                    .build();
            attempts.add(attempt);

            ErrorPattern pattern = knownErrors.get(diagnosis.getErrorType());

            // 不可恢复，或该错误类型未登记模式
            if (!diagnosis.isRecoverable() || pattern == null) {
                return Mono.error(new UnrecoverableErrorException("错误不可恢复: " + diagnosis.getErrorType(), diagnosis));
            }

            // 总重试上限兜底：防止不同错误类型交替出现时绕开各自的 maxRetries 造成无限重试
            if (attemptNumber >= MAX_TOTAL_ATTEMPTS) {
                log.error("Total recovery attempts exhausted: {}", attemptNumber);
                return Mono.error(new MaxRetriesExceededException("总重试次数已达到上限", attempts));
            }

            // 检查是否超过最大重试次数
            if (attemptNumber >= pattern.getMaxRetries()) {
                log.error("Max retries exceeded for error type: {}", diagnosis.getErrorType());
                return Mono.error(new MaxRetriesExceededException("最大重试次数已达到", attempts));
            }

            return applyRecoveryStrategy(request, diagnosis, attempts);
        });
    }

    /**
     * 成功后把恢复轨迹写入响应元数据。
     */
    private void recordRecoveryMetadata(AgentResponse response, List<RecoveryAttempt> attempts, int attemptNumber) {
        if (attempts.isEmpty()) {
            return;
        }
        Map<String, Object> metadata = response.getMetadata();
        if (metadata == null) {
            metadata = new HashMap<>();
            response.setMetadata(metadata);
        }
        metadata.put("recoveryAttempts", attempts);
        metadata.put("recoveredAfterAttempts", attemptNumber);
        log.info("Successfully recovered after {} attempts", attemptNumber);
    }

    /**
     * 诊断错误
     */
    private Mono<ErrorDiagnosis> diagnoseError(String errorMessage, String errorClass) {

        // 匹配已知错误模式
        for (ErrorPattern pattern : knownErrors.values()) {
            if (matchesPattern(errorMessage, pattern)) {
                return Mono.just(ErrorDiagnosis.builder()
                        .errorType(pattern.getType())
                        .severity(pattern.getSeverity())
                        .rootCause(identifyRootCause(errorMessage, pattern))
                        .suggestedFix(generateSuggestedFix(pattern))
                        .recoverable(true)
                        .build());
            }
        }

        // 未知错误，使用 LLM 分析
        return analyzeErrorWithLLM(errorMessage, errorClass);
    }

    /**
     * 匹配错误模式
     */
    private boolean matchesPattern(String errorMessage, ErrorPattern pattern) {
        if (errorMessage == null) return false;
        String lowerMessage = errorMessage.toLowerCase();
        return pattern.getKeywords().stream().anyMatch(keyword -> lowerMessage.contains(keyword.toLowerCase()));
    }

    /**
     * 识别根本原因：在类型通用描述之外，附上原始错误信息摘要便于排查。
     */
    private String identifyRootCause(String errorMessage, ErrorPattern pattern) {
        String generic =
                switch (pattern.getType()) {
                    case "PARAMETER_ERROR" -> "参数验证失败或缺少必需参数";
                    case "TOOL_UNAVAILABLE" -> "请求的工具不存在或未注册";
                    case "TIMEOUT" -> "操作执行时间超过限制";
                    case "RATE_LIMIT" -> "API 调用频率超过限制";
                    case "PARSE_ERROR" -> "响应格式无法解析";
                    default -> "未知错误";
                };
        if (errorMessage == null || errorMessage.isBlank()) {
            return generic;
        }
        String detail = errorMessage.length() > 200 ? errorMessage.substring(0, 200) + "..." : errorMessage;
        return generic + "（原始信息: " + detail + "）";
    }

    /**
     * 生成修复建议
     */
    private String generateSuggestedFix(ErrorPattern pattern) {
        return switch (pattern.getRecoveryStrategy()) {
            case FIX_PARAMETERS -> "修正参数格式和内容";
            case USE_ALTERNATIVE -> "使用替代工具或方法";
            case RETRY_WITH_BACKOFF -> "延迟后重试";
            case EXPONENTIAL_BACKOFF -> "指数退避后重试";
            case SIMPLIFY_OUTPUT -> "简化输出格式要求";
        };
    }

    /**
     * 使用 LLM 分析错误
     */
    private Mono<ErrorDiagnosis> analyzeErrorWithLLM(String errorMessage, String errorClass) {
        String analysisPrompt = String.format(
                """
                请分析以下错误：

                错误类型: %s
                错误信息: %s

                请判断：
                1. 错误类型（PARAMETER_ERROR/TOOL_UNAVAILABLE/TIMEOUT/RATE_LIMIT/PARSE_ERROR/UNKNOWN）
                2. 严重程度（LOW/MEDIUM/HIGH/CRITICAL）
                3. 是否可恢复
                4. 建议的修复方案

                返回 JSON 格式：
                {
                  "errorType": "PARAMETER_ERROR",
                  "severity": "MEDIUM",
                  "recoverable": true,
                  "rootCause": "根本原因",
                  "suggestedFix": "修复建议"
                }
                """,
                errorClass, errorMessage);

        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-4o")
                .messages(List.of(ChatMessage.builder()
                        .role("user")
                        .content(analysisPrompt)
                        .build()))
                .temperature(0.3)
                .build();

        return providerRegistry
                .chat(request)
                .map(response -> {
                    String content = response.getChoices().get(0).getMessage().getContent();
                    return parseDiagnosis(content);
                })
                .onErrorReturn(ErrorDiagnosis.builder()
                        .errorType("UNKNOWN")
                        .severity(ErrorSeverity.MEDIUM)
                        .recoverable(false)
                        .rootCause("无法分析错误")
                        .build());
    }

    /**
     * 解析诊断结果
     */
    private ErrorDiagnosis parseDiagnosis(String content) {
        try {
            String json = extractJson(content);
            @SuppressWarnings("unchecked")
            Map<String, Object> data = objectMapper.readValue(json, Map.class);

            return ErrorDiagnosis.builder()
                    .errorType((String) data.get("errorType"))
                    .severity(ErrorSeverity.valueOf((String) data.get("severity")))
                    .recoverable((Boolean) data.getOrDefault("recoverable", false))
                    .rootCause((String) data.get("rootCause"))
                    .suggestedFix((String) data.get("suggestedFix"))
                    .build();
        } catch (Exception e) {
            log.error("Failed to parse diagnosis", e);
            return ErrorDiagnosis.builder()
                    .errorType("UNKNOWN")
                    .severity(ErrorSeverity.MEDIUM)
                    .recoverable(false)
                    .build();
        }
    }

    /**
     * 应用恢复策略
     */
    private Mono<AgentRequest> applyRecoveryStrategy(
            AgentRequest originalRequest, ErrorDiagnosis diagnosis, List<RecoveryAttempt> attempts) {

        ErrorPattern pattern = knownErrors.get(diagnosis.getErrorType());
        if (pattern == null) {
            return Mono.error(new UnrecoverableErrorException("未知错误类型，无法恢复", diagnosis));
        }

        return switch (pattern.getRecoveryStrategy()) {
            case FIX_PARAMETERS -> fixParameters(originalRequest, diagnosis);
            case USE_ALTERNATIVE -> useAlternative(originalRequest, diagnosis);
            case RETRY_WITH_BACKOFF -> retryWithBackoff(originalRequest, attempts.size());
            case EXPONENTIAL_BACKOFF -> exponentialBackoff(originalRequest, attempts.size());
            case SIMPLIFY_OUTPUT -> simplifyOutput(originalRequest, diagnosis);
        };
    }

    /**
     * 修正参数：把诊断给出的根因与修复建议回灌进提示词，并保留原始上下文，
     * 让模型在下一次尝试中按建议补全/纠正参数。
     */
    private Mono<AgentRequest> fixParameters(AgentRequest request, ErrorDiagnosis diagnosis) {
        String guidance = String.format(
                """

                上一次执行因参数问题失败，请按以下要求修正后重试：
                原因：%s
                建议：%s
                请检查所有必填参数是否齐全、类型是否正确，再给出回答。""",
                nullToUnknown(diagnosis.getRootCause()), nullToUnknown(diagnosis.getSuggestedFix()));

        return Mono.just(copyWithPrompt(request, request.getPrompt() + guidance));
    }

    /**
     * 使用替代方案：从错误信息中定位不可用的工具，把它从白名单中剔除，
     * 使模型只能选择仍然可用的工具；无白名单时改为在提示词中显式排除该工具。
     */
    private Mono<AgentRequest> useAlternative(AgentRequest request, ErrorDiagnosis diagnosis) {
        String missingTool = extractMissingToolName(diagnosis.getRootCause());

        AgentRequest.AgentConfig config = request.getConfig();
        if (config == null) {
            config = AgentRequest.AgentConfig.builder()
                    .maxIterations(10)
                    .maxToolCalls(20)
                    .model("gpt-4o")
                    .temperature(0.7)
                    .build();
        } else {
            // 复制配置，避免污染调用方持有的实例
            config = copyConfig(config);
        }

        List<String> available = toolExecutor.getAvailableTools().stream()
                .map(ToolDefinition::getName)
                .toList();

        if (missingTool != null) {
            List<String> whitelist = config.getTools() == null
                    ? new ArrayList<>(available)
                    : new ArrayList<>(
                            ToolExecutor.filterByAllowed(toolExecutor.getAvailableTools(), config.getTools()).stream()
                                    .map(ToolDefinition::getName)
                                    .toList());
            whitelist.remove(missingTool);

            if (whitelist.isEmpty()) {
                // 已无可用工具，退回纯对话模式
                log.warn("工具 {} 不可用且无替代工具，退回不使用工具的模式", missingTool);
                config.setTools(List.of());
                config.setMaxToolCalls(0);
                return Mono.just(copyWithPrompt(
                        request,
                        request.getPrompt()
                                + String.format(
                                        "\n\n注意：工具 %s 当前不可用，且没有可替代的工具，" + "请直接基于已有信息回答，不要尝试调用任何工具。", missingTool),
                        config));
            }

            config.setTools(whitelist);
            log.info("工具 {} 不可用，改用替代工具集: {}", missingTool, whitelist);
            return Mono.just(copyWithPrompt(
                    request,
                    request.getPrompt()
                            + String.format(
                                    "\n\n注意：工具 %s 当前不可用，请改用以下工具之一：%s", missingTool, String.join(", ", whitelist)),
                    config));
        }

        // 无法定位具体工具：仅要求模型不要重复同样的工具调用
        return Mono.just(copyWithPrompt(request, request.getPrompt() + "\n\n注意：上一次调用的工具不可用，请换一种方式或工具完成任务。", config));
    }

    /**
     * 从诊断根因中提取 {@code 工具未找到: <name>} 里的工具名。
     */
    private String extractMissingToolName(String rootCause) {
        if (rootCause == null) {
            return null;
        }
        Matcher matcher = MISSING_TOOL_PATTERN.matcher(rootCause);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String nullToUnknown(String value) {
        return value == null || value.isBlank() ? "未提供" : value;
    }

    private AgentRequest.AgentConfig copyConfig(AgentRequest.AgentConfig source) {
        return AgentRequest.AgentConfig.builder()
                .maxIterations(source.getMaxIterations())
                .maxToolCalls(source.getMaxToolCalls())
                .timeoutMs(source.getTimeoutMs())
                .streamingEnabled(source.isStreamingEnabled())
                .model(source.getModel())
                .userId(source.getUserId())
                .tenantId(source.getTenantId())
                .temperature(source.getTemperature())
                .metadata(source.getMetadata())
                .tools(source.getTools() == null ? null : new ArrayList<>(source.getTools()))
                .build();
    }

    private AgentRequest copyWithPrompt(AgentRequest request, String prompt) {
        return copyWithPrompt(request, prompt, request.getConfig());
    }

    private AgentRequest copyWithPrompt(AgentRequest request, String prompt, AgentRequest.AgentConfig config) {
        return AgentRequest.builder()
                .agentId(request.getAgentId())
                .userId(request.getUserId())
                .tenantId(request.getTenantId())
                .sessionId(request.getSessionId())
                .prompt(prompt)
                .messages(request.getMessages())
                .context(request.getContext())
                .config(config)
                .build();
    }

    /**
     * 延迟重试
     */
    private Mono<AgentRequest> retryWithBackoff(AgentRequest request, int attemptNumber) {
        return Mono.just(request).delayElement(Duration.ofSeconds(attemptNumber + 1));
    }

    /**
     * 指数退避
     */
    private Mono<AgentRequest> exponentialBackoff(AgentRequest request, int attemptNumber) {
        long delayMs = (long) (Math.pow(2, attemptNumber) * 1000);
        return Mono.just(request).delayElement(Duration.ofMillis(delayMs));
    }

    /**
     * 简化输出：把失败原因与期望格式一并告知模型，避免其再次输出无法解析的结构。
     */
    private Mono<AgentRequest> simplifyOutput(AgentRequest request, ErrorDiagnosis diagnosis) {
        String guidance = String.format(
                """


                上一次回答因格式无法解析而失败（原因：%s）。
                请改用简洁的自然语言直接给出结论，不要使用 JSON、代码块或其他结构化格式。""",
                nullToUnknown(diagnosis.getRootCause()));

        return Mono.just(copyWithPrompt(request, request.getPrompt() + guidance));
    }

    private String extractJson(String content) {
        int start = content.indexOf("{");
        int end = content.lastIndexOf("}");
        if (start >= 0 && end > start) {
            return content.substring(start, end + 1);
        }
        return content;
    }

    // ========== 数据类 ==========

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorPattern {
        private String type;
        private List<String> keywords;
        private ErrorSeverity severity;
        private RecoveryStrategy recoveryStrategy;
        private int maxRetries;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDiagnosis {
        private String errorType;
        private ErrorSeverity severity;
        private String rootCause;
        private String suggestedFix;
        private boolean recoverable;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecoveryAttempt {
        private int attemptNumber;
        private String errorType;
        private String errorMessage;
        private ErrorDiagnosis diagnosis;
        private long timestamp;
    }

    public enum ErrorSeverity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    public enum RecoveryStrategy {
        FIX_PARAMETERS,
        USE_ALTERNATIVE,
        RETRY_WITH_BACKOFF,
        EXPONENTIAL_BACKOFF,
        SIMPLIFY_OUTPUT
    }

    public static class MaxRetriesExceededException extends RuntimeException {
        private final List<RecoveryAttempt> attempts;

        public MaxRetriesExceededException(String message, List<RecoveryAttempt> attempts) {
            super(message);
            this.attempts = attempts;
        }

        public List<RecoveryAttempt> getAttempts() {
            return attempts;
        }
    }

    public static class UnrecoverableErrorException extends RuntimeException {
        private final ErrorDiagnosis diagnosis;

        public UnrecoverableErrorException(String message, ErrorDiagnosis diagnosis) {
            super(message);
            this.diagnosis = diagnosis;
        }

        public ErrorDiagnosis getDiagnosis() {
            return diagnosis;
        }
    }
}
