package com.easywing.platform.ai.websocket;

import com.easywing.platform.ai.agent.AgentRequest;
import com.easywing.platform.ai.agent.AgentStreamEvent;
import com.easywing.platform.ai.agent.StreamingReactAgent;
import com.easywing.platform.ai.agentdef.AgentCaller;
import com.easywing.platform.ai.agentdef.AgentDefinitionService;
import com.easywing.platform.ai.config.AiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.Clock;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;

/**
 * WebSocket Agent 处理器 - 支持双向通信
 * <p>
 * 执行前按握手阶段校验过的 JWT 解析调用方身份并套用 Agent 定义；未携带令牌（{@code requireToken=false}）
 * 时身份为空，不做定义套用，避免信任客户端上报的身份造成越权。
 */
@Slf4j
@Component
public class AgentWebSocketHandler extends TextWebSocketHandler {

    private final StreamingReactAgent streamingReactAgent;
    private final AgentDefinitionService agentDefinitionService;
    private final ObjectMapper objectMapper;
    private final AiProperties properties;
    private final Clock clock;
    private final Map<String, Disposable> activeExecutions = new ConcurrentHashMap<>();
    private final Map<String, WebSocketSession> activeSessions = new ConcurrentHashMap<>();
    private final Map<String, Deque<Long>> messageTimes = new ConcurrentHashMap<>();

    @Autowired
    public AgentWebSocketHandler(
            StreamingReactAgent streamingReactAgent,
            AgentDefinitionService agentDefinitionService,
            ObjectMapper objectMapper,
            AiProperties properties) {
        this(streamingReactAgent, agentDefinitionService, objectMapper, properties, Clock.systemUTC());
    }

    AgentWebSocketHandler(
            StreamingReactAgent streamingReactAgent,
            AgentDefinitionService agentDefinitionService,
            ObjectMapper objectMapper,
            AiProperties properties,
            Clock clock) {
        this.streamingReactAgent = streamingReactAgent;
        this.agentDefinitionService = agentDefinitionService;
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String sessionId = session.getId();
        activeSessions.put(sessionId, session);
        messageTimes.put(sessionId, new ConcurrentLinkedDeque<>());
        log.info("WebSocket connection established: {}", sessionId);

        // 发送欢迎消息
        WebSocketMessage welcomeMsg = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.CONNECTED)
                .data(Map.of(
                        "sessionId",
                        sessionId,
                        "message",
                        "Connected to EasyWing AI Agent",
                        "timestamp",
                        System.currentTimeMillis()))
                .build();
        sendMessage(session, welcomeMsg);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String sessionId = session.getId();
        if (message == null
                || message.getPayloadLength() > properties.getWebsocket().getMaxMessageBytes()) {
            sendError(session, "消息大小超过限制");
            return;
        }
        if (!allowMessage(sessionId)) {
            sendError(session, "消息发送过于频繁，请稍后重试");
            return;
        }
        log.debug("Received WebSocket message from {} ({} bytes)", sessionId, message.getPayloadLength());

