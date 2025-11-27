package com.mercatoApi.services;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.mercatoApi.config.FirestoreProvider;
import com.mercatoApi.documentation.DocumentChunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Implementação do VectorStore usando Firestore.
 */
public class FirestoreVectorStore implements VectorStore {

    private static final String COLLECTION_NAME = "document_embeddings";
    private final Firestore firestore;

    public FirestoreVectorStore() {
        this.firestore = FirestoreProvider.get();
    }

    @Override
    public void store(DocumentChunk chunk, List<Double> embedding) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("docId", chunk.getDocId());
            data.put("title", chunk.getTitle());
            data.put("text", chunk.getText());
            data.put("chunkIndex", chunk.getChunkIndex());
            data.put("sourceUrl", chunk.getSourceUrl());
            data.put("updatedAt", chunk.getUpdatedAt());
            data.put("embedding", embedding);

            // ID único: docId + chunkIndex
            String documentId = chunk.getDocId() + "_" + chunk.getChunkIndex();

            firestore.collection(COLLECTION_NAME)
                    .document(documentId)
                    .set(data)
                    .get();

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Erro ao salvar no Firestore", e);
        }
    }

    @Override
    public List<ScoredChunk> search(List<Double> queryEmbedding, int limit) {
        try {
            // Busca todos os documentos
            List<QueryDocumentSnapshot> documents = firestore.collection(COLLECTION_NAME)
                    .get()
                    .get()
                    .getDocuments();

            List<ScoredChunk> results = new ArrayList<>();

            for (QueryDocumentSnapshot doc : documents) {
                @SuppressWarnings("unchecked")
                List<Double> embedding = (List<Double>) doc.get("embedding");

                if (embedding == null || embedding.isEmpty()) {
                    continue;
                }

                double similarity = cosineSimilarity(queryEmbedding, embedding);

                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocId(doc.getString("docId"));
                chunk.setTitle(doc.getString("title"));
                chunk.setText(doc.getString("text"));
                chunk.setChunkIndex(doc.getLong("chunkIndex").intValue());
                chunk.setSourceUrl(doc.getString("sourceUrl"));
                chunk.setEmbedding(embedding);

                results.add(new ScoredChunk(chunk, similarity));
            }

            // Ordena por similaridade (maior primeiro)
            results.sort((a, b) -> Double.compare(b.score(), a.score()));

            // Retorna os top N
            return results.subList(0, Math.min(limit, results.size()));

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Erro ao buscar no Firestore", e);
        }
    }

    @Override
    public void deleteByProject(String projectId) {
        try {
            // Busca todos os documentos do projeto
            List<QueryDocumentSnapshot> documents = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("docId", projectId)
                    .get()
                    .get()
                    .getDocuments();

            // Deleta cada documento
            for (QueryDocumentSnapshot doc : documents) {
                doc.getReference().delete().get();
            }

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Erro ao deletar do Firestore", e);
        }
    }

    /**
     * Calcula a similaridade de cosseno entre dois vetores.
     */
    private double cosineSimilarity(List<Double> a, List<Double> b) {
        if (a.size() != b.size()) {
            throw new IllegalArgumentException("Vetores devem ter o mesmo tamanho");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.size(); i++) {
            dotProduct += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}