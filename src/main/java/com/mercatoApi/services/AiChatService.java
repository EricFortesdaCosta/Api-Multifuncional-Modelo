package com.mercatoApi.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.mercatoApi.config.EnvConfig;
import com.mercatoApi.http.dto.ChatCompletionDTO;
import com.mercatoApi.http.dto.ChatPromptDTO;
import okhttp3.*;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AiChatService {
    private static final ObjectMapper MAPPER = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private final OkHttpClient http = new OkHttpClient();

    public ChatCompletionDTO completar(ChatPromptDTO prompt) throws IOException {
        prompt.validate();

        Map<String, Object> payload = montarPayload(prompt);
        RequestBody body = RequestBody.create(
                MAPPER.writeValueAsString(payload),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(EnvConfig.aiEndpoint())
                .header("Authorization", "Bearer " + EnvConfig.aiApiKey())
                .header("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "";
                throw new IOException("Chamada IA falhou: HTTP " + response.code() + " - " + errorBody);
            }
            Map<String, Object> raw = MAPPER.readValue(
                    response.body().string(),
                    new TypeReference<Map<String, Object>>() {}
            );
            return adaptarResposta(raw, prompt);
        }
    }

    private Map<String, Object> montarPayload(ChatPromptDTO prompt) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", EnvConfig.aiModel());

        payload.put("messages", prompt.getMessages().stream()
                .map(m -> Map.of("role", m.getRole(), "content", m.getContent()))
                .toList());

        if (prompt.getTemperature() != null) {
            payload.put("temperature", prompt.getTemperature());
        }

        return payload;
    }

    private ChatCompletionDTO adaptarResposta(Map<String, Object> raw, ChatPromptDTO prompt) {
        ChatCompletionDTO dto = new ChatCompletionDTO();
        dto.setModel((String) raw.getOrDefault("model", EnvConfig.aiModel()));
        dto.setCreatedAt(Instant.ofEpochSecond(((Number) raw.getOrDefault("created", Instant.now().getEpochSecond())).longValue()));

        List<Map<String, Object>> choices = (List<Map<String, Object>>) raw.get("choices");
        if (choices != null) {
            dto.setChoices(choices.stream().map(choice -> {
                ChatCompletionDTO.Choice c = new ChatCompletionDTO.Choice();
                c.setIndex(((Number) choice.getOrDefault("index", 0)).intValue());
                Map<String, Object> message = (Map<String, Object>) choice.get("message");
                if (message != null) {
                    ChatPromptDTO.MessageDTO msg = new ChatPromptDTO.MessageDTO();
                    msg.setRole((String) message.get("role"));
                    msg.setContent((String) message.get("content"));
                    c.setMessage(msg);
                }
                c.setFinishReason((String) choice.get("finish_reason"));
                return c;
            }).toList());
        }

        Map<String, Object> usage = (Map<String, Object>) raw.get("usage");
        if (usage != null) {
            ChatCompletionDTO.Usage u = new ChatCompletionDTO.Usage();
            u.setPromptTokens(((Number) usage.getOrDefault("prompt_tokens", 0)).intValue());
            u.setCompletionTokens(((Number) usage.getOrDefault("completion_tokens", 0)).intValue());
            u.setTotalTokens(((Number) usage.getOrDefault("total_tokens", 0)).intValue());
            dto.setUsage(u);
        }

        return dto;
    }
}