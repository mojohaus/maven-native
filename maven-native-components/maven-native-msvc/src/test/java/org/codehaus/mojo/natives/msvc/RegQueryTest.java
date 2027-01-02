package org.codehaus.mojo.natives.msvc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class RegQueryTest {
    @Test
    @EnabledOnOs(OS.WINDOWS)
    void regQuery() {
        String value =
                RegQuery.getValue("REG_SZ", "HKLM\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion", "ProgramFilesDir");
        assertNotNull(value);
    }
}
