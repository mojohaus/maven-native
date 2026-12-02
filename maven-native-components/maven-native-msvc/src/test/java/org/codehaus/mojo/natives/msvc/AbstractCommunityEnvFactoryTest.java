package org.codehaus.mojo.natives.msvc;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.codehaus.mojo.natives.NativeBuildException;
import org.codehaus.plexus.util.cli.Commandline;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AbstractCommunityEnvFactoryTest {

    @Test
    void pathValidation() throws Exception {
        CommunityEnvFactoryMock mock = new CommunityEnvFactoryMock();

        try {
            mock.setVsInstallPathMock("C:\\Program Files\\VS 2017\\Ultimate");
            mock.createEnvs("17.0", "x86");
            fail("Path validation must fail");
        } catch (NativeBuildException e) {
            assertEquals(
                    "Directory 'C:\\Program Files\\VS 2017\\Ultimate' is not a VS Community directory", e.getMessage());
        }

        try {
            mock.setVsInstallPathMock(null);
            mock.createEnvs("17.0", "x86");
            fail("Path validation must fail");
        } catch (NativeBuildException e) {
            assertEquals("Can not find VS Community version '17.0'", e.getMessage());
        }

        File tempDir = createCommunityDir(true);
        try {
            mock.setVsInstallPathMock(tempDir.getAbsolutePath());
            mock.createEnvs("17.0", "x86");
            fail("Path validation must fail");
        } catch (NativeBuildException e) {
            assertEquals(e.getMessage(), String.format("Path '%s' is not a directory", tempDir.getAbsolutePath()));
        }
    }

    @Test
    void commandGeneration() throws Exception {
        CommunityEnvFactoryMock mock = new CommunityEnvFactoryMock();

        File tempDir = createCommunityDir(false);
        Assertions.assertDoesNotThrow(
                () -> {
                    mock.setVsInstallPathMock(tempDir.getAbsolutePath());
                    mock.createEnvs("17.0", "x64");
                    assertTrue(mock.getRecordedCommandFileContent().contains(tempDir.getAbsolutePath()));
                },
                "Must not fail");
    }

    private File createCommunityDir(boolean isFile) throws IOException {
        File tempDir = Files.createTempDirectory("test").toFile();
        File tempCommunityFile = new File(tempDir, "Community");
        if (isFile) {
            if (!tempCommunityFile.createNewFile()) {
                fail("Failed to create Community file");
            }
        } else {
            if (!tempCommunityFile.mkdir()) {
                fail("Failed to create Community directory");
            }
        }
        tempDir.deleteOnExit();
        tempCommunityFile.deleteOnExit();
        return tempCommunityFile;
    }
}

class CommunityEnvFactoryMock extends AbstractCommunityEnvFactory {
    private String vsInstallPathMock;
    private String recordedCommandFile;

    void setVsInstallPathMock(String value) {
        vsInstallPathMock = value;
    }

    String getRecordedCommandFileContent() {
        return recordedCommandFile;
    }

    @Override
    protected String queryVSInstallPath(String version) {
        return vsInstallPathMock;
    }

    @Override
    protected Map<String, String> executeCommandLine(Commandline command) throws NativeBuildException {
        try {
            recordedCommandFile =
                    new String(Files.readAllBytes(Paths.get(command.getLiteralExecutable())), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new NativeBuildException("Failed to capture file output");
        }
        return new HashMap<>();
    }

    @Override
    protected Map<String, String> createEnvs() throws NativeBuildException {
        return null;
    }
}
