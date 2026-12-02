package com.easywing.platform.ai.memory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.easywing.platform.ai.config.AiProperties;
import com.easywing.platform.ai.memory.LongTermMemoryManager.LongTermMemory;
import com.easywing.platform.ai.memory.LongTermMemoryManager.MemoryType;
import com.easywing.platform.ai.memory.LongTermMemoryManager.SummaryResult;
import com.easywing.platform.ai.model.ChatCompletionResponse;
import com.easywing.platform.ai.model.ChatMessage;
import com.easywing.platform.ai.provider.AiProviderRegistry;
import com.easywing.platform.ai.rag.DocumentChunk;
import com.easywing.platform.ai.rag.EmbeddingService;
import com.easywing.platform.ai.rag.InMemoryVectorStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

/**
 * {@link LongTermMemoryManager} 测试
 * <p>
 * 使用真实的 {@link InMemoryVectorStore} 验证「一条记忆一个切片」的存取、原地更新重要性、
 * 按条删除、过期过滤、LLM 提取与回退、以及记忆摘要写回等路径。
 */
class LongTermMemoryManagerTest {

    private LongTermMemoryManager manager;
    private InMemoryVectorStore vectorStore;
    private AiProviderRegistry providerRegistry;

    @BeforeEach
    void setUp() {
        vectorStore = new InMemoryVectorStore();
        providerRegistry = org.mockito.Mockito.mock(AiProviderRegistry.class);
        EmbeddingService embeddingService = org.mockito.Mockito.mock(EmbeddingService.class);
        // 确定性向量：同一文本得到同一向量，相似度检索可预期
        when(embeddingService.embed(any())).thenAnswer(invocation -> {
            String text = invocation.getArgument(0);
            return Mono.just(textVector(text));
        });

        manager = new LongTermMemoryManager(
                vectorStore, embeddingService, providerRegistry, new AiProperties(), new ObjectMapper());
    }

    @Test
    @DisplayName("保存后可按语义检索取回，字段与重要性一致")
    void savesAndRetrievesMemory() {
        String id = manager.save(memory("u1", MemoryType.PREFERENCE, "喜欢用 Java 写后端", 85, null))
                .block();

        assertThat(id).isNotBlank();

        List<LongTermMemory> found = manager.retrieve("u1", "偏好的编程语言", 5).block();

        assertThat(found).isNotEmpty();
        assertThat(found.get(0).getId()).isEqualTo(id);
        assertThat(found.get(0).getType()).isEqualTo(MemoryType.PREFERENCE);
        assertThat(found.get(0).getImportance()).isEqualTo(85);
        assertThat(found.get(0).getUserId()).isEqualTo("u1");
    }

    @Test
    @DisplayName("检索不会返回其他用户的记忆")
    void retrieveIsScopedToUser() {
        manager.save(memory("u1", MemoryType.FACT, "张三是一名后端工程师", 90, null)).block();
        manager.save(memory("u2", MemoryType.FACT, "李四是一名前端工程师", 90, null)).block();

        List<LongTermMemory> found = manager.retrieve("u1", "工程师", 10).block();

        assertThat(found).isNotEmpty();
        assertThat(found).allSatisfy(m -> assertThat(m.getUserId()).isEqualTo("u1"));
    }

    @Test
    @DisplayName("已过期的记忆不出现在检索结果中")
    void filtersExpiredMemories() {
        manager.save(memory(
                        "u1",
                        MemoryType.GOAL,
                        "下个月完成平台迁移",
                        70,
                        LocalDateTime.now().minusDays(1)))
                .block();
        String live = manager.save(memory(
                        "u1",
                        MemoryType.SKILL,
                        "熟悉 Spring WebFlux",
                        75,
                        LocalDateTime.now().plusDays(30)))
                .block();

        List<LongTermMemory> found = manager.retrieve("u1", "技能与目标", 10).block();

        assertThat(found).extracting(LongTermMemory::getId).containsExactly(live);
    }

    @Test
    @DisplayName("原地更新重要性并保留内容")
    void updatesImportanceInPlace() {
        String id = manager.save(memory("u1", MemoryType.FACT, "用户使用 macOS", 40, null))
                .block();

        Boolean updated = manager.updateImportance("u1", "default", id, 95).block();

        assertThat(updated).isTrue();
        assertThat(manager.retrieve("u1", "操作系统", 5).block()).singleElement().satisfies(m -> {
            assertThat(m.getImportance()).isEqualTo(95);
            assertThat(m.getContent()).isEqualTo("用户使用 macOS");
        });
    }

