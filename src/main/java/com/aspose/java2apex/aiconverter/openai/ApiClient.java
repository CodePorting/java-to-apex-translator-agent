package com.aspose.java2apex.aiconverter.openai;

import com.aspose.java2apex.aiconverter.openai.apimodels.ApiResponse;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.aspose.java2apex.Config;
import com.aspose.java2apex.aiconverter.openai.apimodels.AiModelMessage;
import com.aspose.java2apex.aiconverter.openai.apimodels.OpenAiModelRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.List;

public class ApiClient {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Config config;

    public ApiClient(Config config){
        this.config = config;
    }

    public ApiResponse askModel(List<AiModelMessage> messages) throws IOException {

        OpenAiModelRequest request = new OpenAiModelRequest();
        request.setModel(config.llmModel);
        request.setMessages(messages);
        request.setTemperature(config.temperature);

        String body = objectMapper.writeValueAsString(request);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(config.llmEndpointUrl);
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + config.apiKey);
            httpPost.setHeader("Content-Type", "application/json; charset=UTF-8");
            httpPost.setEntity(new StringEntity(body));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();

                if (statusCode == 429) {
                    // Handle rate limit
                    // return new ChatizeApiResponse(/* Retry logic */);
                }

                if (statusCode >= 200 && statusCode < 300) {
                    HttpEntity entity = response.getEntity();
                    String responseContent = EntityUtils.toString(entity, "UTF-8");
                    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return objectMapper.readValue(responseContent, ApiResponse.class);
                } else {
                    throw new IOException("HTTP error code: " + statusCode);
                }
            }
        }
    }
}
