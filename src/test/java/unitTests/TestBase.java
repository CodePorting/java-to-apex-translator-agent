package unitTests;

import org.apache.commons.io.FilenameUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class TestBase {
    protected void unzip(InputStream is, Path targetDir) throws IOException {

        targetDir = targetDir.toAbsolutePath();

        try (ZipInputStream zipIn = new ZipInputStream(is)) {
            for (ZipEntry ze; (ze = zipIn.getNextEntry()) != null; ) {
                Path resolvedPath = targetDir.resolve(ze.getName()).normalize();
                if (!resolvedPath.startsWith(targetDir)) {
                    throw new RuntimeException("Entry with an illegal path: " + ze.getName());
                }
                if (ze.isDirectory()) {
                    Files.createDirectories(resolvedPath);
                } else {
                    Files.createDirectories(resolvedPath.getParent());
                    Files.copy(zipIn, resolvedPath);
                }
            }
        }
    }

    protected Boolean compareFolders(Map<Path, String> result, File templateDir) {
        File[] files2 = templateDir.listFiles();

        if (result == null || files2 == null) {
            return false;
        }

        // Compare file counts
        if (result.size() != files2.length) {
            return false;
        }

        // Compare file names
        for (Map.Entry<Path, String> entry : result.entrySet()) {
            boolean found = false;
            for (File file2 : files2) {
                if (entry.getKey().toString().equals(FilenameUtils.removeExtension(file2.getName()))) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }

        return true;
    }
}
