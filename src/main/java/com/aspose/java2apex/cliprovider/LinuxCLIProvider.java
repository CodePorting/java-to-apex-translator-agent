package com.aspose.java2apex.cliprovider;

import org.apache.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class LinuxCLIProvider implements ICLIProvider{
    final static Logger logger = Logger.getLogger(LinuxCLIProvider.class);

    @Override
    public String runCommand(String commandString, Path workingDir) {
        try {
            String[] commandArray = commandString.split(" ");
            ProcessBuilder builder = new ProcessBuilder(commandArray);
            if (workingDir!=null) {
                Files.createDirectories(workingDir);
                builder.directory(workingDir.toFile());
            }
            builder.redirectErrorStream(true);
            Process process = builder.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String output = r.lines().collect(Collectors.joining(System.lineSeparator()));
            logger.debug(output);
            return output;
        } catch (IOException e) {
            logger.error(e);
            return null;
        }
    }
}
