package com.aspose.java2apex.cliprovider;

import com.aspose.java2apex.cliprovider.models.OrgDisplayResponse;
import com.aspose.java2apex.cliprovider.models.ResponseFailure;
import com.aspose.java2apex.cliprovider.models.ValidationResponse;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.aspose.java2apex.cliprovider.models.Response;
import com.aspose.java2apex.Config;
import com.aspose.java2apex.Consts;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SFDXManager {
    final static Logger logger = Logger.getLogger(SFDXManager.class);
    private final Path targetFolder;
    private final ICLIProvider cli;
    private final Config config;

    public SFDXManager(ICLIProvider cli, Config config) {
        this.cli = cli;
        this.config = config;
        this.targetFolder = Paths.get(config.targetPath).toAbsolutePath();

        if(!checkSFCLIInstalled()){
            throw new IllegalStateException("Salesforce CLI is not installed.");
        }
    }

    public Path createClass(String nameWithoutExtension) {
        Path relativeFolderPath = Paths.get(config.projectName + Consts.classesPath);
        String command = "sf apex generate class --name " + nameWithoutExtension + " --output-dir " + relativeFolderPath;
        cli.runCommand(command, targetFolder);
        return targetFolder.resolve(relativeFolderPath).resolve(nameWithoutExtension + ".cls");
    }

    public void createProject() {
        //TODO Add confirmation dialog
        if (Files.exists(targetFolder)) {
            try {
                FileUtils.deleteDirectory(new File(config.targetPath));
            } catch (IOException e) {
                logger.error("Failed to cleanup output folder. " + e.getMessage());
            }
        }

        String command = "sf project generate --name " + config.projectName + " --manifest";

        if (config.projectNamespace != null && !config.projectNamespace.isEmpty()) {
            command += " --namespace " + config.projectNamespace;
        }
        cli.runCommand(command, targetFolder);
    }

    public List<ResponseFailure> deployProjectToSF(){
        try {
            String command = "sf project deploy start --target-org " + config.SFUserName + " --json";
            String response = cli.runCommand(command, targetFolder.resolve(config.projectName));

            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            Response r = mapper.readValue(response, Response.class);

            //status 2 auth error?
            //status 1 compilation errors
            //statis 0 success

            if (r.status==0){
                logger.info("The project was successfully deployed to Salesforce.");
            }
            if (r.status>1){
                logger.error("Some problem occured during the project deployment to salesforce. Please investigate response json: "+response);
            }

            return r.result.details.componentFailures.stream().filter(f -> f.fileName.endsWith(".cls"))
                    .map(f -> new ResponseFailure(f.fullName, f.problem + ". at line: " + f.lineNumber + " column: " + f.columnNumber)).toList();
        } catch (IOException e) {
            logger.error("Failed to deploy translated project. " + e.getMessage());
            return new ArrayList<ResponseFailure>();
        }
    }

    public List<ResponseFailure> validateProject() {
        try {
            Path workingDir = targetFolder.resolve(config.projectName);
            String command = "sf project deploy validate --target-org " + config.SFUserName + " --source-dir " + workingDir + " --json";
            String response = cli.runCommand(command, workingDir);

            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            ValidationResponse r = mapper.readValue(response, ValidationResponse.class);
            return Arrays.stream(r.message.split("\\r?\\n"))
                    .filter(s -> s.trim().startsWith("Error in "))
                    .map(s -> s.split(" - "))
                    .map(s -> new ResponseFailure(s[0].replace("Error in ", "").trim(), s[1])).toList();
        } catch (IOException e) {
            logger.error("Failed to verify translated project. " + e.getMessage());
            return new ArrayList<ResponseFailure>();
        }
    }

    public boolean checkSFCLIInstalled(){
        String command ="sf --version";
        return cli.runCommand(command, null) != null;
    }

    public void authenticate() {
        boolean isAuthorized = false;
        try {
            String orgDisplaycommand = String.format("sf org display --target-org %s --json", config.SFUserName);
            String response = cli.runCommand(orgDisplaycommand, null);
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            OrgDisplayResponse r = mapper.readValue(response, OrgDisplayResponse.class);
            if(r.status == 0 && r.result!=null) {
                isAuthorized = r.result.connectedStatus.equals(Consts.Connected);
            }
        }
        catch (Exception e){
            logger.warn("Failed to check authorization.");
        }
        if(!isAuthorized) {
            String command = "sf org login web";
            cli.runCommand(command, null);
        }
    }
}
