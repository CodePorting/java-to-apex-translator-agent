package com.aspose.java2apex.aiconverter.openai;

import com.aspose.java2apex.cliprovider.models.ResponseFailure;
import com.aspose.java2apex.aiconverter.AiTranslatorBase;
import com.aspose.java2apex.Config;
import com.aspose.java2apex.Consts;
import com.aspose.java2apex.aiconverter.openai.apimodels.AiModelMessage;
import com.aspose.java2apex.aiconverter.openai.apimodels.ApiResponse;
import org.apache.log4j.Logger;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;


public class OpenAITranslator extends AiTranslatorBase {
    final static Logger logger = Logger.getLogger(OpenAITranslator.class);
    public OpenAITranslator(Config config){
        super(config);
    }

    @Override
    protected String SendRequestTranslate(String document) throws Exception {
        ApiClient client = new ApiClient(config);
        List<AiModelMessage> messages = new ArrayList<AiModelMessage>();
        messages.add(new AiModelMessage(Consts.promptSystem,"system"));
        messages.add(new AiModelMessage(Consts.promptTranslate + document, "user") );
        ApiResponse response = client.askModel(messages);
        //extract AI answer
        return Arrays.stream(response.choices).map(c->c.message.content).collect(Collectors.joining("\r\n"));
    }

    @Override
    protected String SendRequestFix(String apexDcument, String javaSource, List<ResponseFailure> failures) throws IOException {
        ApiClient client = new ApiClient(config);
        List<AiModelMessage> messages = new ArrayList<AiModelMessage>();

        messages.add(new AiModelMessage(Consts.promptSystem,"system"));
        messages.add(new AiModelMessage(Consts.promptTranslate + javaSource,"user"));
        messages.add(new AiModelMessage(apexDcument,"assistant"));
        messages.add(new AiModelMessage(String.format(Consts.promptFix, getFailuresDescription(failures)), "user"));

        String result = getAnswer(client, messages);
        if (!(result.contains("class") || result.contains("interface"))){
            logger.warn("no class or interface declaration. ");
            return apexDcument;
        }
        return result;
    }

    private String getAnswer(ApiClient client, List<AiModelMessage> messages) throws IOException {
        ApiResponse response = client.askModel(messages);
        return Arrays.stream(response.choices).map(c->c.message.content).collect(Collectors.joining("\r\n"));
    }

    String getFailuresDescription(List<ResponseFailure> failures){
        return String.join(";", failures.stream().map(x->x.problem).toList());
    }
}