package com.aspose.java2apex.postprocessing;

import com.aspose.java2apex.cliprovider.models.ResponseFailure;
import com.aspose.java2apex.cliprovider.SFDXManager;
import com.aspose.java2apex.Config;
import org.apache.log4j.Logger;

import java.io.*;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class PostSerializer {
    final static Logger logger = Logger.getLogger(PostSerializer.class);
    SFDXManager sfdxManager;
    private Config config;

    public PostSerializer(Config config, SFDXManager sfdxManager) {

        this.config = config;
        this.sfdxManager = sfdxManager;
    }

    public List<ResponseFailure> execute(Map<Path, String> data, Boolean isFirstRun) {
        if (isFirstRun) {
            tryFixAIGlitches(data);
            sfdxManager.createProject();
        }
        serializeApexFiles(data);
        return sfdxManager.deployProjectToSF();//or verify
    }

    private void tryFixAIGlitches(Map<Path, String> data) {
        for (Map.Entry<Path, String> d : data.entrySet()) {
            String fixedDocument = new RegexpReplacer().execute(d.getValue());
            d.setValue(fixedDocument);
        }
    }


    void serializeApexFiles(Map<Path, String> data) {
        for (Map.Entry<Path, String> datum : data.entrySet()) {
            Path path = sfdxManager.createClass(datum.getKey().toString());
            try (FileWriter writer = new FileWriter(path.toString())) {
                writer.write(datum.getValue());
            } catch (IOException e) {
                logger.error("Failed to save file. Path = " + path + ". Error = " + e.getMessage());
            }
        }
    }
}
