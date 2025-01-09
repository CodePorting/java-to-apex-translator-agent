package com.aspose.java2apex.preprocessing;

import java.util.*;

import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

public class DuplicatedTypeNamesScanner extends VoidVisitorAdapter<Void> {
    public List<String> duplicatedNames;
    HashSet<String> allNames;

    public DuplicatedTypeNamesScanner() {
        duplicatedNames = new ArrayList<>();
        allNames = new HashSet<>();
    }

    @Override
    public void visit(ClassOrInterfaceDeclaration n, Void arg) {
        super.visit(n.getMembers(), arg);
        String name = n.getName().getIdentifier();
        if (allNames.contains(name)) {
            duplicatedNames.add(name);
        } else {
            allNames.add(name);
        }
    }
}
