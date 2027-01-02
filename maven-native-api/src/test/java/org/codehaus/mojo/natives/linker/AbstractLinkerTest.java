package org.codehaus.mojo.natives.linker;

import java.io.File;
import java.util.Collections;
import java.util.List;

import org.codehaus.plexus.util.cli.Commandline;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbstractLinkerTest {

    @Test
    void createsTheOutputDirectory(@TempDir File directory) throws Exception {
        LinkerConfiguration config = new LinkerConfiguration();
        config.setOutputDirectory(new File(directory, "nested/output"));
        config.setOutputFileName("test");
        config.setOutputFileExtension("exe");

        File output = new JavaVersionLinker().link(config, Collections.emptyList());

        assertEquals(new File(directory, "nested/output/test.exe"), output);
        assertTrue(output.getParentFile().isDirectory());
    }

    /**
     * Runs a command that every build has and that succeeds.
     */
    private static class JavaVersionLinker extends AbstractLinker {
        @Override
        protected Commandline createLinkerCommandLine(List<File> objectFiles, LinkerConfiguration config) {
            Commandline cl = new Commandline();
            cl.setExecutable(new File(System.getProperty("java.home"), "bin/java").getAbsolutePath());
            cl.createArg().setValue("-version");
            return cl;
        }
    }
}
