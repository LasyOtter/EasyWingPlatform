package com.easywing.platform.ai.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.tool.ToolExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class StreamingReactAgentTest {

    @Test
    void cancellingDownstreamDisposesProviderSubscription() throws InterruptedException {
        AiProviderRegistry providerRegistry = mock(AiProviderRegistry.class);
        ToolExecutor toolExecutor = mock(ToolExecutor.class);
        CountDownLatch subscribed = new CountDownLatch(1);
        AtomicBoolean cancelled = new AtomicBoolean();
        when(toolExecutor.getAvailableTools()).thenReturn(List.of());
        when(providerRegistry.chat(any()))
                .thenReturn(Mono.<ChatCompletionResponse>never()
                        .doOnSubscribe(ignored -> subscribed.countDown())
                        .doOnCancel(() -> cancelled.set(true)));

        StreamingReactAgent agent = new StreamingReactAgent(providerRegistry, toolExecutor, new ObjectMapper());
        AgentRequest request = AgentRequest.builder()
                .agentId("a1")
                .prompt("慢任务")
                .config(AgentRequest.AgentConfig.builder()
                        .maxIterations(5)
                        .maxToolCalls(10)
                        .timeoutMs(0)
                        .model("gpt-4o")
                        .temperature(0.7)
                        .build())
                .build();

        StepVerifier.create(agent.executeStream(request))
                .expectNextCount(1)
                .thenCancel()
                .verify(Duration.ofSeconds(2));

        assertThat(subscribed.await(2, TimeUnit.SECONDS)).isTrue();
        assertThat(cancelled).isTrue();
    }
}
