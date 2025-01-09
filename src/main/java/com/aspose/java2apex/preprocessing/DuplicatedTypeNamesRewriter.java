package com.aspose.java2apex.preprocessing;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.resolution.SymbolResolver;
import com.github.javaparser.resolution.types.ResolvedType;
import org.apache.log4j.Logger;

import java.util.List;

public class DuplicatedTypeNamesRewriter extends VoidVisitorAdapter<Void> {
    final static Logger logger = Logger.getLogger(DuplicatedTypeNamesRewriter.class);
    private List<String> duplicatedNames;
    private final SymbolResolver solver;

    public DuplicatedTypeNamesRewriter(List<String> duplicatedNames, SymbolResolver symbolResolver) {
        this.duplicatedNames = duplicatedNames;
        this.solver = symbolResolver;
    }

    /**
     * Updates name in class declaration
     *
     * @param n
     * @param arg
     */
    @Override
    public void visit(ClassOrInterfaceDeclaration n, Void arg) {
        super.visit(n.getMembers(), arg);
        String typeName = n.getName().asString();
        if (duplicatedNames.contains(typeName)) {
            String updatedName = GetNameWithPackage(n, typeName);
            n.setName(new SimpleName(updatedName));
        }
    }

    /**
     * Updates type name i.e. in object creation expression
     *
     * @param n
     * @param arg
     */
    @Override
    public void visit(ClassOrInterfaceType n, Void arg) {
        String name = n.getName().getIdentifier();
        if (!duplicatedNames.contains(name)) {
            return;
        }
        try {
            String nameWithPackage = GetNameWithPackage(n, name);
            if (nameWithPackage != null) {
                String updatedName = nameWithPackage;
                n.setName(updatedName);
                n.setScope(null);
            }
        } catch (Exception e) {
            logger.error(e);
        }
    }

    /**
     * is used to update left part of member access expr
     *
     * @param n
     * @param arg
     */
    @Override
    public void visit(NameExpr n, Void arg) {
        String name = n.getName().getIdentifier();
        if (!duplicatedNames.contains(name)) {
            return;
        }
        try {
            String nameWithPackage = GetNameWithPackage(n, name);
            if (nameWithPackage != null) {
                String updatedName = nameWithPackage;
                n.setName(updatedName);
            }
        } catch (Exception e) {
            logger.error(e);
        }
    }

    /**
     * Is used to update left part of member access expr
     *
     * @param n
     * @param arg
     */
    @Override
    public void visit(FieldAccessExpr n, Void arg) {
        String name = n.getName().getIdentifier();
        if (!duplicatedNames.contains(name)) {
            super.visit(n, arg);
            return;
        }
        try {
            String nameWithPackage = GetNameWithPackage(n, name);
            if (nameWithPackage != null) {
                NameExpr nameExpr = new NameExpr(nameWithPackage);
                n.replace(nameExpr);
            }
        } catch (Exception e) {
            logger.error(e);
        }
    }

    String GetNameWithPackage(ClassOrInterfaceDeclaration n, String originalTypeName) {
        String fqn = n.getFullyQualifiedName().get();
        String packageName = fqn.substring(0, fqn.length() - n.getNameAsString().length() - 1);
        return GetNameInApexFormat(originalTypeName, packageName);
    }

    String GetNameWithPackage(ClassOrInterfaceType n, String originalTypeName) {
        //semantics is available only for expressions, so look for the nearest parent expression
        Node node = n.getParentNode().get();
        if (!(node instanceof Expression)) {
            if (node instanceof VariableDeclarator) {
                node = node.getParentNode().get();
            } else {
                logger.error("failed to find parent expression");
                return null;//Check Cases
            }
        }
        return GetNameWithPackage((Expression) node, originalTypeName);
    }

    String GetNameWithPackage(Expression n, String originalTypeName) {
        ResolvedType type = solver.calculateType(n);
        String packageName = type.asReferenceType().getTypeDeclaration().get().getPackageName();
        return GetNameInApexFormat(originalTypeName, packageName);
    }

    String GetNameInApexFormat(String name, String packageName) {
        return (packageName + "_" + name).replace(".", "_");
    }
}