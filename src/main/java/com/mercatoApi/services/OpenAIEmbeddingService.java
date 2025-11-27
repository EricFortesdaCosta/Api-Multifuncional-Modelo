package com.mercatoApi.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Implementação do serviço de embedding usando a API do OpenAI.
 */
public class OpenAIEmbeddingService implements EmbeddingService {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final OkHttpClient client;
    private final String apiKey;
    private final String model;
    private final String endpoint;

    public OpenAIEmbeddingService() {
        this.client = new OkHttpClient();

        // Carregar do .env
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        this.apiKey = dotenv.get("AI_API_KEY");
        this.model = dotenv.get("EMBEDDING_MODEL", "text-embedding-3-small");
        this.endpoint = dotenv.get("EMBEDDING_ENDPOINT", "https://api.openai.com/v1/embeddings");

        // DEBUG: Ver o que foi carregado
        System.out.println(
                "🔑 DEBUG - API Key carregada: " + (apiKey != null ? apiKey.substring(0, 20) + "..." : "NULL"));
        System.out.println("🔑 DEBUG - Model: " + model);
        System.out.println("🔑 DEBUG - Endpoint: " + endpoint);

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("AI_API_KEY nao foi configurada");
        }
    }

    @Override
    public List<Double> generateEmbedding(String text) throws Exception {
        List<List<Double>> embeddings = generateEmbeddings(List.of(text));
        return embeddings.get(0);
    }

    @Override
    public List<List<Double>> generateEmbeddings(List<String> texts) throws Exception {
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "input", texts);

        RequestBody body = RequestBody.create(
                MAPPER.writeValueAsBytes(requestBody),
                MediaType.parse("application/json"));

        Request request = new Request.Builder().url(endpoint)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Erro ao gerar embedding: " + response);
            }

            String responseBody = response.body().string();
            JsonNode responseJson = MAPPER.readTree(responseBody);
            JsonNode dataNode = responseJson.get("data");

            List<List<Double>> embeddings = new ArrayList<>();
            for (JsonNode item : dataNode) {
                JsonNode embeddingNode = item.get("embedding");
                List<Double> embedding = new ArrayList<>();
                for (JsonNode value : embeddingNode) {
                    embedding.add(value.asDouble());
                }
                embeddings.add(embedding);
            }
            return embeddings;
        }
    }

}
