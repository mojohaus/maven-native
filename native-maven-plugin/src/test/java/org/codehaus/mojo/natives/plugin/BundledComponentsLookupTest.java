package org.codehaus.mojo.natives.plugin;

import javax.inject.Inject;

import org.codehaus.mojo.natives.javah.Javah;
import org.codehaus.mojo.natives.javah.JavahExecutable;
import org.codehaus.mojo.natives.javah.JavahMacOSExecutable;
import org.codehaus.mojo.natives.linker.ArchiveLinker;
import org.codehaus.mojo.natives.linker.DefaultRanlib;
import org.codehaus.mojo.natives.linker.Linker;
import org.codehaus.mojo.natives.linker.Ranlib;
import org.codehaus.mojo.natives.manager.LinkerManager;
import org.codehaus.plexus.PlexusContainer;
import org.codehaus.plexus.testing.PlexusTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Looks the bundled components up from a container by role and hint, and checks that a manager receives the providers
 * through its constructor.
 */
@PlexusTest
class BundledComponentsLookupTest {

    @Inject
    private PlexusContainer container;

    @Test
    void containerLooksUpTheBundledComponents() throws Exception {
        assertInstanceOf(ArchiveLinker.class, container.lookup(Linker.class, "ar"));
        assertInstanceOf(DefaultRanlib.class, container.lookup(Ranlib.class, "default"));
        assertInstanceOf(JavahExecutable.class, container.lookup(Javah.class, "default"));
        assertInstanceOf(JavahMacOSExecutable.class, container.lookup(Javah.class, "macos"));
    }

    @Test
    void managerIsBuiltWithTheProvidersTheContainerKnows() throws Exception {
        LinkerManager manager = container.lookup(LinkerManager.class);

        assertInstanceOf(ArchiveLinker.class, manager.getLinker("ar"));
    }
}
