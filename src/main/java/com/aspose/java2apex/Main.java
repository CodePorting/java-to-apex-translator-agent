package com.aspose.java2apex;

import com.aspose.java2apex.cliprovider.CLIProviderFactory;
import com.aspose.java2apex.cliprovider.SFDXManager;
import com.aspose.java2apex.aiconverter.AITranslatorFactory;
import com.aspose.java2apex.aiconverter.AiTranslatorBase;
import com.aspose.java2apex.exceptions.ConfigurationValidationException;
import org.apache.log4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;


public class Main {
    final static Logger logger = Logger.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            Config config = new Config();
            Path rootPath = Paths.get(config.sourcePath);
            AiTranslatorBase aiTranslator = AITranslatorFactory.createInstance(config);
            SFDXManager sf = new SFDXManager(CLIProviderFactory.createInstance(), config);
            sf.authenticate();

            new Program(config, rootPath, aiTranslator, sf).execute();
        } catch (ConfigurationValidationException | IllegalArgumentException | IOException | IllegalStateException e ) {
            logger.error(e.getMessage());
        }
    }
}