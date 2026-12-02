package com.easywing.platform.ai.rag;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import reactor.core.publisher.Mono;

/**
 * 向量存储接口 - 支持多种向量数据库
 */
public interface VectorStore {

    /**
     * 添加文档
     */
    Mono<String> addDocument(DocumentChunk chunk);

    /**
     * 批量添加文档
     */
    Mono<List<String>> addDocuments(List<DocumentChunk> chunks);

    /**
     * 搜索相似文档
     */
    Mono<List<DocumentChunk>> search(float[] queryEmbedding, int topK);

    /**
     * 搜索相似文档（带过滤条件）
     */
    Mono<List<DocumentChunk>> searchWithFilter(float[] queryEmbedding, int topK, Map<String, Object> filter);

    /**
     * 删除文档（按 documentId 删除其全部切片）
     */
    Mono<Void> deleteDocument(String documentId);

    /**
     * 按 metadata 过滤条件删除文档块。
     * <p>默认不支持，由具体实现覆写；用于同时限定用户与租户的批量清理。
     */
    default Mono<Long> deleteByFilter(Map<String, Object> filter) {
        return Mono.error(new UnsupportedOperationException("当前向量存储不支持按过滤条件删除"));
    }

    /**
     * 按切片 ID 删除单个文档块。
     * <p>默认不支持，由具体实现覆写；长期记忆的按条删除与原地更新依赖它。
     */
    default Mono<Boolean> deleteById(String chunkId) {
        return Mono.error(new UnsupportedOperationException("当前向量存储不支持按切片 ID 删除"));
    }

    /**
     * 按切片 ID 读取单个文档块。
     * <p>默认不支持，由具体实现覆写；长期记忆的重要性更新依赖它。
     */
    default Mono<Optional<DocumentChunk>> findById(String chunkId) {
        return Mono.error(new UnsupportedOperationException("当前向量存储不支持按切片 ID 读取"));
    }

    /**
     * 删除集合
     */
    Mono<Void> deleteCollection(String collectionName);

    /**
     * 创建集合
     */
    Mono<Void> createCollection(String collectionName, int dimension);

    /**
     * 检查集合是否存在
     */
    Mono<Boolean> collectionExists(String collectionName);
}
