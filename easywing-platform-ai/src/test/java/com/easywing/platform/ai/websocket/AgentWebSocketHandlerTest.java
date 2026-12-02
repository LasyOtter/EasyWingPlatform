package com.easywing.platform.ai.websocket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.agent.AgentRequest;
import com.easywing.platform.ai.agent.StreamingReactAgent;
import com.easywing.platform.ai.agentdef.AgentDefinitionService;
import com.easywing.platform.ai.config.AiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class AgentWebSocketHandlerTest {

    private StreamingReactAgent streamingReactAgent;
    private AgentDefinitionService agentDefinitionService;
    private WebSocketSession session;
    private AgentWebSocketHandler handler;
    private AiProperties properties;

    @BeforeEach
    void setUp() {
        streamingReactAgent = mock(StreamingReactAgent.class);
        agentDefinitionService = mock(AgentDefinitionService.class);
        session = mock(WebSocketSession.class);
        properties = new AiProperties();
        handler = new AgentWebSocketHandler(
                streamingReactAgent,
                agentDefinitionService,
                new ObjectMapper(),
                properties,
                Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC));
        when(session.getId()).thenReturn("ws-1");
        when(session.isOpen()).thenReturn(true);
        when(session.getAttributes()).thenReturn(new HashMap<>());
        when(streamingReactAgent.executeStream(any())).thenReturn(Flux.empty());
    }

    @Test
    void executePropagatesAuthenticatedIdentityIntoRequestAndConfig() throws Exception {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .claim("tenant_id", "tenant-a")
                .build();
        when(session.getAttributes()).thenReturn(new HashMap<>(Map.of(WebSocketTokenInterceptor.AUTH_PRINCIPAL, jwt)));
        when(agentDefinitionService.apply(any(), any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(1)));

        handler.handleTextMessage(session, execute("hello"));

        ArgumentCaptor<AgentRequest> captor = ArgumentCaptor.forClass(AgentRequest.class);
        verify(streamingReactAgent).executeStream(captor.capture());
        AgentRequest request = captor.getValue();
        assertThat(request.getUserId()).isEqualTo("user-1");
        assertThat(request.getTenantId()).isEqualTo("tenant-a");
        assertThat(request.getConfig().getUserId()).isEqualTo("user-1");
        assertThat(request.getConfig().getTenantId()).isEqualTo("tenant-a");
    }

    @Test
    void rejectsOversizedMessageBeforeExecution() throws Exception {
        properties.getWebsocket().setMaxMessageBytes(16);

        handler.handleTextMessage(session, new TextMessage("x".repeat(17)));

        verify(streamingReactAgent, never()).executeStream(any());
        assertThat(lastSentPayload()).contains("消息大小超过限制");
    }

    @Test
    void rateLimitsMessagesPerConnection() throws Exception {
        properties.getWebsocket().setMaxMessagesPerWindow(1);

        handler.handleTextMessage(session, ping());
        handler.handleTextMessage(session, ping());

        assertThat(lastSentPayload()).contains("消息发送过于频繁");
    }

    @Test
    void rejectsExecuteWithoutPrompt() throws Exception {
        handler.handleTextMessage(session, new TextMessage("{\"type\":\"EXECUTE\",\"data\":{}}"));

        verify(streamingReactAgent, never()).executeStream(any());
        assertThat(lastSentPayload()).contains("prompt 不能为空");
    }

    @Test
    void doesNotLogRawPayloadOrTrustClientIdentity() throws Exception {
        String payload = "{\"type\":\"EXECUTE\",\"data\":{\"prompt\":\"secret-prompt\",\"userId\":\"victim\"}}";

        handler.handleTextMessage(session, new TextMessage(payload));

        ArgumentCaptor<AgentRequest> captor = ArgumentCaptor.forClass(AgentRequest.class);
        verify(streamingReactAgent).executeStream(captor.capture());
        assertThat(captor.getValue().getUserId()).isNull();
        assertThat(captor.getValue().getTenantId()).isNull();
    }

    private static TextMessage execute(String prompt) {
        return new TextMessage("{\"type\":\"EXECUTE\",\"data\":{\"prompt\":\"" + prompt + "\"}}");
    }

    private static TextMessage ping() {
        return new TextMessage("{\"type\":\"PING\"}");
    }

    private String lastSentPayload() throws Exception {
        ArgumentCaptor<TextMessage> captor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session, org.mockito.Mockito.atLeastOnce()).sendMessage(captor.capture());
        return captor.getValue().getPayload();
    }
}
