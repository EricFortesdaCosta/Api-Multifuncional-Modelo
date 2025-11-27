package com.mercatoApi.http.dto;

import java.util.List;
import java.util.Objects;

public class ChatPromptDTO{
    private String sessionId;
    private List<MessageDTO> messages;
    private Double temperature;

    public String getSessionId(){
        return sessionId;
    }

    public void setSessionId(String sessionId){
        this.sessionId = sessionId;
    }

    public List<MessageDTO> getMessages(){
        return messages;
    }

    public void setMessages(List<MessageDTO> messages){
        this.messages = messages;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public void validate(){
        if (messages == null || messages.isEmpty()){
            throw new IllegalArgumentException("Menssagem Obrigatória");
        }
    }


public static class MessageDTO{
    private String role;    // "system" | "user" | "assistant"
    private String content;

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public void validate() {
            Objects.requireNonNull(role, "role obrigatória");
            Objects.requireNonNull(content, "content obrigatório");
        }
    }
}

