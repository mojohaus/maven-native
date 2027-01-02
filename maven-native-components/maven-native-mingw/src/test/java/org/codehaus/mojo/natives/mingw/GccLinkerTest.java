package org.codehaus.mojo.natives.mingw;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.codehaus.mojo.natives.NativeBuildException;
import org.codehaus.mojo.natives.linker.LinkerConfiguration;
import org.codehaus.plexus.util.cli.Commandline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GccLinkerTest {

    private GccLinker linker;

    private LinkerConfiguration config;

    private static final File objectFile0 = new File("source1.o");

    private static final File objectFile1 = new File("source2.o");

    private List<File> defautlObjectFiles;

    private String basedir;

    @BeforeEach
    void setUp() throws Exception {
        this.defautlObjectFiles = new ArrayList<>();
        this.defautlObjectFiles.add(objectFile0);
        this.defautlObjectFiles.add(objectFile1);

        this.linker = new GccLinker();
        this.config = new LinkerConfiguration();
        this.basedir = getBasedir();
        config.setWorkingDirectory(new File(basedir));
        config.setOutputDirectory(new File(basedir, "target"));
        config.setOutputFileExtension("exe");
        config.setOutputFileName("test");
    }

    @Test
    void defaultLinkerExecutable() {
        Commandline cl = this.getCommandline();

        assertEquals("gcc", cl.getLiteralExecutable());
        assertEquals(basedir, cl.getWorkingDirectory().getPath());
    }

    @Test
    void overrideLinkerExecutable() {
        config.setExecutable("ld");

        Commandline cl = this.getCommandline();
        assertEquals("ld", cl.getLiteralExecutable());
    }

    @Test
    void objectFileList() {
        Commandline cl = this.getCommandline();

        int index = Arrays.asList(cl.getArguments()).indexOf("source1.o");
        assertTrue(index >= 0);
        assertEquals("source2.o", cl.getArguments()[index + 1]);
    }

    @Test
    void linkerResponseFile(@TempDir File directory) throws Exception {
        this.config.setUsingLinkerResponseFile(true);
        this.config.setWorkingDirectory(directory);
        Commandline cl = this.getCommandline();

        List<String> arguments = Arrays.asList(cl.getArguments());
        assertTrue(arguments.contains("@objectsFile"));
        assertFalse(arguments.contains("source1.o"));
        assertEquals(
                Arrays.asList("source1.o", "source2.o"),
                Files.readAllLines(new File(directory, "objectsFile").toPath()));
    }

    @Test
    void relativeObjectFileList() {
        ArrayList<File> objectFiles = new ArrayList<>(2);
        objectFiles.add(new File(config.getOutputDirectory(), "file1.o"));
        objectFiles.add(new File(config.getOutputDirectory(), "file2.o"));

        Commandline cl = this.getCommandline(objectFiles);

        int index = Arrays.asList(cl.getArguments()).indexOf("target" + File.separator + "file1.o");
        assertTrue(index >= 0);
        assertEquals("target" + File.separator + "file2.o", cl.getArguments()[index + 1]);
    }

    @Test
    void options() {
        String[] options = {"-o1", "-o2", "-o3"};
        config.setStartOptions(options);

        Commandline cl = this.getCommandline();

        int index = Arrays.asList(cl.getArguments()).indexOf("-o1");
        assertTrue(index >= 0);
        assertEquals("-o2", cl.getArguments()[index + 1]);
        assertEquals("-o3", cl.getArguments()[index + 2]);
    }

    @Test
    void externalUnixLibraries() {
        config.setExternalLibDirectory(new File("theLib"));

        List<String> externalLibFileNames = new ArrayList<>();

        externalLibFileNames.add("file0.lib");

        externalLibFileNames.add("file0.o");

        externalLibFileNames.add("file1.obj");

        externalLibFileNames.add("file1.so");

        externalLibFileNames.add("libfile2.so");

        externalLibFileNames.add("libfile3.a");

        config.setExternalLibFileNames(externalLibFileNames);

        Commandline cl = this.getCommandline(new ArrayList<>(0));

        int index = Arrays.asList(cl.getArguments()).indexOf("-LtheLib");
        assertTrue(index >= 0);
        assertEquals("-lfile1", cl.getArguments()[index + 1]);
        assertEquals("-lfile2", cl.getArguments()[index + 2]);
        assertEquals("-lfile3", cl.getArguments()[index + 3]);
    }

    @Test
    void linkerOptionsTransformation() {
        String[] startOptions = {"--whole-archive", "-lfoo"};
        String[] middleOptions = {"--as-needed", "-lbar"};
        String[] endOptions = {"--no-whole-archive", "-Wl,--export-dynamic"};

        config.setStartOptions(startOptions);
        config.setMiddleOptions(middleOptions);
        config.setEndOptions(endOptions);

        Commandline cl = this.getCommandline(new ArrayList<>(0));

        List<String> args = Arrays.asList(cl.getArguments());

        // Verify that -- options are transformed with -Wl, prefix
        assertTrue(args.contains("-Wl,--whole-archive"));
        assertTrue(args.contains("-Wl,--as-needed"));
        assertTrue(args.contains("-Wl,--no-whole-archive"));

        // Verify that regular options and already prefixed options are preserved
        assertTrue(args.contains("-lfoo"));
        assertTrue(args.contains("-lbar"));
        assertTrue(args.contains("-Wl,--export-dynamic"));
    }

    // ///////////////////////// HELPERS //////////////////////////////////////
    private Commandline getCommandline() throws NativeBuildException {
        return this.linker.createLinkerCommandLine(defautlObjectFiles, config);
    }

    private Commandline getCommandline(List<File> objectFiles) throws NativeBuildException {
        return this.linker.createLinkerCommandLine(objectFiles, config);
    }

    private static String getBasedir() {
        return System.getProperty("basedir", new File("").getAbsolutePath());
    }
}
