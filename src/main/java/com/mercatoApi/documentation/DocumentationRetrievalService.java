package com.mercatoApi.documentation;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DocumentationRetrievalService {

    private final EmbeddedPdfRepository repository = new EmbeddedPdfRepository();

    public List<DocumentChunk> listarChunks(String docId) {
        return repository.listAll().stream()
                .filter(chunk -> chunk.getDocId().equalsIgnoreCase(docId))
                .sorted((a, b) -> Integer.compare(a.getChunkIndex(), b.getChunkIndex()))
                .toList();
    }

    public Optional<String> obterTextoManual(String docId) {
        List<DocumentChunk> chunks = listarChunks(docId);
        if (chunks.isEmpty()) {
            return Optional.empty();
        }
        String fullText = chunks.stream()
                .map(DocumentChunk::getText)
                .collect(Collectors.joining("\n\n"));
        return Optional.of(fullText);
    }
}
