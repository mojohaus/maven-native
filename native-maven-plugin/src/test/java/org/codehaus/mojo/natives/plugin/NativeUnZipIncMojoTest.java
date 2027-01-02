package org.codehaus.mojo.natives.plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.artifact.versioning.VersionRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.apache.maven.api.plugin.testing.MojoExtension.setVariableValueToObject;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

@MojoTest
class NativeUnZipIncMojoTest {

    @TempDir
    private Path directory;

    /**
     * {@code project.getArtifacts()} holds the direct and the transitive dependencies.
     */
    @Test
    @InjectMojo(goal = "unzipinc", pom = "src/test/resources/unzipinc/plugin-config.xml")
    void unpacksDirectAndTransitiveIncZipDependencies(NativeUnZipIncMojo mojo) throws Exception {
        File includes = directory.resolve("include").toFile();
        setVariableValueToObject(mojo, "dependencyIncludeDirectory", includes);
        setVariableValueToObject(
                mojo,
                "dependencyIncZipMarkerDirectory",
                directory.resolve("markers").toFile());
        mojo.setPluginContext(new HashMap<>());

        Artifact direct = artifact("direct", "inczip");
        mojo.project.setDependencyArtifacts(new HashSet<>(Arrays.asList(direct)));
        mojo.project.setArtifacts(
                new HashSet<>(Arrays.asList(direct, artifact("transitive", "inczip"), artifact("ignored", "jar"))));

        mojo.execute();

        String[] unpacked = includes.list();
        Arrays.sort(unpacked);
        assertArrayEquals(new String[] {"direct.h", "transitive.h"}, unpacked);
        assertEquals(Boolean.TRUE, mojo.getPluginContext().get(AbstractNativeMojo.INCZIP_FOUND));
    }

    /**
     * @return an artifact whose archive holds the file {@code <artifactId>.h}
     */
    private Artifact artifact(String artifactId, String type) throws IOException {
        Path archive = directory.resolve(artifactId + "." + type);
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(archive))) {
            zip.putNextEntry(new ZipEntry(artifactId + ".h"));
            zip.closeEntry();
        }

        Artifact artifact = new DefaultArtifact(
                "com.example",
                artifactId,
                VersionRange.createFromVersion("1.0"),
                "compile",
                type,
                null,
                new DefaultArtifactHandler(type));
        artifact.setFile(archive.toFile());
        return artifact;
    }
}
