package com.easywing.platform.ai.memory;

import com.easywing.platform.ai.config.AiProperties;
import com.easywing.platform.ai.model.ChatCompletionRequest;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.rag.DocumentChunk;
import com.easywing.platform.ai.rag.EmbeddingService;
import com.easywing.platform.ai.rag.VectorStore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * 长期记忆管理器 - 跨会话的知识积累
 * <p>
 * 记忆以「一条记忆一个切片」的形式存入向量库（metadata 携带 userId / type / importance），
 * 检索走语义相似度。支持原地更新重要性、按条删除、基于 LLM 从对话中智能提取记忆，
 * 以及读取时过滤已过期条目。
 */
@Slf4j
@ConditionalOnProperty(
        prefix = "easywing.ai.long-term-memory",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@Service
public class LongTermMemoryManager {

    private final VectorStore vectorStore;
    private final EmbeddingService embeddingService;
    private final AiProviderRegistry providerRegistry;
    private final AiProperties properties;
    private final ObjectMapper objectMapper;

    private static final String COLLECTION_NAME = "long_term_memory";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public LongTermMemoryManager(
            VectorStore vectorStore,
            EmbeddingService embeddingService,
            AiProviderRegistry providerRegistry,
            AiProperties properties,
            ObjectMapper objectMapper) {
        this.vectorStore = vectorStore;
        this.embeddingService = embeddingService;
        this.providerRegistry = providerRegistry;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    /**
     * 保存到长期记忆。
     *
     * @return 记忆 ID（切片 ID）
     */
    public Mono<String> save(LongTermMemory memory) {
        log.info("Saving long-term memory for user: {}, type: {}", memory.getUserId(), memory.getType());

        return embeddingService.embed(memory.getContent()).flatMap(embedding -> {
            DocumentChunk chunk = DocumentChunk.builder()
                    .id(
                            memory.getId() != null
                                    ? memory.getId()
                                    : UUID.randomUUID().toString())
                    .documentId(memory.getUserId())
                    .title(memory.getTitle())
                    .content(memory.getContent())
                    .embedding(embedding)
                    .metadata(buildMetadata(memory))
                    .createdAt(System.currentTimeMillis())
                    .source(memory.getSource())
                    .tags(memory.getTags())
                    .build();

            return vectorStore.addDocument(chunk);
        });
    }

    /**
     * 批量保存
     */
    public Mono<List<String>> saveBatch(List<LongTermMemory> memories) {
        return reactor.core.publisher.Flux.fromIterable(memories)
                .flatMap(this::save)
                .collectList();
    }

    /**
     * 检索相关记忆（自动过滤已过期条目）
     */
    public Mono<List<LongTermMemory>> retrieve(String userId, String query, int topK) {
        return retrieve(userId, "default", query, topK);
    }

    public Mono<List<LongTermMemory>> retrieve(String userId, String tenantId, String query, int topK) {
        log.info("Retrieving memories for user: {}, tenant: {}, query: {}", userId, tenantId, query);

        return embeddingService
                .embed(query)
                .flatMap(embedding -> vectorStore.searchWithFilter(embedding, topK, ownershipFilter(userId, tenantId)))
                .map(chunks -> chunks.stream()
                        .map(this::chunkToMemory)
                        .filter(memory -> !memory.isExpired())
                        .collect(Collectors.toList()));
    }

    /**
     * 按类型检索
     */
    public Mono<List<LongTermMemory>> retrieveByType(String userId, MemoryType type, int limit) {
        return retrieveByType(userId, "default", type, limit);
    }

    public Mono<List<LongTermMemory>> retrieveByType(String userId, String tenantId, MemoryType type, int limit) {

        log.info("Retrieving memories by type for user: {}, tenant: {}, type: {}", userId, tenantId, type);

        // 使用一个通用查询来检索该类型的记忆
        String typeQuery = getTypeQuery(type);
        Map<String, Object> filter = ownershipFilter(userId, tenantId);
        filter.put("type", type.name());

        return embeddingService
                .embed(typeQuery)
                .flatMap(embedding -> vectorStore.searchWithFilter(embedding, limit, filter))
                .map(chunks -> chunks.stream()
                        .map(this::chunkToMemory)
                        .filter(memory -> !memory.isExpired())
                        .collect(Collectors.toList()));
    }

    /**
     * 更新记忆重要性（原地更新，无需重新向量化）。
     *
     * @return 是否找到并更新了该记忆
     */
    public Mono<Boolean> updateImportance(String memoryId, int importance) {
        return updateImportance(null, "default", memoryId, importance);
    }

    public Mono<Boolean> updateImportance(String userId, String tenantId, String memoryId, int importance) {
        int clamped = Math.max(0, Math.min(100, importance));
        log.info("Updating importance for memory: {}, new importance: {}", memoryId, clamped);

        return vectorStore.findById(memoryId).flatMap(existing -> {
            if (existing.isEmpty() || !isOwned(existing.get(), userId, tenantId)) {
                log.warn("Memory not found or not owned for importance update: {}", memoryId);
                return Mono.just(false);
            }
            DocumentChunk chunk = existing.get();
            Map<String, Object> metadata =
                    chunk.getMetadata() == null ? new HashMap<>() : new HashMap<>(chunk.getMetadata());
            metadata.put("importance", clamped);
            chunk.setMetadata(metadata);
            // 内容未变，向量可复用：先删旧切片再以相同 ID 写回
            return vectorStore
                    .deleteById(memoryId)
                    .then(vectorStore.addDocument(chunk))
                    .thenReturn(true);
        });
    }

    /**
     * 删除单条记忆。
     *
     * @return 是否删除成功
     */
    public Mono<Boolean> delete(String userId, String memoryId) {
        return delete(userId, "default", memoryId);
    }

    public Mono<Boolean> delete(String userId, String tenantId, String memoryId) {
        log.info("Deleting memory: {} for user: {}, tenant: {}", memoryId, userId, tenantId);
        return vectorStore.findById(memoryId).flatMap(existing -> {
            if (existing.isEmpty() || !isOwned(existing.get(), userId, tenantId)) {
                return Mono.just(false);
            }
            return vectorStore.deleteById(memoryId);
        });
    }

    /**
     * 清除用户在当前租户下的所有记忆。
     */
    public Mono<Void> clearUserMemories(String userId) {
        return clearUserMemories(userId, "default");
    }

    public Mono<Void> clearUserMemories(String userId, String tenantId) {
        log.info("Clearing all memories for user: {}, tenant: {}", userId, tenantId);
        return vectorStore.deleteByFilter(ownershipFilter(userId, tenantId)).then();
    }

    /**
     * 记忆摘要 - 定期整理和压缩记忆。
     * <p>
     * 取该用户自 {@code since} 以来的全部记忆，按「重要性 + 相似度」排序后交给模型生成一段
     * 综合摘要，作为一条新的 GENERAL 记忆写回；返回摘要记忆与被纳入的原始记忆。
     */
    public Mono<SummaryResult> summarizeMemories(String userId, LocalDateTime since) {
        return summarizeMemories(userId, "default", since);
    }

    public Mono<SummaryResult> summarizeMemories(String userId, String tenantId, LocalDateTime since) {

        log.info("Summarizing memories for user: {}, tenant: {} since: {}", userId, tenantId, since);

        return retrieveAllSince(userId, tenantId, since).flatMap(memories -> {
            if (memories.isEmpty()) {
                return Mono.just(SummaryResult.builder()
                        .summarizedCount(0)
                        .sources(List.of())
                        .build());
            }

            List<LongTermMemory> ranked = memories.stream()
                    .sorted(Comparator.comparingInt(LongTermMemory::getImportance)
                            .reversed())
                    .toList();

            return generateSummary(ranked).flatMap(summaryText -> {
                LongTermMemory summary = LongTermMemory.builder()
                        .userId(userId)
                        .tenantId(tenantId)
                        .type(MemoryType.GENERAL)
                        .title("记忆摘要 " + LocalDateTime.now().toLocalDate())
                        .content(summaryText)
                        .importance(90)
                        .source("summarize")
                        .tags(List.of("summary"))
                        .build();

                return save(summary).map(id -> SummaryResult.builder()
                        .memoryId(id)
                        .content(summaryText)
                        .summarizedCount(ranked.size())
                        .sources(ranked)
                        .build());
            });
        });
    }

    /**
     * 读取自 {@code since} 以来的全部记忆（用通用查询词做语义召回）。
     */
    private Mono<List<LongTermMemory>> retrieveAllSince(String userId, String tenantId, LocalDateTime since) {
        return embeddingService
                .embed("用户的全部信息 偏好 事实 目标 经历")
                .flatMap(embedding -> vectorStore.searchWithFilter(
                        embedding,
                        properties.getLongTermMemory().getSummarizeTopK(),
                        ownershipFilter(userId, tenantId)))
                .map(chunks -> chunks.stream()
                        .map(this::chunkToMemory)
                        .filter(memory -> !memory.isExpired())
                        .filter(memory -> since == null
                                || memory.getCreatedAt() == null
                                || !memory.getCreatedAt().isBefore(since))
                        .collect(Collectors.toList()));
    }

    /**
     * 让模型把多条记忆压缩成一段摘要。
     */
    private Mono<String> generateSummary(List<LongTermMemory> memories) {
        String joined = memories.stream()
                .limit(30)
                .map(m -> String.format("- [%s] %s: %s", m.getImportance(), m.getTitle(), m.getContent()))
                .collect(Collectors.joining("\n"));

        String prompt = String.format(
                """
                以下是用户在多次对话中积累的记忆条目。请把它们的要点压缩成一段不超过 300 字的中文摘要，
                保留稳定的偏好、身份事实与长期目标，去除重复与临时信息。直接输出摘要正文。

                %s""",
                joined);

        return providerRegistry
                .chat(ChatCompletionRequest.builder()
                        .model(properties.getLongTermMemory().getSummaryModel())
                        .messages(List.of(ChatMessage.builder()
                                .role("user")
                                .content(prompt)
                                .build()))
                        .temperature(0.3)
                        .build())
                .map(response -> response.getChoices().get(0).getMessage().getContent())
                .onErrorResume(e -> {
                    // 模型不可用时退化为拼接式摘要，保证流程不中断
                    log.warn("记忆摘要生成失败，使用拼接式摘要: {}", e.getMessage());
                    return Mono.just(joined);
                });
    }

    /**
     * 智能记忆提取 - 从对话中识别值得长期记住的信息。
     * <p>
     * 优先使用 LLM 按 7 种记忆类型结构化提取；模型不可用或返回无法解析时，
     * 退化为基于关键词的规则提取，保证基本可用。
     */
    public Mono<List<LongTermMemory>> extractMemoriesFromConversation(String userId, String conversationText) {
        return extractMemoriesFromConversation(userId, "default", conversationText);
    }

    public Mono<List<LongTermMemory>> extractMemoriesFromConversation(
            String userId, String tenantId, String conversationText) {

        log.info("Extracting memories from conversation for user: {}, tenant: {}", userId, tenantId);

        if (conversationText == null || conversationText.isBlank()) {
            return Mono.just(List.of());
        }

        return extractWithLLM(userId, tenantId, conversationText)
                .map(memories -> memories.isEmpty() ? extractWithRules(userId, tenantId, conversationText) : memories)
                .onErrorResume(e -> {
                    log.warn("LLM 记忆提取失败，回退到规则提取: {}", e.getMessage());
                    return Mono.just(extractWithRules(userId, tenantId, conversationText));
                });
    }

    /**
     * 基于 LLM 的结构化提取。
     */
    private Mono<List<LongTermMemory>> extractWithLLM(String userId, String tenantId, String conversationText) {
        String prompt = String.format(
                """
                请从以下对话中提取值得长期记住的用户信息。按 JSON 数组返回，每个元素包含：
                - type: PREFERENCE / FACT / EXPERIENCE / SKILL / GOAL / RELATIONSHIP / GENERAL
                - title: 不超过 20 字的短标题
                - content: 完整的记忆内容（陈述句，不要引用原文）
                - importance: 0-100 的整数，越稳定越重要取值越高
                - tags: 字符串数组，可为空

                只提取明确成立、且对未来对话有帮助的信息；没有可提取内容时返回 []。
                不要输出 JSON 以外的任何内容。

                对话内容：
                %s""",
                conversationText.length() > 6000 ? conversationText.substring(0, 6000) : conversationText);

        return providerRegistry
                .chat(ChatCompletionRequest.builder()
                        .model(properties.getLongTermMemory().getExtractionModel())
                        .messages(List.of(ChatMessage.builder()
                                .role("user")
                                .content(prompt)
                                .build()))
                        .temperature(0.2)
                        .build())
                .map(response ->
                        parseExtracted(response.getChoices().get(0).getMessage().getContent(), userId, tenantId));
    }

    /**
     * 解析模型返回的 JSON 数组；格式异常时返回空列表（由调用方回退）。
     */
    private List<LongTermMemory> parseExtracted(String content, String userId, String tenantId) {
        if (content == null || content.isBlank()) {
            return List.of();
        }
        try {
            String json = extractJsonArray(content);
            List<Map<String, Object>> items = objectMapper.readValue(json, new TypeReference<>() {});

            List<LongTermMemory> memories = new ArrayList<>();
            for (Map<String, Object> item : items) {
                String text = Objects.toString(item.get("content"), null);
                if (text == null || text.isBlank()) {
                    continue;
                }
                MemoryType type = parseType(Objects.toString(item.get("type"), null));
                int importance = item.get("importance") instanceof Number number ? number.intValue() : 60;
                @SuppressWarnings("unchecked")
                List<String> tags = item.get("tags") instanceof List<?> list
                        ? list.stream().map(Objects::toString).toList()
                        : List.of();

                memories.add(LongTermMemory.builder()
                        .userId(userId)
                        .tenantId(tenantId)
                        .type(type)
                        .title(Objects.toString(item.get("title"), type.name()))
                        .content(text)
                        .importance(Math.max(0, Math.min(100, importance)))
                        .source("conversation")
                        .tags(tags)
                        .build());
            }
            return memories;
        } catch (Exception e) {
            log.warn("解析记忆提取结果失败: {}", e.getMessage());
            return List.of();
        }
    }

    private String extractJsonArray(String content) {
        int start = content.indexOf('[');
        int end = content.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return content.substring(start, end + 1);
        }
        return content;
    }

    private MemoryType parseType(String raw) {
        if (raw == null || raw.isBlank()) {
            return MemoryType.GENERAL;
        }
        try {
            return MemoryType.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MemoryType.GENERAL;
        }
    }

    /**
     * 规则兜底提取：按关键词识别偏好与事实，仅在 LLM 不可用时使用。
     */
    private List<LongTermMemory> extractWithRules(String userId, String tenantId, String conversationText) {
        List<LongTermMemory> memories = new ArrayList<>();

        if (conversationText.contains("我喜欢") || conversationText.contains("我偏好")) {
            memories.add(LongTermMemory.builder()
                    .userId(userId)
                    .tenantId(tenantId)
                    .type(MemoryType.PREFERENCE)
                    .title("用户偏好")
                    .content(conversationText)
                    .importance(80)
                    .source("conversation-rule")
                    .build());
        }

        if (conversationText.contains("我的") || conversationText.contains("我是")) {
            memories.add(LongTermMemory.builder()
                    .userId(userId)
                    .tenantId(tenantId)
                    .type(MemoryType.FACT)
                    .title("用户信息")
                    .content(conversationText)
                    .importance(90)
                    .source("conversation-rule")
                    .build());
        }

        return memories;
    }

    /**
     * 构建元数据
     */
    private Map<String, Object> buildMetadata(LongTermMemory memory) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", memory.getUserId());
        metadata.put("tenantId", normalizeTenant(memory.getTenantId()));
        metadata.put("type", memory.getType().name());
        metadata.put("importance", memory.getImportance());
        metadata.put("category", memory.getCategory());
        metadata.put("createdAt", LocalDateTime.now().format(DATE_FORMATTER));

        if (memory.getExpiresAt() != null) {
            metadata.put("expiresAt", memory.getExpiresAt().format(DATE_FORMATTER));
        }

        return metadata;
    }

    /**
     * 将文档块转换为记忆
     */
    private LongTermMemory chunkToMemory(DocumentChunk chunk) {
        Map<String, Object> metadata = chunk.getMetadata() == null ? Map.of() : chunk.getMetadata();

        return LongTermMemory.builder()
                .id(chunk.getId())
                .userId(chunk.getDocumentId())
                .tenantId((String) metadata.getOrDefault("tenantId", "default"))
                .title(chunk.getTitle())
                .content(chunk.getContent())
                .type(MemoryType.valueOf((String) metadata.getOrDefault("type", "GENERAL")))
                .importance(((Number) metadata.getOrDefault("importance", 50)).intValue())
                .category((String) metadata.get("category"))
                .source(chunk.getSource())
                .tags(chunk.getTags())
                .score(chunk.getScore())
                .createdAt(parseDateTime((String) metadata.get("createdAt")))
                .expiresAt(parseDateTime((String) metadata.get("expiresAt")))
                .build();
    }

    private Map<String, Object> ownershipFilter(String userId, String tenantId) {
        Map<String, Object> filter = new HashMap<>();
        filter.put("userId", userId);
        filter.put("tenantId", normalizeTenant(tenantId));
        return filter;
    }

    private boolean isOwned(DocumentChunk chunk, String userId, String tenantId) {
        if (chunk == null || chunk.getMetadata() == null || userId == null) {
            return false;
        }
        return userId.equals(chunk.getDocumentId())
                && normalizeTenant(tenantId)
                        .equals(normalizeTenant((String) chunk.getMetadata().get("tenantId")));
    }

    private String normalizeTenant(String tenantId) {
        return tenantId == null || tenantId.isBlank() ? "default" : tenantId;
    }

    private LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw, DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取类型查询词
     */
    private String getTypeQuery(MemoryType type) {
        return switch (type) {
            case PREFERENCE -> "用户偏好和喜好";
            case FACT -> "用户基本信息和事实";
            case EXPERIENCE -> "用户经历和体验";
            case SKILL -> "用户技能和专长";
            case GOAL -> "用户目标和计划";
            case RELATIONSHIP -> "人际关系";
            default -> "一般信息";
        };
    }

    /** 集合名（当前实现统一落在 default 集合，保留常量以便后续按类型分集合）。 */
    /** 集合名：当前实现统一落在 default 集合，保留常量以便后续按类型分集合。 */
    static String collectionName() {
        return COLLECTION_NAME;
    }

    // ========== 数据类 ==========

    /**
     * 长期记忆
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LongTermMemory {
        /**
         * 记忆 ID
         */
        private String id;

        /**
         * 用户 ID
         */
        private String userId;

        /** 租户 ID；为空时按 default 处理。 */
        private String tenantId;

        /**
         * 记忆类型
         */
        private MemoryType type;

        /**
         * 标题
         */
        private String title;

        /**
         * 内容
         */
        private String content;

        /**
         * 重要性 (0-100)
         */
        @Builder.Default
        private int importance = 50;

        /**
         * 分类
         */
        private String category;

        /**
         * 来源
         */
        private String source;

        /**
         * 标签
         */
        private List<String> tags;

        /**
         * 创建时间
         */
        private LocalDateTime createdAt;

        /**
         * 过期时间（可选）
         */
        private LocalDateTime expiresAt;

        /**
         * 相似度分数（检索时使用）
         */
        private double score;

        /**
         * 是否已过期。
         */
        public boolean isExpired() {
            return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
        }
    }

    /**
     * 记忆摘要结果
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryResult {
        /** 摘要记忆的 ID（未生成时为空）。 */
        private String memoryId;

        /** 摘要正文。 */
        private String content;

        /** 被纳入摘要的记忆条数。 */
        private int summarizedCount;

        /** 被纳入摘要的原始记忆。 */
        private List<LongTermMemory> sources;
    }

    /**
     * 记忆类型
     */
    public enum MemoryType {
        /**
         * 用户偏好（喜好、习惯）
         */
        PREFERENCE,

        /**
         * 事实信息（姓名、职业、基本信息）
         */
        FACT,

        /**
         * 经历体验（过去的事件、经历）
         */
        EXPERIENCE,

        /**
         * 技能专长
         */
        SKILL,

        /**
         * 目标计划
         */
        GOAL,

        /**
         * 人际关系
         */
        RELATIONSHIP,

        /**
         * 一般信息
         */
        GENERAL
    }
}
