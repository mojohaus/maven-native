package org.codehaus.mojo.natives.plugin;

import java.util.Map;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import org.codehaus.mojo.natives.javah.Javah;
import org.codehaus.mojo.natives.javah.JavahExecutable;
import org.codehaus.mojo.natives.javah.JavahMacOSExecutable;
import org.codehaus.mojo.natives.linker.ArchiveLinker;
import org.codehaus.mojo.natives.linker.DefaultRanlib;
import org.codehaus.mojo.natives.linker.Linker;
import org.codehaus.mojo.natives.linker.Ranlib;
import org.eclipse.sisu.space.BeanScanning;
import org.eclipse.sisu.space.SpaceModule;
import org.eclipse.sisu.space.URLClassSpace;
import org.eclipse.sisu.wire.WireModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/**
 * Looks the linker, ranlib and javah components up by role and hint through the Sisu index, the way the managers
 * receive them in a Maven run.
 */
class BundledComponentsTest {

    private static Injector injector;

    @BeforeAll
    static void createInjector() {
        ClassLoader loader = BundledComponentsTest.class.getClassLoader();
        injector = Guice.createInjector(new WireModule(new SpaceModule(new URLClassSpace(loader), BeanScanning.INDEX)));
    }

    @Test
    void archiveLinkerIsFoundUnderHintAr() {
        Map<String, Linker> linkers = injector.getInstance(Key.get(new TypeLiteral<Map<String, Linker>>() {}));

        assertInstanceOf(ArchiveLinker.class, linkers.get("ar"));
    }

    @Test
    void defaultRanlibIsFoundUnderHintDefault() {
        Map<String, Ranlib> ranlibs = injector.getInstance(Key.get(new TypeLiteral<Map<String, Ranlib>>() {}));

        assertInstanceOf(DefaultRanlib.class, ranlibs.get("default"));
    }

    @Test
    void javahImplementationsAreFoundUnderDefaultAndMacos() {
        Map<String, Javah> javahs = injector.getInstance(Key.get(new TypeLiteral<Map<String, Javah>>() {}));

        assertInstanceOf(JavahExecutable.class, javahs.get("default"));
        assertInstanceOf(JavahMacOSExecutable.class, javahs.get("macos"));
    }

    @Test
    void componentsAreCreatedPerLookup() {
        Key<Map<String, Linker>> key = Key.get(new TypeLiteral<Map<String, Linker>>() {});

        assertNotSame(
                injector.getInstance(key).get("ar"), injector.getInstance(key).get("ar"));
    }
}
