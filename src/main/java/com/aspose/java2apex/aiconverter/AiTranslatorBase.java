package com.aspose.java2apex.aiconverter;

import com.aspose.java2apex.cliprovider.models.ResponseFailure;
import com.aspose.java2apex.Config;
import com.aspose.java2apex.aiconverter.openai.OpenAITranslator;
import org.apache.log4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class AiTranslatorBase {
    final static Logger logger = Logger.getLogger(OpenAITranslator.class);
    protected Config config;
    public AiTranslatorBase(Config config){
        this.config = config;
    }
    public Map<Path, String> execute(Map<Path, String> inputData) {
        logger.info("AI translation started.");
        Map<Path,String> results = new HashMap<Path, String>();
        for (Map.Entry<Path, String> d : inputData.entrySet()){
            Path filePath = d.getKey();
            String fileContent = d.getValue();
            try {
                results.put(filePath, SendRequestTranslate(fileContent));
                logger.info(String.format("Translating %s.", filePath));
            } catch (Exception e) {
                logger.error("AI error: " + e.getMessage() + ". FilePath: " + filePath);
            }
        }

        return results;
    }
    public void fixCompilationFailures(List<ResponseFailure> failures, Map<Path, String> apexFiles, Map<Path, String> javaFiles) {
        Map<String, List<ResponseFailure>> groupedFailures = failures.stream()
                .filter(x->!x.problem.startsWith("Dependent class is invalid and needs recompilation"))
                .collect(Collectors.groupingBy(x->x.fullName));

        for(Map.Entry<String, List<ResponseFailure>> f :  groupedFailures.entrySet()){
            String name = f.getKey();

            Map.Entry<Path, String> apexDocumentEntry = apexFiles.entrySet().stream().filter(x->x.getKey().toString().equals(name)).findFirst().get();
            String javaSourceDocument = javaFiles.entrySet().stream().filter(x->x.getKey().toString().equals(name)).findFirst().get().getValue();
            try {
                String fixedDocument = SendRequestFix(apexDocumentEntry.getValue(),javaSourceDocument, f.getValue());
                apexDocumentEntry.setValue(fixedDocument);
            } catch (Exception e) {
                logger.error("AI error: " + e.getMessage() + ". File: " + name);
            }
        }
    }

    protected abstract String SendRequestTranslate(String document) throws Exception;
    protected abstract String SendRequestFix(String apexDcument, String javaSource, List<ResponseFailure> failures) throws IOException, IOException;
}
