package com.aspose.java2apex;

import com.aspose.java2apex.exceptions.ConfigurationValidationException;

import java.io.*;
import java.util.Properties;

public class Config {
    private Properties properties;
    public Config() throws ConfigurationValidationException, IOException {
        properties = new Properties();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("app.properties");
        if (inputStream != null) {
            properties.load(inputStream);
        } else {
            throw new FileNotFoundException("Property file 'app.properties' not found in the classpath");
        }

        SFUserName = properties.getProperty("SFUserName");
        sourcePath = properties.getProperty("sourcePath");
        targetPath = properties.getProperty("targetPath");
        projectName = properties.getProperty("projectName");
        projectNamespace = properties.getProperty("projectNamespace");
        llmEndpointUrl = properties.getProperty("llmEndpointUrl");
        apiKey = properties.getProperty("apiKey");
        llmModel = properties.getProperty("llmModel");
        temperature = Float.parseFloat(properties.getProperty("temperature"));
        maxRetryCount = Integer.parseInt(properties.getProperty("maxRetryCount"));

        validate();
    }

    public  String SFUserName;
    public  String sourcePath;
    public  String targetPath;
    public  String projectName;
    public  String projectNamespace;
    public  String llmEndpointUrl;
    public  String apiKey;
    public  String llmModel;
    public  float temperature;
    public int maxRetryCount;



    private void validate() throws ConfigurationValidationException {
        if (SFUserName == null) {
            throw new ConfigurationValidationException("SFUserName not set. Adjust app.properties.");
        }
        if (sourcePath == null || !new File(sourcePath).exists()) {
            throw new ConfigurationValidationException("sourcePath not exists. Adjust app.properties.");
        }
        if (targetPath == null || targetPath.trim().isEmpty()) {
            throw new ConfigurationValidationException("targetPath not set. Adjust app.properties.");
        }
        if (llmEndpointUrl == null || llmEndpointUrl.trim().isEmpty()) {
            throw new ConfigurationValidationException("LLM endpointUrl not set. Adjust app.properties.");
        }
        if (llmModel == null || llmModel.trim().isEmpty()) {
            throw new ConfigurationValidationException("llmModel not set. Adjust app.properties.");
        }
    }
}