    @Test
    @DisplayName("更新不存在记忆的重要性返回 false")
    void updateImportanceReturnsFalseWhenMissing() {
        assertThat(manager.updateImportance("no-such-id", 80).block()).isFalse();
    }

    @Test
    @DisplayName("重要性被夹取到 0-100 区间")
    void clampsImportance() {
        String id =
                manager.save(memory("u1", MemoryType.GENERAL, "临时笔记", 50, null)).block();

        manager.updateImportance("u1", "default", id, 250).block();

        assertThat(manager.retrieve("u1", "笔记", 5).block())
                .singleElement()
                .extracting(LongTermMemory::getImportance)
                .isEqualTo(100);
    }

    @Test
    @DisplayName("跨用户或跨租户不能修改、删除记忆")
    void rejectsCrossTenantMemoryMutation() {
        String id =
                manager.save(memory("u1", MemoryType.FACT, "用户秘密", 80, null)).block();

        assertThat(manager.updateImportance("u2", "default", id, 10).block()).isFalse();
        assertThat(manager.updateImportance("u1", "other-tenant", id, 10).block())
                .isFalse();
        assertThat(manager.delete("u2", "default", id).block()).isFalse();
        assertThat(manager.delete("u1", "other-tenant", id).block()).isFalse();
        assertThat(manager.updateImportance("u1", "default", id, 90).block()).isTrue();
    }

    @Test
    @DisplayName("按条删除只影响目标记忆")
    void deletesSingleMemory() {
        String keep = manager.save(memory("u1", MemoryType.FACT, "用户所在城市是杭州", 70, null))
                .block();
        String drop = manager.save(memory("u1", MemoryType.GENERAL, "临时会议安排", 30, null))
                .block();

        Boolean deleted = manager.delete("u1", drop).block();

        assertThat(deleted).isTrue();
        assertThat(manager.retrieve("u1", "信息", 10).block())
                .extracting(LongTermMemory::getId)
                .containsExactly(keep);
    }

    @Test
    @DisplayName("清除用户全部记忆")
    void clearsAllUserMemories() {
        manager.save(memory("u1", MemoryType.FACT, "记忆 A", 60, null)).block();
        manager.save(memory("u1", MemoryType.PREFERENCE, "记忆 B", 60, null)).block();
        String other =
                manager.save(memory("u2", MemoryType.FACT, "他人记忆", 60, null)).block();

        manager.clearUserMemories("u1").block();

        assertThat(manager.retrieve("u1", "记忆", 10).block()).isEmpty();
        assertThat(manager.retrieve("u2", "记忆", 10).block())
                .extracting(LongTermMemory::getId)
                .containsExactly(other);
    }

    @Test
    @DisplayName("LLM 返回结构化记忆时按类型解析")
    void extractsMemoriesWithLLM() {
        when(providerRegistry.chat(any()))
                .thenReturn(
                        Mono.just(
                                llm(
                                        """
                以下是提取结果：
                [
                  {"type":"FACT","title":"职业","content":"用户是一名后端开发工程师","importance":90,"tags":["职业"]},
                  {"type":"PREFERENCE","title":"技术栈","content":"用户偏好使用 PostgreSQL","importance":75,"tags":[]},
                  {"type":"NOT_A_TYPE","title":"兜底","content":"用户养了一只猫","importance":60}
                ]
                """)));

        List<LongTermMemory> extracted = manager.extractMemoriesFromConversation("u1", "我是后端开发，喜欢用 PostgreSQL，我养了只猫")
                .block();

        assertThat(extracted).hasSize(3);
        assertThat(extracted.get(0).getType()).isEqualTo(MemoryType.FACT);
        assertThat(extracted.get(0).getImportance()).isEqualTo(90);
        assertThat(extracted.get(0).getTags()).containsExactly("职业");
        assertThat(extracted.get(1).getType()).isEqualTo(MemoryType.PREFERENCE);
        // 无法识别的类型归为 GENERAL
        assertThat(extracted.get(2).getType()).isEqualTo(MemoryType.GENERAL);
        assertThat(extracted).allSatisfy(m -> assertThat(m.getUserId()).isEqualTo("u1"));
    }

    @Test
    @DisplayName("LLM 未提取到内容时回退到规则提取")
    void fallsBackToRulesWhenLLMReturnsNothing() {
        when(providerRegistry.chat(any())).thenReturn(Mono.just(llm("[]")));

        List<LongTermMemory> extracted =
                manager.extractMemoriesFromConversation("u1", "我喜欢打篮球，我是上海人").block();

        assertThat(extracted).isNotEmpty();
        assertThat(extracted).anySatisfy(m -> {
            assertThat(m.getType()).isEqualTo(MemoryType.PREFERENCE);
            assertThat(m.getSource()).isEqualTo("conversation-rule");
        });
    }

