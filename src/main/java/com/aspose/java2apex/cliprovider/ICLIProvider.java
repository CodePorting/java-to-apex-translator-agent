package com.aspose.java2apex.cliprovider;

import java.nio.file.Path;

public interface ICLIProvider {
    String runCommand(String commandString, Path workingDir);
}
