package com.aspose.java2apex.aiconverter.deepseek;

import com.aspose.java2apex.cliprovider.models.ResponseFailure;
import com.aspose.java2apex.aiconverter.AiTranslatorBase;
import com.aspose.java2apex.aiconverter.deepseek.apimodels.AiModelMessage;
import com.aspose.java2apex.Config;
import com.aspose.java2apex.Consts;
import org.apache.log4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DeepSeekTranslator extends AiTranslatorBase {
    final static Logger logger = Logger.getLogger(DeepSeekTranslator.class);
    public DeepSeekTranslator(Config config){
        super(config);
    }

    @Override
    protected String SendRequestTranslate(String document) throws Exception {
        ApiClient client = new ApiClient(config);
        List<AiModelMessage> messages = new ArrayList<AiModelMessage>();
        messages.add(new AiModelMessage(Consts.promptSystem,"system"));
        messages.add(new AiModelMessage(Consts.promptTranslate + document, "user") );
        String resp = client.askModel(messages);
        if ("".equals(resp)){
            logger.error("LLM empty result.");
        }
        return cleanUpResponse(resp);
    }

    private String cleanUpResponse(String resp) {
        String result = resp;
        int index = result.indexOf("003c/think\\u003e");
        if (index != -1){
            int endOfThink = index + 11;
            result = result.substring(endOfThink);
        }
        return result
                .replace("\\u003c", "<")
                .replace("\\u003e", ">")
                .replace("\\n", "\n")
                .replace("\\.", ".")
                .replace("\\t", "\t")
                .replace("\\'", "'")
                .replace("\\\"", "\"");
    }

    @Override
    protected String SendRequestFix(String apexDcument, String javaSource, List<ResponseFailure> failures) throws IOException {
        ApiClient client = new ApiClient(config);
        List<AiModelMessage> messages = new ArrayList<AiModelMessage>();

        messages.add(new AiModelMessage(Consts.promptSystem,"system"));
        messages.add(new AiModelMessage(Consts.promptTranslate + javaSource,"user"));
        messages.add(new AiModelMessage(apexDcument,"assistant"));
        messages.add(new AiModelMessage(String.format(Consts.promptFix, getFailuresDescription(failures)), "user"));

        String result = client.askModel(messages);
        if (!(result.contains("class") || result.contains("interface"))){
            logger.warn("no class or interface declaration. ");
            return apexDcument;
        }
        return result;
    }

    String getFailuresDescription(List<ResponseFailure> failures){
        return String.join(";", failures.stream().map(x->x.problem).toList());
    }
}