    @Test
    @DisplayName("LLM 调用失败时回退到规则提取")
    void fallsBackToRulesWhenLLMFails() {
        when(providerRegistry.chat(any())).thenReturn(Mono.error(new IllegalStateException("provider down")));

        List<LongTermMemory> extracted =
                manager.extractMemoriesFromConversation("u1", "我偏好深色主题").block();

        assertThat(extracted).isNotEmpty();
        assertThat(extracted.get(0).getType()).isEqualTo(MemoryType.PREFERENCE);
    }

    @Test
    @DisplayName("对话为空时不提取任何记忆")
    void extractsNothingFromBlankConversation() {
        assertThat(manager.extractMemoriesFromConversation("u1", "  ").block()).isEmpty();
    }

    @Test
    @DisplayName("记忆摘要生成后作为新记忆写回")
    void summarizesIntoNewMemory() {
        manager.save(memory("u1", MemoryType.FACT, "用户是后端工程师", 90, null)).block();
        manager.save(memory("u1", MemoryType.PREFERENCE, "用户偏好 PostgreSQL", 80, null))
                .block();
        when(providerRegistry.chat(any())).thenReturn(Mono.just(llm("用户是后端工程师，技术栈偏好 PostgreSQL。")));

        SummaryResult result = manager.summarizeMemories("u1", null).block();

        assertThat(result).isNotNull();
        assertThat(result.getSummarizedCount()).isEqualTo(2);
        assertThat(result.getContent()).contains("后端工程师");
        assertThat(result.getMemoryId()).isNotBlank();

        // 摘要本身已入库，可被再次检索
        assertThat(manager.retrieve("u1", "工程师 偏好", 10).block())
                .anySatisfy(m -> assertThat(m.getContent()).contains("后端工程师"));
    }

    @Test
    @DisplayName("无记忆时摘要返回空结果且不写库")
    void summarizesNothingWhenEmpty() {
        SummaryResult result = manager.summarizeMemories("empty-user", null).block();

        assertThat(result).isNotNull();
        assertThat(result.getSummarizedCount()).isZero();
        assertThat(result.getMemoryId()).isNull();
    }

    @Test
    @DisplayName("按类型检索命中对应类型")
    void retrievesByType() {
        manager.save(memory("u1", MemoryType.GOAL, "用户希望三个月内上线平台", 85, null)).block();
        manager.save(memory("u1", MemoryType.FACT, "用户所在城市是杭州", 70, null)).block();

        List<LongTermMemory> goals =
                manager.retrieveByType("u1", MemoryType.GOAL, 5).block();

        assertThat(goals).isNotEmpty();
        assertThat(goals).allSatisfy(m -> assertThat(m.getType()).isEqualTo(MemoryType.GOAL));
    }

    @Test
    @DisplayName("向量存储支持按 ID 读取与删除")
    void vectorStoreSupportsIdOperations() {
        DocumentChunk chunk = DocumentChunk.builder()
                .id("chunk-1")
                .documentId("doc-1")
                .content("内容")
                .embedding(textVector("内容"))
                .metadata(java.util.Map.of("userId", "u1"))
                .build();

        vectorStore.addDocument(chunk).block();

        Optional<DocumentChunk> loaded = vectorStore.findById("chunk-1").block();
        assertThat(loaded).isPresent();
        assertThat(vectorStore.findById("missing").block()).isEmpty();

        assertThat(vectorStore.deleteById("chunk-1").block()).isTrue();
        assertThat(vectorStore.deleteById("chunk-1").block()).isFalse();
    }

    private static LongTermMemory memory(
            String userId, MemoryType type, String content, int importance, LocalDateTime expiresAt) {
        return LongTermMemory.builder()
                .userId(userId)
                .type(type)
                .title(content.length() > 12 ? content.substring(0, 12) : content)
                .content(content)
                .importance(importance)
                .source("test")
                .expiresAt(expiresAt)
                .build();
    }

    /** 由文本生成的确定性向量（32 维），用于让相似度检索在测试中可预期。 */
    private static float[] textVector(String text) {
        float[] vector = new float[32];
        String safe = text == null ? "" : text;
        for (int i = 0; i < safe.length(); i++) {
            vector[Math.floorMod(safe.charAt(i), vector.length)] += 1f;
        }
        return vector;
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
}
