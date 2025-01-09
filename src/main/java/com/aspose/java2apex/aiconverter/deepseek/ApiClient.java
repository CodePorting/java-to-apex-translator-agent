package com.aspose.java2apex.aiconverter.deepseek;

import com.aspose.java2apex.aiconverter.deepseek.apimodels.AiModelMessage;
import com.aspose.java2apex.aiconverter.deepseek.apimodels.DeepSeekModelRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.aspose.java2apex.Config;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiClient {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Config config;

    public ApiClient(Config config){
        this.config = config;
    }

    public String askModel(List<AiModelMessage> messages) throws IOException {

        DeepSeekModelRequest request = new DeepSeekModelRequest();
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

                if (statusCode >= 200 && statusCode < 300) {
                    HttpEntity entity = response.getEntity();
                    String responseContent = EntityUtils.toString(entity, "UTF-8");
                    return parseResponse(responseContent);
                } else {
                    throw new IOException("HTTP error code: " + statusCode);
                }
            }
        }
    }

    String parseResponse(String jsonData){
        String regex = "\"role\":\"assistant\",\"content\":\"(.*?)\"";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(jsonData);

        List<String> contents = new ArrayList<>();
        while (matcher.find()) {
            contents.add(matcher.group(1));
        }
        return String.join("", contents);
    }
}
