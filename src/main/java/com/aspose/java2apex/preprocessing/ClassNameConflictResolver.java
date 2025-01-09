package com.aspose.java2apex.preprocessing;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.symbolsolver.utils.SymbolSolverCollectionStrategy;
import com.github.javaparser.utils.ProjectRoot;

public class ClassNameConflictResolver {
    final static Logger logger = Logger.getLogger(ClassNameConflictResolver.class);

    public Map<Path, String> execute(Path rootPath) {
        ProjectRoot projectRoot = new SymbolSolverCollectionStrategy().collect(rootPath);

        logger.info("Scanning for duplicated class names.");
        DuplicatedTypeNamesScanner scanner = new DuplicatedTypeNamesScanner();
        projectRoot.getSourceRoots().forEach(sourceRoot -> sourceRoot.tryToParseParallelized()
                .forEach(parsedSource -> parsedSource.getResult().get().accept(scanner, null)));

        logger.info( String.format("%d duplicated names detected.", scanner.duplicatedNames.size()));
        projectRoot.getSourceRoots().forEach(sourceRoot -> sourceRoot.tryToParseParallelized()
                .forEach(parsedSource -> {
                        try {
                            CompilationUnit cu = parsedSource.getResult().get();
                            cu.accept(new DuplicatedTypeNamesRewriter(scanner.duplicatedNames, parsedSource.getResult().get().getSymbolResolver()), null);        
                        } catch (Exception e) {
                           logger.error("ClassNameConflictResolver error. ", e);     
                        }
                    }
                ));

        Map<Path, String> result = new HashMap<>();
        projectRoot.getSourceRoots().forEach(sourceRoot -> sourceRoot.tryToParseParallelized()
                .forEach(parsedSource -> parsedSource.getResult().get().accept(new PreSerializer(result), null)));

        return result;
    }
}

