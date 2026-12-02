package com.easywing.platform.ai.session;

import com.easywing.platform.ai.config.AiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@ConditionalOnProperty(prefix = "easywing.ai.session", name = "storage-type", havingValue = "redis")
@Component
public class RedisSessionManager implements SessionManager {

    private static final String SESSION_KEY_PREFIX = "ai:session:";
    private static final String USER_SESSIONS_KEY_PREFIX = "ai:user:sessions:";

    /** 比较版本后原子替换会话；返回 0=不存在，-1=版本冲突，1=成功。 */
    private static final RedisScript<Long> COMPARE_AND_SET_SCRIPT = new DefaultRedisScript<>(
            """
            local current = redis.call('GET', KEYS[1])
            if not current then
                return 0
            end
            local data = cjson.decode(current)
            local expected = tonumber(ARGV[1])
            local actual = tonumber(data['version'] or '0')
            if actual ~= expected then
                return -1
            end
            redis.call('SET', KEYS[1], ARGV[2], 'PX', ARGV[3])
            return 1
            """,
            Long.class);

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final AiProperties properties;

    public RedisSessionManager(
            ReactiveRedisTemplate<String, String> redisTemplate, ObjectMapper objectMapper, AiProperties properties) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Override
    public Mono<ConversationSession> createSession(String userId, String sessionName) {
        String sessionId = UUID.randomUUID().toString();
        long now = Instant.now().toEpochMilli();

        ConversationSession session = ConversationSession.builder()
                .id(sessionId)
                .userId(userId)
                .tenantId(SessionOwnership.normalizeTenant(null))
                .name(sessionName != null ? sessionName : "New Session")
                .createdAt(now)
                .updatedAt(now)
                .lastActiveAt(now)
                .messageCount(0)
                .archived(false)
                .version(0L)
                .build();

        return saveNewSession(session);
    }

    @Override
    public Mono<Optional<ConversationSession>> getSession(String sessionId) {
        return redisTemplate
                .opsForValue()
                .get(SESSION_KEY_PREFIX + sessionId)
                .map(this::deserialize)
                .defaultIfEmpty(Optional.empty());
    }

    @Override
    public Mono<List<ConversationSession>> getUserSessions(String userId) {
        return getUserSessions(userId, "default");
    }

    @Override
    public Mono<List<ConversationSession>> getUserSessions(String userId, String tenantId) {
        String tenant = SessionOwnership.normalizeTenant(tenantId);
        String indexKey = userSessionsKey(userId, tenant);
        Duration ttl = sessionTtl();

        return redisTemplate
                .opsForSet()
                .members(indexKey)
                .collectList()
                .flatMap(ids -> Flux.fromIterable(ids)
                        .concatMap(id -> redisTemplate
                                .opsForValue()
                                .get(SESSION_KEY_PREFIX + id)
                                .map(json -> new IndexedSession(id, json))
                                .defaultIfEmpty(new IndexedSession(id, null)))
                        .collectList()
                        .flatMap(entries -> {
                            List<ConversationSession> sessions = new ArrayList<>();
                            List<String> staleIds = new ArrayList<>();
                            for (IndexedSession entry : entries) {
                                if (entry.json == null) {
                                    staleIds.add(entry.id);
                                    continue;
                                }
                                try {
                                    ConversationSession session =
                                            objectMapper.readValue(entry.json, ConversationSession.class);
                                    if (SessionOwnership.isOwned(session, userId, tenant)) {
                                        sessions.add(session);
                                    } else {
                                        // 租户变更或索引残留，从当前租户索引中移除。
                                        staleIds.add(entry.id);
                                    }
                                } catch (Exception e) {
                                    staleIds.add(entry.id);
                                    log.warn("跳过无法解析的会话记录: userId={}, tenant={}", userId, tenant);
                                }
                            }
                            sessions.sort(Comparator.comparingLong(ConversationSession::getLastActiveAt)
                                    .reversed());
                            Mono<Void> cleanup = Flux.fromIterable(staleIds)
                                    .flatMap(id -> redisTemplate.opsForSet().remove(indexKey, id))
                                    .then();
                            return cleanup.thenReturn(sessions);
                        }))
                .flatMap(sessions -> redisTemplate.expire(indexKey, ttl).thenReturn(sessions));
    }

    @Override
    public Mono<ConversationSession> updateSession(ConversationSession session) {
        long now = Instant.now().toEpochMilli();
        long expectedVersion = session.getVersion();
        session.setUpdatedAt(now);
        session.setLastActiveAt(now);
        session.setVersion(expectedVersion + 1);
        String key = SESSION_KEY_PREFIX + session.getId();
        Duration ttl = sessionTtl();

        try {
            String json = objectMapper.writeValueAsString(session);
            return redisTemplate
                    .execute(
                            COMPARE_AND_SET_SCRIPT,
                            List.of(key),
                            List.of(Long.toString(expectedVersion), json, Long.toString(ttl.toMillis())))
                    .singleOrEmpty()
                    .flatMap(result -> {
                        if (result == -1L) {
                            session.setVersion(expectedVersion);
                            return Mono.error(
                                    new OptimisticLockingFailureException("会话已被并发更新，请刷新后重试: " + session.getId()));
                        }
                        if (result == 0L) {
                            session.setVersion(expectedVersion);
                            return Mono.error(new IllegalStateException("会话不存在或已过期: " + session.getId()));
                        }
                        return addToIndex(session).thenReturn(session);
                    });
        } catch (Exception e) {
            session.setVersion(expectedVersion);
            log.error("Failed to serialize session: {}", session.getId(), e);
            return Mono.error(e);
        }
    }

    @Override
    public Mono<Void> deleteSession(String sessionId) {
        return getSession(sessionId)
                .flatMap(optional -> {
                    if (optional.isEmpty()) {
                        return Mono.empty();
                    }
                    ConversationSession session = optional.get();
                    return redisTemplate
                            .opsForSet()
                            .remove(userSessionsKey(session.getUserId(), session.getTenantId()), sessionId)
                            .then(redisTemplate.delete(SESSION_KEY_PREFIX + sessionId));
                })
                .then();
    }

    private Mono<ConversationSession> saveNewSession(ConversationSession session) {
        Duration ttl = sessionTtl();
        try {
            String json = objectMapper.writeValueAsString(session);
            return redisTemplate
                    .opsForValue()
                    .set(SESSION_KEY_PREFIX + session.getId(), json, ttl)
                    .then(addToIndex(session))
                    .thenReturn(session);
        } catch (Exception e) {
            log.error("Failed to serialize session: {}", session.getId(), e);
            return Mono.error(e);
        }
    }

    private Mono<Boolean> addToIndex(ConversationSession session) {
        String indexKey = userSessionsKey(session.getUserId(), session.getTenantId());
        Duration ttl = sessionTtl();
        return redisTemplate.opsForSet().add(indexKey, session.getId()).then(redisTemplate.expire(indexKey, ttl));
    }

    private Optional<ConversationSession> deserialize(String json) {
        try {
            return Optional.of(objectMapper.readValue(json, ConversationSession.class));
        } catch (Exception e) {
            log.error("Failed to deserialize session", e);
            return Optional.empty();
        }
    }

    private Duration sessionTtl() {
        return Duration.ofSeconds(properties.getSession().getDefaultTtlSeconds());
    }

    private static String userSessionsKey(String userId, String tenantId) {
        return USER_SESSIONS_KEY_PREFIX + SessionOwnership.normalizeTenant(tenantId) + ":" + userId;
    }

    private record IndexedSession(String id, String json) {}
}
