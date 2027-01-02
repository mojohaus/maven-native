package org.codehaus.mojo.natives.plugin;

import javax.inject.Inject;
import javax.inject.Named;

import java.io.File;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.ArtifactHandler;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.artifact.versioning.VersionRange;
import org.codehaus.mojo.natives.linker.Ranlib;
import org.codehaus.mojo.natives.noop.NoopRanlib;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@MojoTest
class NativeRanlibMojoTest {

    @Inject
    @Named("noop")
    private Ranlib ranlib;

    @Test
    @InjectMojo(goal = "ranlib", pom = "src/test/resources/linker/plugin-config-ranlib.xml")
    void runsOnTheProjectArtifact(NativeRanlibMojo mojo) throws Exception {
        // simulate artifact
        ArtifactHandler artifactHandler = new DefaultArtifactHandler("exe");

        Artifact artifact = new DefaultArtifact(
                "test",
                "test",
                VersionRange.createFromVersion("1.0-SNAPSHOT"),
                "compile",
                "exe",
                null,
                artifactHandler);
        mojo.getProject().setArtifact(artifact);

        mojo.execute();

        assertEquals(
                new File(mojo.ranlibOutputDirectory.getAbsoluteFile(), "some-final-name.exe"),
                ((NoopRanlib) ranlib).getFile());
    }
}
