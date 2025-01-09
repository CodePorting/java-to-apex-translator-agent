package com.aspose.java2apex.cliprovider.models;

import java.util.List;

public class ValidationResponse {
    public String name;
    public String message;
    public int exitCode;
    public String context;
    public Data data;
    public String stack;
    public String cause;
    public List<String> warnings;
    public String code;
    public int status;
    public String commandName;

    public static class Data {
        public String deployId;
    }
}
