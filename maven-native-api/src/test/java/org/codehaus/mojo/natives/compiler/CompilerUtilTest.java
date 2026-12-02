package org.codehaus.mojo.natives.compiler;

import java.io.File;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompilerUtilTest {

    @Test
    void getObjectFileFromSourceWithNoExtension() {
        File source;

        if (System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows")) {
            source = new File("..\\dir1\\dir2\\fileWithoutExtenstion");
        } else {
            source = new File("../dir1/dir2/fileWithoutExtenstion");
        }

        File outputDirectory = new File("outputDirectory");
        File objectFile = AbstractCompiler.getObjectFile(source, outputDirectory, null);

        assertEquals(
                new File(outputDirectory, "fileWithoutExtenstion." + AbstractCompiler.getObjectFileExtension(null)),
                objectFile);
    }

    @Test
    void getObjectFileWithKnownExtension() {

        File source = new File("target/somefile.c");

        File outputDirectory = new File("outputDirectory");
        File objectFile = AbstractCompiler.getObjectFile(source, outputDirectory, "someext");

        assertEquals(new File(outputDirectory, "somefile." + "someext"), objectFile);
    }
}
