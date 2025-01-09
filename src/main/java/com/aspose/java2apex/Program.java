package com.aspose.java2apex;

import com.aspose.java2apex.cliprovider.models.ResponseFailure;
import com.aspose.java2apex.cliprovider.SFDXManager;
import com.aspose.java2apex.aiconverter.AiTranslatorBase;
import com.aspose.java2apex.postprocessing.PostSerializer;
import com.aspose.java2apex.preprocessing.ClassNameConflictResolver;
import org.apache.log4j.Logger;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Program {
    final static Logger logger = Logger.getLogger(Program.class);
    private final Config config;
    private final Path rootPath;
    private final AiTranslatorBase aiTranslator;
    private final SFDXManager sf;

    public Program(Config config, Path rootPath, AiTranslatorBase aiTranslator, SFDXManager sf) {
        this.config = config;
        this.rootPath = rootPath;
        this.aiTranslator = aiTranslator;
        this.sf = sf;
    }

    public void execute() {
        logger.info(String.format("Translation started. %s", config.sourcePath));
        //preprocessing
        Map<Path, String> javaFiles = new ClassNameConflictResolver().execute(rootPath);
        if (javaFiles.isEmpty()) {
            logger.error("Translation failed. No java files found.");
            return;
        }

        //AI translating
        Map<Path, String> apexFiles = aiTranslator.execute(javaFiles);
        if (apexFiles.isEmpty()) {
            logger.error("Translation failed. No files translated.");
            return;
        }

        //postprocessing
        List<ResponseFailure> failures = new PostSerializer(config, sf).execute(apexFiles, true);
        retryIfErrors(failures, apexFiles, javaFiles, 0);

        logger.info(String.format("Translation completed. %s files translated.", apexFiles.size()));
    }

    private void retryIfErrors(List<ResponseFailure> failures, Map<Path, String> apexFiles, Map<Path, String> javaFiles, int step) {
        if (failures.size() > 0 && step < config.maxRetryCount) {
            logger.info(String.format("%d comilation errors detected. Fixing...", failures.size()));
            aiTranslator.fixCompilationFailures(failures, apexFiles, javaFiles);
            failures = new PostSerializer(config, sf).execute(apexFiles, false);
            logger.info(String.format("%d comilation errors left after fixing.", failures.size()));
            retryIfErrors(failures, apexFiles, javaFiles, ++step);
        }
    }
}
