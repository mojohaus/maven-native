package org.codehaus.mojo.natives.util;

import java.io.File;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileUtilTest {

    @Test
    void extensionIsTheTextAfterTheLastDot() {
        assertEquals("txt", FileUtil.getExtension("c.txt"));
        assertEquals("gz", FileUtil.getExtension("c.tar.gz"));
        assertEquals("a", FileUtil.getExtension("lib" + File.separator + "libfoo.a"));
    }

    @Test
    void noExtensionYieldsEmptyString() {
        assertEquals("", FileUtil.getExtension("c"));
        assertEquals("", FileUtil.getExtension("c."));
        assertEquals("", FileUtil.getExtension("dir.d" + File.separator + "c"));
    }

    @Test
    void removeExtensionKeepsTheDirectory() {
        assertEquals("libfoo", FileUtil.removeExtension("libfoo.so"));
        assertEquals("a" + File.separator + "c.tar", FileUtil.removeExtension("a" + File.separator + "c.tar.gz"));
        assertEquals("c", FileUtil.removeExtension("c"));
        assertEquals("c.", FileUtil.removeExtension("c."));
    }
}
