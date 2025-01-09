package unitTests;

import com.aspose.java2apex.postprocessing.RegexpReplacer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RegexpReplacerTests {

    @Test
    public void removePackageName() {
        String sourceText = """
                package Aspose.hello;

                public class Aspose_hello_DuplicatedName {

                    public static String myStaticField1;

                    public static void main(String[] args) {
                        Aspose_world_DuplicatedName test = new Aspose_world_DuplicatedName();
                    }
                }
                            """;
        String targetText = """

                public class Aspose_hello_DuplicatedName {

                    public static String myStaticField1;

                    public static void main(String[] args) {
                        Aspose_world_DuplicatedName test = new Aspose_world_DuplicatedName();
                    }
                }
                            """;
        Assertions.assertEquals(targetText, new RegexpReplacer().execute(sourceText));
    }

    @Test
    public void removeCodeBlock() {
        String sourceText = """
                ```apex
                public class Aspose_hello_DuplicatedName {
                    public static String myStaticField1;
                    public static void main(String[] args) {
                        Aspose_world_DuplicatedName test = new Aspose_world_DuplicatedName();
                    }
                }
                ```
                """;
        String targetText = """
                public class Aspose_hello_DuplicatedName {
                    public static String myStaticField1;
                    public static void main(String[] args) {
                        Aspose_world_DuplicatedName test = new Aspose_world_DuplicatedName();
                    }
                }
                """;
        Assertions.assertEquals(targetText, new RegexpReplacer().execute(sourceText));
    }
}
