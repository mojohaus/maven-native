package org.codehaus.mojo.natives.plugin;

import javax.inject.Inject;
import javax.inject.Named;

import java.lang.reflect.Method;

import org.codehaus.mojo.natives.javah.Javah;
import org.codehaus.mojo.natives.linker.Linker;
import org.codehaus.mojo.natives.linker.Ranlib;
import org.codehaus.plexus.logging.AbstractLogEnabled;
import org.codehaus.plexus.testing.PlexusTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The bundled components log through {@link AbstractLogEnabled}, so the container has to hand them a logger when it
 * injects them.
 */
@PlexusTest
class BundledComponentsLoggingTest {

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

    @Test
    void containerEnablesLoggingOnTheBundledComponents() throws Exception {
        assertNotNull(loggerOf(linker));
        assertNotNull(loggerOf(ranlib));
        assertNotNull(loggerOf(javah));
        assertNotNull(loggerOf(macosJavah));
    }

    private static Object loggerOf(Object component) throws Exception {
        Method getLogger = AbstractLogEnabled.class.getDeclaredMethod("getLogger");
        getLogger.setAccessible(true);
        return getLogger.invoke(component);
    }
}
