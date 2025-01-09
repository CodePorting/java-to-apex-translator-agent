package com.aspose.java2apex.preprocessing;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import org.apache.log4j.Logger;

public class PreSerializer extends VoidVisitorAdapter<Void> {
    final static Logger logger = Logger.getLogger(PreSerializer.class);
    private Map<Path, String> result;

    public PreSerializer(Map<Path, String> result) {
        this.result = result;
    }

    //saves the document
    @Override
    public void visit(CompilationUnit cu, Void arg) {
        //super.visit(n, arg);
        NodeList<TypeDeclaration<?>> types = cu.getTypes();
        if (types.stream().count() == 1) {
            saveToResult(cu);
        } else {
            for (TypeDeclaration t : types) {
                cu.setTypes(new NodeList<>(t));
                saveToResult(cu);
            }
        }
    }

    void saveToResult(CompilationUnit n) {
        String name = n.getTypes().getFirst().get().getName().getIdentifier();
        result.put(Paths.get(name), n.toString());
    }
}
