package com.easywing.platform.ai.rag;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class InMemoryVectorStoreConcurrencyTest {

    @Test
    void supportsConcurrentWritesReadsAndDeletes() throws Exception {
        InMemoryVectorStore store = new InMemoryVectorStore();
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Void>> tasks = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                int tenant = t;
                tasks.add(() -> {
                    for (int i = 0; i < 200; i++) {
                        String id = "chunk-" + tenant + "-" + i;
                        store.addDocument(chunk(id, "doc-" + tenant, tenant)).block();
                        if (i % 3 == 0) {
                            store.searchWithFilter(new float[] {1f}, 20, Map.of("tenant", tenant))
                                    .block();
                        }
                        if (i % 5 == 0) {
                            store.deleteById(id).block();
                        }
                    }
                    return null;
                });
            }

            List<Future<Void>> futures = executor.invokeAll(tasks);
            for (Future<Void> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }

            List<DocumentChunk> remaining = store.search(new float[] {1f}, 2000).block();
            assertThat(remaining).hasSize(8 * 160);
            assertThat(remaining).allSatisfy(chunk -> assertThat(chunk.getId()).isNotBlank());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void duplicateIdUpsertsInsteadOfCreatingDuplicates() {
        InMemoryVectorStore store = new InMemoryVectorStore();
        store.addDocument(chunk("same", "doc-1", 1)).block();
        DocumentChunk replacement = chunk("same", "doc-2", 2);
        store.addDocument(replacement).block();

        List<DocumentChunk> result = store.search(new float[] {1f}, 10).block();
        assertThat(result).singleElement().satisfies(chunk -> {
            assertThat(chunk.getDocumentId()).isEqualTo("doc-2");
            assertThat(chunk.getMetadata()).containsEntry("tenant", 2);
        });
    }

    @Test
    void searchDoesNotMutateStoredScore() {
        InMemoryVectorStore store = new InMemoryVectorStore();
        store.addDocument(chunk("a", "doc", 1)).block();

        store.search(new float[] {1f}, 1).block();
        DocumentChunk stored = store.findById("a").block().orElseThrow();
        assertThat(stored.getScore()).isZero();
    }

    @Test
    void storedAndReturnedChunksAreDefensiveCopies() {
        InMemoryVectorStore store = new InMemoryVectorStore();
        DocumentChunk input = chunk("a", "doc", 1);
        input.setMetadata(new java.util.HashMap<>(input.getMetadata()));
        store.addDocument(input).block();
        input.setContent("mutated-input");
        input.getMetadata().put("tenant", 99);

        DocumentChunk loaded = store.findById("a").block().orElseThrow();
        assertThat(loaded.getContent()).isEqualTo("content-a");
        assertThat(loaded.getMetadata()).containsEntry("tenant", 1);

        loaded.setContent("mutated-load");
        loaded.getMetadata().put("tenant", 88);
        DocumentChunk reloaded = store.findById("a").block().orElseThrow();
        assertThat(reloaded.getContent()).isEqualTo("content-a");
        assertThat(reloaded.getMetadata()).containsEntry("tenant", 1);
    }

    private static DocumentChunk chunk(String id, String documentId, int tenant) {
        return DocumentChunk.builder()
                .id(id)
                .documentId(documentId)
                .content("content-" + id)
                .embedding(new float[] {1f})
                .metadata(Map.of("tenant", tenant))
                .build();
    }
}
