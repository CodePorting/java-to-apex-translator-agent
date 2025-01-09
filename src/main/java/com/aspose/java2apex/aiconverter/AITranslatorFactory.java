package com.aspose.java2apex.aiconverter;

import com.aspose.java2apex.Config;
import com.aspose.java2apex.aiconverter.deepseek.DeepSeekTranslator;
import com.aspose.java2apex.aiconverter.openai.OpenAITranslator;

public class AITranslatorFactory {
    public static AiTranslatorBase createInstance(Config config) {
        switch (config.llmModel) {
            case "gpt-3.5-turbo":
            case "gpt-3.5-turbo-16k":
            case "gpt-4o-mini": {
                return new OpenAITranslator(config);
            }
            default:
                if (config.llmModel.startsWith("deepseek-r1")) {
                    return new DeepSeekTranslator(config);
                }

                throw new IllegalArgumentException();
        }
    }
}
