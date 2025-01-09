package com.aspose.java2apex.cliprovider.models;

public class ResponseFailure {
    public ResponseFailure(String fullName, String problem){
        //fileName=f.fileName;
        this.fullName=fullName;
        //lineNumber=f.lineNumber;
        this.problem=problem;
        //columnNumber=f.columnNumber;
    }

    //public String fileName;
    public String fullName;
    //public int lineNumber;
    //public int columnNumber;
    public String problem;
}
