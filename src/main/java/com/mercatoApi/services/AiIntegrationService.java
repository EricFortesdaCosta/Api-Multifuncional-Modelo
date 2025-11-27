package com.mercatoApi.services;

import okhttp3.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import com.mercatoApi.http.dto.ProjectCreateDTO;
import com.mercatoApi.config.EnvConfig;

public class AiIntegrationService {

    private final String apiKey = EnvConfig.aiApiKey();
    private final ObjectMapper mapper = new ObjectMapper();

    public ProjectCreateDTO createProjectFromText(String documentText, List<String> produtos) throws Exception {
        String prompt = buildPrompt(documentText, produtos);

        String model = EnvConfig.aiModel();
        String endpoint = EnvConfig.aiEndpoint();

        // Make API call to get AI response
        OkHttpClient client = new OkHttpClient();

        // Build the request body in OpenAI format
        String requestBody = String.format("""
                {
                    "model": "%s",
                    "messages": [
                        {
                            "role": "user",
                            "content": "%s"
                        }
                    ],
                    "temperature": 0.7
                }
                """, model, prompt.replace("\"", "\\\"").replace("\n", "\\n"));

        Request request = new Request.Builder()
                .url(endpoint)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody, MediaType.parse("application/json")))
                .build();

        // Execute the request and get response
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error details";
                throw new RuntimeException("AI API call failed: " + response.code() + " - " + errorBody);
            }

            String responseBody = response.body().string();

            // Parse OpenAI response to extract the content
            var jsonResponse = mapper.readTree(responseBody);
            String jsonDaResposta = jsonResponse
                    .get("choices")
                    .get(0)
                    .get("message")
                    .get("content")
                    .asText();

            // Parse the JSON response into ProjectCreateDTO
            return mapper.readValue(jsonDaResposta, ProjectCreateDTO.class);
        }
    }

    private String buildPrompt(String documentText, List<String> produtos) {
        String produtosFormatados = String.join(", ", produtos);

        return """
                Você é um assistente especialista em orçamentos.
                Analise o texto abaixo extraído de um documento:
                ---
                %s
                ---

                Aqui está a lista de produtos disponíveis no sistema:
                %s

                TAREFA:
                Identifique os produtos do texto que correspondem aos produtos do sistema.
                Retorne APENAS um JSON válido no formato abaixo, sem explicações:
                {
                    "nomeProjeto": "Nome sugerido",
                    "empresa": "Nome da empresa identificada",
                    "itensSelec": [10, 25, 30]
                }
                """.formatted(documentText, produtosFormatados);
    }

}
