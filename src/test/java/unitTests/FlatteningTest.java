package unitTests;

import com.aspose.java2apex.preprocessing.ClassNameConflictResolver;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;


public class FlatteningTest extends TestBase {
    @Test
    public void addPackagePrefixForDuplicatedClassesTest() throws IOException {
        testBody("DuplicatedClassesTest");
    }

    @Test
    public void oneClassPerFileTest() throws IOException {
        testBody("OneClassPerFileTest");
    }

    void testBody(String resourceFolderName) throws IOException {
        Path sourceDir = null;
        Path goldDir = null;
        try {
            //Arrange
            sourceDir = Files.createTempDirectory("SourceDir");
            unzip(this.getClass().getResourceAsStream("/" + resourceFolderName + "/sourceJavaProject.zip"), sourceDir);

            goldDir = Files.createTempDirectory("GoldDir");
            unzip(this.getClass().getResourceAsStream("/" + resourceFolderName + "/outputJavaTmp.zip"), goldDir);

            //Act
            Map<Path, String> result = new ClassNameConflictResolver().execute(sourceDir);
            //Assert
            Assertions.assertTrue(compareFolders(result, goldDir.toFile()), "files do not match");
        } finally {
            if (sourceDir != null) {
                FileUtils.deleteDirectory(sourceDir.toFile());
            }
            if (goldDir != null) {
                FileUtils.deleteDirectory(goldDir.toFile());
            }
        }
    }
}