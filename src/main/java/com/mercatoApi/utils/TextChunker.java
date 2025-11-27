package com.mercatoApi.utils;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class TextChunker {

    private static final int DEFAULT_CHUNK_SIZE = 1000;
    private static final int DEFAULT_OVERLAP = 200;

    /**
     * Divide um texto em chunks de tamanho fixo com sobreposição.
     * 
     * @param text      Texto a ser dividido
     * @param chunkSize Tamanho do chunk em palavras
     * @param overlap   Número de palavras de sobreposição entre chunks
     * @return Lista de chunks
     */

    public static List<String> splitIntoChunks(String text, int chunkSize, int overlap) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        String[] words = text.split("\\s+");
        List<String> chunks = new ArrayList<>();

        if (words.length <= chunkSize) {
            // Texto pequeno, retorna como um único chunk
            return List.of(text.trim());
        }

        int start = 0;
        while (start < words.length) {
            int end = Math.min(start + chunkSize, words.length);
            String chunk = String.join(" ", Arrays.copyOfRange(words, start, end));
            chunks.add(chunk.trim());

            // Próximo chunk começa com sobreposição
            start += (chunkSize - overlap);

            // Evita chunks muito pequenos no final
            if (start < words.length && (words.length - start) < overlap) {
                break;
            }
        }

        return chunks;
    }

    /**
     * Divide um texto em chunks usando tamanho padrão (500 palavras).
     */
    public static List<String> splitIntoChunks(String text) {
        return splitIntoChunks(text, DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP);
    }

    /**
     * Estima o número de tokens em um texto (aproximado).
     * OpenAI usa ~1.3 palavras por token em média.
     */
    public static int estimateTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        int words = text.split("\\s+").length;
        return (int) (words / 1.3);
    }
}