        try {
            WebSocketMessage msg = objectMapper.readValue(message.getPayload(), WebSocketMessage.class);
            if (msg == null || msg.getType() == null) {
                sendError(session, "消息格式非法");
                return;
            }

            switch (msg.getType()) {
                case EXECUTE -> handleExecute(session, msg);
                case CANCEL -> handleCancel(session, msg);
                case PING -> handlePing(session, msg);
                case CONFIGURE -> handleConfigure(session, msg);
                default -> {
                    log.warn("Unknown message type: {}", msg.getType());
                    sendError(session, "Unknown message type: " + msg.getType());
                }
            }
        } catch (Exception e) {
            log.warn("Error processing WebSocket message from {}", sessionId, e);
            sendError(session, "消息处理失败");
        }
    }

    private boolean allowMessage(String sessionId) {
        int maxMessages = Math.max(1, properties.getWebsocket().getMaxMessagesPerWindow());
        long windowMillis =
                Math.max(1, properties.getWebsocket().getRateWindow().toMillis());
        long now = clock.millis();
        Deque<Long> times = messageTimes.computeIfAbsent(sessionId, ignored -> new ConcurrentLinkedDeque<>());
        synchronized (times) {
            while (!times.isEmpty() && now - times.peekFirst() >= windowMillis) {
                times.removeFirst();
            }
            if (times.size() >= maxMessages) {
                return false;
            }
            times.addLast(now);
            return true;
        }
    }

    /**
     * 处理执行请求
     */
    private void handleExecute(WebSocketSession session, WebSocketMessage msg) {
        String sessionId = session.getId();

        try {
            if (!(msg.getData() instanceof Map<?, ?> rawData)) {
                sendError(session, "执行请求数据格式非法");
                return;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) rawData;
            String prompt = data.get("prompt") instanceof String value ? value : null;
            String agentId = data.get("agentId") instanceof String value && !value.isBlank() ? value : "default";
            if (prompt == null || prompt.isBlank()) {
                sendError(session, "prompt 不能为空");
                return;
            }
            if (prompt.length() > 100_000) {
                sendError(session, "prompt 长度超过限制");
                return;
            }

            AgentCaller caller = AgentCaller.fromJwt(principal(session));
            AgentRequest.AgentConfig.AgentConfigBuilder configBuilder = AgentRequest.AgentConfig.builder();
            if (caller != null) {
                configBuilder.userId(caller.userId()).tenantId(caller.tenantId());
            }

            AgentRequest request = AgentRequest.builder()
                    .agentId(agentId)
                    .userId(caller == null ? null : caller.userId())
                    .tenantId(caller == null ? null : caller.tenantId())
                    .prompt(prompt)
                    .sessionId(sessionId)
                    .config(buildConfig(data, configBuilder))
                    .build();

            Mono<AgentRequest> prepared =
                    caller == null ? Mono.just(request) : agentDefinitionService.apply(caller, request);

            // 当前只允许一个执行；新的 EXECUTE 显式取消旧执行。
            cancelExecution(sessionId);

            // 订阅流式执行
            Disposable disposable = prepared.flatMapMany(streamingReactAgent::executeStream)
                    .subscribe(
                            event -> sendAgentEvent(session, event),
                            error -> {
                                log.warn("Agent execution error for session: {}", sessionId, error);
                                sendError(session, "执行失败，请稍后重试");
                            },
                            () -> log.info("Agent execution completed for session: {}", sessionId));

            activeExecutions.put(sessionId, disposable);
            log.info("Started agent execution for session: {}", sessionId);

        } catch (Exception e) {
            log.error("Failed to start execution", e);
            sendError(session, "Failed to start execution: " + e.getMessage());
        }
    }

    /**
     * 仅使用客户端显式传入的参数构造配置，其余交给 Agent 定义或执行器默认值，
     * 避免本地默认值遮蔽定义中的 model / 工具白名单。
     */
    private AgentRequest.AgentConfig buildConfig(
            Map<String, Object> data, AgentRequest.AgentConfig.AgentConfigBuilder builder) {
        if (data.get("model") instanceof String model && !model.isBlank()) {
            builder.model(model);
        }
        if (data.get("maxIterations") instanceof Integer maxIterations && maxIterations >= 0) {
            builder.maxIterations(Math.min(maxIterations, 100));
        }
        if (data.get("temperature") instanceof Number temperature) {
            builder.temperature(Math.max(0.0, Math.min(2.0, temperature.doubleValue())));
        }
        if (data.get("maxToolCalls") instanceof Integer maxToolCalls && maxToolCalls >= 0) {
            builder.maxToolCalls(Math.min(maxToolCalls, 100));
        }
        return builder.build();
    }

    /**
     * 读取握手阶段写入会话属性的已校验 JWT；缺失时返回 {@code null}。
     */
    private Jwt principal(WebSocketSession session) {
        Object value = session.getAttributes().get(WebSocketTokenInterceptor.AUTH_PRINCIPAL);
        return value instanceof Jwt jwt ? jwt : null;
    }

    /**
     * 处理取消请求
     */
    private void handleCancel(WebSocketSession session, WebSocketMessage msg) {
        String sessionId = session.getId();
        cancelExecution(sessionId);

        WebSocketMessage response = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.CANCELLED)
                .data(Map.of("message", "Execution cancelled"))
                .build();
        sendMessage(session, response);
    }

    /**
     * 处理心跳
     */
    private void handlePing(WebSocketSession session, WebSocketMessage msg) {
        WebSocketMessage pong = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.PONG)
                .data(Map.of("timestamp", System.currentTimeMillis()))
                .build();
        sendMessage(session, pong);
    }

    /**
     * 处理配置更新
     */
    private void handleConfigure(WebSocketSession session, WebSocketMessage msg) {
        // 可以在这里处理会话配置更新
        WebSocketMessage response = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.CONFIGURED)
                .data(Map.of("message", "Configuration updated"))
                .build();
        sendMessage(session, response);
    }

    /**
     * 发送 Agent 事件
     */
    private void sendAgentEvent(WebSocketSession session, AgentStreamEvent event) {
        WebSocketMessage msg = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.AGENT_EVENT)
                .data(event)
                .build();
        sendMessage(session, msg);
    }

    /**
     * 发送错误消息
     */
    private void sendError(WebSocketSession session, String error) {
        WebSocketMessage msg = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.ERROR)
                .data(Map.of("error", error))
                .build();
        sendMessage(session, msg);
    }

    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, WebSocketMessage msg) {
        try {
            String json = objectMapper.writeValueAsString(msg);
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                }
            }
        } catch (IOException e) {
            log.error("Failed to send message", e);
        }
    }

    /**
     * 取消执行
     */
    private void cancelExecution(String sessionId) {
        Disposable disposable = activeExecutions.remove(sessionId);
        if (disposable != null && !disposable.isDisposed()) {
            disposable.dispose();
            log.info("Cancelled execution for session: {}", sessionId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        activeSessions.remove(sessionId);
        messageTimes.remove(sessionId);
        cancelExecution(sessionId);
        log.info("WebSocket connection closed: {}, status: {}", sessionId, status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket transport error: {}", session.getId(), exception);
        String sessionId = session.getId();
        activeSessions.remove(sessionId);
        messageTimes.remove(sessionId);
        cancelExecution(sessionId);
    }
}
