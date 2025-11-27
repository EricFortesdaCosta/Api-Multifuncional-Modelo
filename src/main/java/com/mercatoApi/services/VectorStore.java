package com.mercatoApi.services;

import java.util.List;
import com.mercatoApi.documentation.DocumentChunk;

public interface VectorStore {

    void store(DocumentChunk documentChunk, List<Double> embedding) throws Exception;

    /**
     * Busca documentos similares ao vetor de consulta.
     * 
     * @param queryEmbedding Vetor da consulta
     * @param limit          Número máximo de resultados
     * @return Lista de chunks ordenados por similaridade
     */

    List<ScoredChunk> search(List<Double> queryEmbedding, int limit) throws Exception;

    void deleteByProject(String projectID) throws Exception;

    record ScoredChunk(DocumentChunk chunk, double score) {
    }
}
