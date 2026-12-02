package com.easywing.platform.ai.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.config.AiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveSetOperations;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/** Redis 会话存储契约测试：租户索引、失效清理与乐观锁。 */
class RedisSessionManagerTest {

    @SuppressWarnings("unchecked")
    private final ReactiveRedisTemplate<String, String> redisTemplate = mock(ReactiveRedisTemplate.class);

    @SuppressWarnings("unchecked")
    private final ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);

    @SuppressWarnings("unchecked")
    private final ReactiveSetOperations<String, String> setOps = mock(ReactiveSetOperations.class);

    private RedisSessionManager manager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(redisTemplate.opsForSet()).thenReturn(setOps);
        when(redisTemplate.expire(anyString(), any(Duration.class))).thenReturn(Mono.just(true));
        manager = new RedisSessionManager(redisTemplate, objectMapper, new AiProperties());
    }

    @Test
    void listsOnlyRequestedTenantIndexAndCleansStaleIds() throws Exception {
        String indexKey = "ai:user:sessions:tenant-a:user-1";
        when(setOps.members(indexKey)).thenReturn(Flux.just("s1", "stale"));
        when(valueOps.get("ai:session:s1")).thenReturn(Mono.just(json("s1", "user-1", "tenant-a", 1L)));
        when(valueOps.get("ai:session:stale")).thenReturn(Mono.empty());
        when(setOps.remove(eq(indexKey), anyString())).thenReturn(Mono.just(1L));

        List<ConversationSession> result =
                manager.getUserSessions("user-1", "tenant-a").block();

        assertThat(result).extracting(ConversationSession::getId).containsExactly("s1");
        verify(setOps).remove(indexKey, "stale");
        verify(redisTemplate).expire(indexKey, Duration.ofSeconds(86400));
    }

    @Test
    void removesIdsWhoseSessionTenantNoLongerMatchesIndex() throws Exception {
        String indexKey = "ai:user:sessions:tenant-a:user-1";
        when(setOps.members(indexKey)).thenReturn(Flux.just("moved"));
        when(valueOps.get("ai:session:moved")).thenReturn(Mono.just(json("moved", "user-1", "tenant-b", 0L)));
        when(setOps.remove(eq(indexKey), anyString())).thenReturn(Mono.just(1L));

        assertThat(manager.getUserSessions("user-1", "tenant-a").block()).isEmpty();
        verify(setOps).remove(indexKey, "moved");
    }

    @Test
    @SuppressWarnings("unchecked")
    void successfulUpdateUsesCompareAndSetAndIncrementsVersion() throws Exception {
        ConversationSession session = session("s1", "user-1", "tenant-a", 2L);
        doReturn(Flux.just(1L)).when(redisTemplate).execute(any(RedisScript.class), anyList(), anyList());
        when(setOps.add("ai:user:sessions:tenant-a:user-1", "s1")).thenReturn(Mono.just(1L));

        ConversationSession updated = manager.updateSession(session).block();

        assertThat(updated).isNotNull();
        assertThat(updated.getVersion()).isEqualTo(3L);
        verify(redisTemplate).expire("ai:user:sessions:tenant-a:user-1", Duration.ofSeconds(86400));
    }

    @Test
    @SuppressWarnings("unchecked")
    void versionConflictFailsInsteadOfOverwriting() {
        ConversationSession session = session("s1", "user-1", "tenant-a", 2L);
        doReturn(Flux.just(-1L)).when(redisTemplate).execute(any(RedisScript.class), anyList(), anyList());

        StepVerifier.create(manager.updateSession(session))
                .expectError(OptimisticLockingFailureException.class)
                .verify();

        assertThat(session.getVersion()).isEqualTo(2L);
        verify(setOps, never()).add(anyString(), anyString());
    }

    @Test
    @SuppressWarnings("unchecked")
    void missingSessionFailsInsteadOfRecreatingIt() {
        ConversationSession session = session("missing", "user-1", "tenant-a", 0L);
        doReturn(Flux.just(0L)).when(redisTemplate).execute(any(RedisScript.class), anyList(), anyList());

        StepVerifier.create(manager.updateSession(session))
                .expectError(IllegalStateException.class)
                .verify();
    }

    private static ConversationSession session(String id, String user, String tenant, long version) {
        return ConversationSession.builder()
                .id(id)
                .userId(user)
                .tenantId(tenant)
                .name("test")
                .version(version)
                .build();
    }

    private String json(String id, String user, String tenant, long version) throws Exception {
        return objectMapper.writeValueAsString(session(id, user, tenant, version));
    }
}
