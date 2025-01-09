package com.aspose.java2apex.aiconverter.deepseek.apimodels;

import com.aspose.java2apex.aiconverter.openai.apimodels.Choice;
import com.aspose.java2apex.aiconverter.openai.apimodels.Usage;

public class ApiResponse {
    public String id;
    public String object;
    public String created;
    public String model;
    public Choice[] choices;
    public Usage usage;
    public String service_tier;
    public String system_fingerprint;
}
