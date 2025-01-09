package com.aspose.java2apex.aiconverter.openai.apimodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Arrays;
import java.util.List;

public class OpenAiModelRequest {
    @JsonProperty("model")
    private String model = "";

    @JsonProperty("messages")
    private List<AiModelMessage> messages = Arrays.asList();

    @JsonProperty("temperature")
    private float temperature = 0.2f;

    // Getters and Setters
    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<AiModelMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<AiModelMessage> messages) {
        this.messages = messages;
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }
}