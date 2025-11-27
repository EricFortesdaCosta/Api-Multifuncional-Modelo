package com.mercatoApi.services;

import com.mercatoApi.documentation.DocumentChunk;

import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryVectorStore implements VectorStore {
    private final Map<String, StoredVector> vectors = new ConcurrentHashMap<>();

    @Override
    public void store(DocumentChunk chunk, List<Double> embedding) {
        vectors.put(chunk.getChunkId(), new StoredVector(chunk, embedding));
    }

    @Override
    public List<ScoredChunk> search(List<Double> queryEmbedding, int limit) {
        return vectors.values().stream()
                .map(stored -> new ScoredChunk(
                        stored.chunk,
                        cosineSimilarity(queryEmbedding, stored.embedding)))
                .sorted((a, b) -> Double.compare(b.score(), a.score()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByProject(String projectId) {
        vectors.entrySet().removeIf(entry -> entry.getKey().startsWith(projectId + ":"));
    }

    /**
     * Calcula similaridade de cosseno entre dois vetores.
     * Retorna valor entre 0.0 (nada similar) e 1.0 (idêntico).
     */
    private double cosineSimilarity(List<Double> a, List<Double> b) {
        if (a.size() != b.size()) {
            throw new IllegalArgumentException("Vetores com tamanhos diferentes");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.size(); i++) {
            dotProduct += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private record StoredVector(DocumentChunk chunk, List<Double> embedding) {
    }
}
