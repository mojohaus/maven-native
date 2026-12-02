package org.codehaus.mojo.natives.msvc;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class RegQueryTest {
    @Test
    void regQuery() {
        if (System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows")) {
            String value = RegQuery.getValue(
                    "REG_SZ", "HKLM\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion", "ProgramFilesDir");
            assertNotNull(value);
        }
    }
}
