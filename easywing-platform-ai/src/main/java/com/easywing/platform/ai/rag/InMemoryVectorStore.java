package com.easywing.platform.ai.rag;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 内存向量存储 - 用于开发和测试
 * 生产环境应使用 Milvus、Pinecone 等
 */
@Slf4j
@Component
public class InMemoryVectorStore implements VectorStore {

    private final Map<String, Collection> collections = new ConcurrentHashMap<>();

    @Override
    public Mono<String> addDocument(DocumentChunk chunk) {
        String collectionName = "default";
        Collection collection = collections.computeIfAbsent(
                collectionName, k -> new Collection(collectionName, 1536)); // OpenAI embedding dimension

        DocumentChunk stored = copyChunk(chunk);
        collection.addChunk(stored);
        log.debug("Added document chunk: {}", chunk.getId());
        return Mono.just(chunk.getId());
    }

    @Override
    public Mono<List<String>> addDocuments(List<DocumentChunk> chunks) {
        return reactor.core.publisher.Flux.fromIterable(chunks)
                .flatMap(this::addDocument)
                .collectList();
    }

    @Override
    public Mono<List<DocumentChunk>> search(float[] queryEmbedding, int topK) {
        return searchWithFilter(queryEmbedding, topK, null);
    }

    @Override
    public Mono<List<DocumentChunk>> searchWithFilter(float[] queryEmbedding, int topK, Map<String, Object> filter) {

        String collectionName = "default";
        Collection collection = collections.get(collectionName);

        if (collection == null) {
            log.warn("Collection not found: {}", collectionName);
            return Mono.just(List.of());
        }

        List<DocumentChunk> results = collection.getChunks().stream()
                .map(chunk -> {
                    double similarity = cosineSimilarity(queryEmbedding, chunk.getEmbedding());
                    DocumentChunk scored = copyChunk(chunk);
                    scored.setScore(similarity);
                    return scored;
                })
                .filter(chunk -> filter == null || matchesFilter(chunk, filter))
                .sorted(Comparator.comparingDouble(DocumentChunk::getScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());

        log.info("Vector search found {} results (topK={})", results.size(), topK);
        return Mono.just(results);
    }

    @Override
    public Mono<Void> deleteDocument(String documentId) {
        collections
                .values()
                .forEach(collection ->
                        collection.removeIf(chunk -> chunk.getDocumentId().equals(documentId)));
        log.info("Deleted document: {}", documentId);
        return Mono.empty();
    }

    @Override
    public Mono<Long> deleteByFilter(Map<String, Object> filter) {
        if (filter == null || filter.isEmpty()) {
            return Mono.just(0L);
        }
        long[] removed = {0L};
        collections
                .values()
                .forEach(collection -> removed[0] += collection.removeIf(chunk -> matchesFilter(chunk, filter)));
        return Mono.just(removed[0]);
    }

    /**
     * 按切片 ID 删除。
     * <p>{@link #deleteDocument(String)} 按 documentId 删除整篇文档的切片，
     * 长期记忆等「一条记忆一片」的场景需要按条删除，因此单独提供此方法。
     */
    @Override
    public Mono<Boolean> deleteById(String chunkId) {
        if (chunkId == null) {
            return Mono.just(false);
        }
        boolean removed = collections.values().stream().anyMatch(collection -> collection.removeById(chunkId));
        log.debug("Delete chunk by id {}: {}", chunkId, removed);
        return Mono.just(removed);
    }

    @Override
    public Mono<Optional<DocumentChunk>> findById(String chunkId) {
        if (chunkId == null) {
            return Mono.just(Optional.empty());
        }
        return Mono.just(collections.values().stream()
                .flatMap(collection -> collection.getChunks().stream())
                .filter(chunk -> chunkId.equals(chunk.getId()))
                .findFirst()
                .map(InMemoryVectorStore::copyChunk));
    }

    @Override
    public Mono<Void> deleteCollection(String collectionName) {
        collections.remove(collectionName);
        log.info("Deleted collection: {}", collectionName);
        return Mono.empty();
    }

    @Override
    public Mono<Void> createCollection(String collectionName, int dimension) {
        collections.put(collectionName, new Collection(collectionName, dimension));
        log.info("Created collection: {} with dimension: {}", collectionName, dimension);
        return Mono.empty();
    }

    @Override
    public Mono<Boolean> collectionExists(String collectionName) {
        return Mono.just(collections.containsKey(collectionName));
    }

    private static DocumentChunk copyChunk(DocumentChunk chunk) {
        return DocumentChunk.builder()
                .id(chunk.getId())
                .documentId(chunk.getDocumentId())
                .title(chunk.getTitle())
                .content(chunk.getContent())
                .embedding(
                        chunk.getEmbedding() == null
                                ? null
                                : chunk.getEmbedding().clone())
                .metadata(chunk.getMetadata() == null ? null : new HashMap<>(chunk.getMetadata()))
                .score(chunk.getScore())
                .chunkIndex(chunk.getChunkIndex())
                .createdAt(chunk.getCreatedAt())
                .source(chunk.getSource())
                .tags(chunk.getTags() == null ? null : new ArrayList<>(chunk.getTags()))
                .build();
    }

    /**
     * 计算余弦相似度
     */
    private double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 检查是否匹配过滤条件
     */
    private boolean matchesFilter(DocumentChunk chunk, Map<String, Object> filter) {
        if (filter == null || filter.isEmpty()) {
            return true;
        }

        Map<String, Object> metadata = chunk.getMetadata();
        if (metadata == null) {
            return false;
        }

        for (Map.Entry<String, Object> entry : filter.entrySet()) {
            Object value = metadata.get(entry.getKey());
            if (!Objects.equals(value, entry.getValue())) {
                return false;
            }
        }

        return true;
    }

    /**
     * 集合类
     */
    private static class Collection {
        private final String name;
        private final int dimension;
        private final Map<String, DocumentChunk> chunks = new ConcurrentHashMap<>();

        public Collection(String name, int dimension) {
            this.name = name;
            this.dimension = dimension;
        }

        public void addChunk(DocumentChunk chunk) {
            chunks.put(chunk.getId(), chunk);
        }

        public boolean removeById(String chunkId) {
            return chunks.remove(chunkId) != null;
        }

        public long removeIf(java.util.function.Predicate<DocumentChunk> predicate) {
            long[] removed = {0L};
            chunks.values().removeIf(chunk -> {
                if (predicate.test(chunk)) {
                    removed[0]++;
                    return true;
                }
                return false;
            });
            return removed[0];
        }

        public List<DocumentChunk> getChunks() {
            return List.copyOf(chunks.values());
        }
    }
}
