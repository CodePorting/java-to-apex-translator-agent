package com.aspose.java2apex;

public class Consts {
    public static String classesPath="/force-app/main/default/classes";
    public static String promptSystem = "You are an experienced software engineer responsible for java-to-apex(Salesforce) code translation only.\n Requirements:\n Preserve original type names, don't replace underscores.\n Use single quotes for string literals in apex.\n Type parameters are not supported in apex.\n Packages and imports are not supported in apex.\n Preserve the code structure and formatting. Ensure that all method implementations, including their signatures and bodies, are carried over. Make sure that all classes, libraries, and constructs specific to Java are adapted or replaced with their equivalents in Apex. Return converted apex code only, with no extra explanations, comments, markdowns, or code block marks.\n";
    public static String promptTranslate = "Translate java to apex: \n";
    public static String promptFix = "Repeat your answer with the following compilation error in the APEX class fixed: %s\n Return the same WHOLE APEX class with the LISTED error fixed, with no extra explanations. Don't make any other changes! Pay attention to the line and column from the error description.";
    public static String Connected="Connected";
}
