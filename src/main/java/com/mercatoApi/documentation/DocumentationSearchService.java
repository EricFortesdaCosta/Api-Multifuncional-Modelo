package com.mercatoApi.documentation;

import java.util.ArrayList;
import java.util.List;

import com.mercatoApi.http.dto.ChatPromptDTO;
import com.mercatoApi.services.EmbeddingService;
import com.mercatoApi.services.OpenAIEmbeddingService;
import com.mercatoApi.services.VectorStore;
import com.mercatoApi.services.FirestoreVectorStore;
 
public class DocumentationSearchService {

    private static final int DEFAULT_LIMIT = 3;
    private final EmbeddingService embeddingService = new OpenAIEmbeddingService();
    private final VectorStore vectorStore = new FirestoreVectorStore();
    private final EmbeddedPdfRepository repository = new EmbeddedPdfRepository();
    private final DocumentationIngestionService ingestionService = DocumentationIngestionService.getInstance();

    /**
     * Busca documentos por similaridade semântica usando embeddings.
     */
    public List<SearchResult> buscarContexto(ChatPromptDTO prompt, int limit) {
        if (limit <= 0)
            limit = DEFAULT_LIMIT;

        try {
            // Extrai a última mensagem do usuário
            String query = extractUserQuery(prompt);

            // Gera embedding da consulta
            List<Double> queryEmbedding = embeddingService.generateEmbedding(query);

            // Busca documentos similares
            List<VectorStore.ScoredChunk> results = vectorStore.search(queryEmbedding, limit);

            // Converte para SearchResult
            List<SearchResult> searchResults = new ArrayList<>();
            for (VectorStore.ScoredChunk scored : results) {
                searchResults.add(new SearchResult(scored.chunk(), scored.score()));
            }

            return searchResults;

        } catch (Exception e) {
            System.err.println("Erro na busca semântica: " + e.getMessage());
            // Fallback: retorna documentos mais recentes
            return fallbackSearch(limit);
        }
    }

    private String extractUserQuery(ChatPromptDTO prompt) {
        if (prompt.getMessages() == null || prompt.getMessages().isEmpty()) {
            return "";
        }
        // Pega a última mensagem do usuário
        return prompt.getMessages().get(prompt.getMessages().size() - 1).getContent();
    }

    private List<SearchResult> fallbackSearch(int limit) {
        List<DocumentChunk> docs = new ArrayList<>(ingestionService.listDynamicChunks());
        docs.addAll(repository.listAll());

        List<SearchResult> results = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, docs.size()); i++) {
            DocumentChunk chunk = docs.get(i);
            results.add(new SearchResult(chunk, 1.0 - (i * 0.1)));
        }
        return results;
    }

    public List<SearchResult> buscarContexto(ChatPromptDTO prompt) {
        return buscarContexto(prompt, DEFAULT_LIMIT);
    }
}