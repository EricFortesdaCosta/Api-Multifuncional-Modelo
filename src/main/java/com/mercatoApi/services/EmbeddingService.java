package com.mercatoApi.services;

import java.util.List;

public interface EmbeddingService {

    /**
     * Gera embedding para um único texto.
     * 
     * @param text Texto para converter em vetor
     * @return Vetor de números (embedding)
     */
    List<Double> generateEmbedding(String text) throws Exception;

    /**
     * Gera embeddings para múltiplos textos em batch.
     * 
     * @param texts Lista de textos
     * @return Lista de vetores
     */
    List<List<Double>> generateEmbeddings(List<String> texts) throws Exception;

}
