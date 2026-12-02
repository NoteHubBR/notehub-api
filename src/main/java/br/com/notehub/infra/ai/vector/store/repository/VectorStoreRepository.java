package br.com.notehub.infra.ai.vector.store.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class VectorStoreRepository {

    private final VectorStore vectorStore;

    public void saveAll(List<Document> documents) {
        if (documents.isEmpty()) return;
        vectorStore.add(documents);
    }

    public void deleteByNoteId(UUID noteId) {
        var b = new FilterExpressionBuilder();
        vectorStore.delete(b.eq("noteId", noteId.toString()).build());
    }

    public void deleteStaleChunks(UUID noteId, int keep) {
        var b = new FilterExpressionBuilder();
        vectorStore.delete(b.and(
                b.eq("noteId", noteId.toString()),
                b.gte("chunk", keep)
        ).build());
    }

    public List<Document> search(String query, int topK, double threshold) {
        return vectorStore.similaritySearch(SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(threshold)
                .build());
    }

}