package org.codehaus.mojo.natives.plugin;

import javax.inject.Inject;
import javax.inject.Named;

import org.codehaus.mojo.natives.javah.Javah;
import org.codehaus.mojo.natives.javah.JavahExecutable;
import org.codehaus.mojo.natives.javah.JavahMacOSExecutable;
import org.codehaus.mojo.natives.linker.ArchiveLinker;
import org.codehaus.mojo.natives.linker.DefaultRanlib;
import org.codehaus.mojo.natives.linker.Linker;
import org.codehaus.mojo.natives.linker.Ranlib;
import org.codehaus.mojo.natives.manager.LinkerManager;
import org.codehaus.plexus.testing.PlexusTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Has the container inject the bundled components by role and hint, and checks that a manager receives the providers
 * through its constructor.
 */
@PlexusTest
class BundledComponentsLookupTest {

    @Inject
    @Named("ar")
    private Linker linker;

    @Inject
    @Named("default")
    private Ranlib ranlib;

    @Inject
    @Named("default")
    private Javah javah;

    @Inject
    @Named("macos")
    private Javah macosJavah;

    @Inject
    private LinkerManager manager;

    @Test
    void containerInjectsTheBundledComponents() {
        assertInstanceOf(ArchiveLinker.class, linker);
        assertInstanceOf(DefaultRanlib.class, ranlib);
        assertInstanceOf(JavahExecutable.class, javah);
        assertInstanceOf(JavahMacOSExecutable.class, macosJavah);
    }

    @Test
    void managerIsBuiltWithTheProvidersTheContainerKnows() throws Exception {
        assertInstanceOf(ArchiveLinker.class, manager.getLinker("ar"));
    }
}
