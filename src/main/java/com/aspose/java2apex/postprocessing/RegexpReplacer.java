package com.aspose.java2apex.postprocessing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegexpReplacer {

    public String execute(String document) {
        //remove markdown  ```apex ... `
        Pattern pattern = Pattern.compile("^\\s*```(apex)?\\n", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(document);
        document = matcher.replaceAll("");


        //remove package
        pattern = Pattern.compile("^\\s*package\\s.*\\n", Pattern.MULTILINE);
        matcher = pattern.matcher(document);
        document = matcher.replaceAll("");

        return document;
    }
}
