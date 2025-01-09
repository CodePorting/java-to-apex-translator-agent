package com.aspose.java2apex.aiconverter.deepseek.apimodels;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AiModelMessage {
    @JsonProperty("content")
    private String content;

    @JsonProperty("role")
    private String role;

    // Constructor
    public AiModelMessage(String content, String role) {
        this.content = content;
        this.role = role;
    }

    // Getters and Setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
