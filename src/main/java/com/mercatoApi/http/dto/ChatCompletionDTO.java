package com.mercatoApi.http.dto;

import java.time.Instant;
import java.util.List;

public class ChatCompletionDTO{
    private String sessionId;
    private String model;
    private List<Choice> choices;
    private Usage usage;
    private Instant createdAt;
    private List<String> statusMessages;

    public List<String> getStatusMessages() { return statusMessages; }
    public void setStatusMessages(List<String> statusMessages) { this.statusMessages = statusMessages; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public List<Choice> getChoices() { return choices; }
    public void setChoices(List<Choice> choices) { this.choices = choices; }

    public Usage getUsage() { return usage; }
    public void setUsage(Usage usage) { this.usage = usage; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static class Choice {
        private int index;
        private ChatPromptDTO.MessageDTO message;
        private String finishReason;

        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }

        public ChatPromptDTO.MessageDTO getMessage() { return message; }
        public void setMessage(ChatPromptDTO.MessageDTO message) { this.message = message; }

        public String getFinishReason() { return finishReason; }
        public void setFinishReason(String finishReason) { this.finishReason = finishReason; }
    }

    public static class Usage {
        private int promptTokens;
        private int completionTokens;
        private int totalTokens;

        public int getPromptTokens() { return promptTokens; }
        public void setPromptTokens(int promptTokens) { this.promptTokens = promptTokens; }
        public int getCompletionTokens() { return completionTokens; }
        public void setCompletionTokens(int completionTokens) { this.completionTokens = completionTokens; }
        public int getTotalTokens() { return totalTokens; }
        public void setTotalTokens(int totalTokens) { this.totalTokens = totalTokens; }
    }
}
