/*
 * The MIT License
 *
 * Copyright (c) 2004, The Codehaus
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.codehaus.mojo.natives.plugin;

import javax.inject.Inject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.manager.ArtifactHandlerManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.codehaus.mojo.natives.NativeBuildException;
import org.codehaus.mojo.natives.linker.Linker;
import org.codehaus.mojo.natives.linker.LinkerConfiguration;
import org.codehaus.mojo.natives.manager.EnvFactoryManager;
import org.codehaus.mojo.natives.manager.LinkerManager;
import org.codehaus.mojo.natives.manager.NoSuchNativeProviderException;

/**
 * Link all previously built object and dependent library files into final build artifact
 */
@Mojo(name = "link", defaultPhase = LifecyclePhase.PACKAGE, requiresDependencyResolution = ResolutionScope.COMPILE)
public class NativeLinkMojo extends AbstractNativeMojo {

    @Inject
    public NativeLinkMojo(
            EnvFactoryManager envFactoryManager, LinkerManager manager, ArtifactHandlerManager artifactHandlerManager) {
        super(envFactoryManager);
        this.manager = manager;
        this.artifactHandlerManager = artifactHandlerManager;
    }

    /**
     * Override this property if permitted by compilerProvider
     *
     * @since 1.0-alpha-2
     */
    @Parameter(defaultValue = "generic", required = true)
    private String compilerProvider;

    /**
     * Default value is ${compilerProvider}
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private String linkerProvider;

    /**
     * Override this property if permitted by linkerProvider. Default to compilerType if not provided
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private String linkerExecutable;

    /**
     * Additional linker command options
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private List<String> linkerStartOptions;

    /**
     * Additional linker command options
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private List<String> linkerMiddleOptions;

    /**
     * Additional linker command options
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private List<String> linkerEndOptions;

    /**
     * Option to reorder dependency list, each item has the format of ${groupId}:${artifactId}
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private List<String> linkingOrderLibs;

    /**
     * Comma separated extension type to be installed/deployed. Use this option to deploy library file produced by dll
     * build on windows
     *
     * @since 1.0-alpha-2
     */
    @Parameter(defaultValue = "")
    private String linkerSecondaryOutputExtensions;

    /**
     * Where to place the final packaging
     *
     * @since 1.0-alpha-2
     */
    @Parameter(defaultValue = "${project.build.directory}", required = true)
    protected File linkerOutputDirectory;

    /**
     * The name of the generated file
     *
     * @since 1.0-alpha-8
     */
    @Parameter(defaultValue = "${project.build.finalName}", required = true)
    private String linkerFinalName;

    /**
     * The extension of the generated file. Unless specified, the extension of the main project artifact is used.
     *
     * @since 1.0-alpha-9
     */
    @Parameter(defaultValue = "${project.artifact.artifactHandler.extension}", required = true)
    private String linkerFinalNameExt;

    /**
     * Internal
     *
     * @since 1.0-alpha-2
     */
    private final LinkerManager manager;

    /**
     * Internal
     *
     * @since 1.0-alpha-2
     */
    private final ArtifactHandlerManager artifactHandlerManager;

    /**
     * Dependent libraries with version + classifier removed are copied to this directory to be linked to the build
     * artifact
     */
    @Parameter(defaultValue = "${project.build.directory}/lib", required = true)
    private File externalLibDirectory;

    /**
     * Option to install primary artifact as a classifier, useful to install/deploy debug artifacts
     *
     * @since 1.0-alpha-2
     */
    @Parameter
    private String classifier;

    /**
     * Attach the linker's outputs to maven project be installed/deployed. Turn this off if you have other mean of
     * deployment, for example using maven-assembly-plugin to deploy your own bundle
     *
     * @since 1.0-alpha-2
     */
    @Parameter(defaultValue = "true")
    private boolean attach;

    /**
     * For project with lots of object files on windows, turn this flag to resolve Windows commandline length limit
     *
     * @since 1.0-alpha-7
     */
    @Parameter(defaultValue = "false")
    private boolean usingLinkerResponseFile;

    /**
     * Enable this option to speed up linkage for large project with no dependencies changes
     *
     * @since 1.0-alpha-8
     */
    @Parameter(defaultValue = "false")
    private boolean checkStaleLinkage;

    @Override
    public void execute() throws MojoExecutionException {
        if (skip) {
            getLog().info("Skipping native linking (native.skip=true)");
            return;
        }

        if (this.classifier == null || this.classifier.isEmpty()) {
            this.classifier = null;
        }

        Linker linker = this.getLinker();

        this.config = this.createLinkerConfiguration();

        try {
            List<File> allCompilerOuputFiles = this.getAllCompilersOutputFileList();

            File outputFile = linker.link(config, allCompilerOuputFiles);
            allCompilerOuputFiles.clear();

            // to be used by post linker mojo like native:manifest
            @SuppressWarnings({"unused", "unchecked"})
            Object unchecked = this.getPluginContext().put(AbstractNativeMojo.LINKER_OUTPUT_PATH, outputFile);

        } catch (IOException | NativeBuildException ioe) {
            throw new MojoExecutionException(ioe.getMessage(), ioe);
        }

        if (this.attach) {
            this.attachPrimaryArtifact();

            this.attachSecondaryArtifacts();
        }
    }

    private LinkerConfiguration createLinkerConfiguration() throws MojoExecutionException {
        LinkerConfiguration config = new LinkerConfiguration();
        config.setWorkingDirectory(this.workingDirectory);
        config.setExecutable(this.linkerExecutable);
        config.setStartOptions(removeEmptyOptions(this.linkerStartOptions));
        config.setMiddleOptions(removeEmptyOptions(this.linkerMiddleOptions));
        config.setEndOptions(removeEmptyOptions(this.linkerEndOptions));
        config.setOutputDirectory(this.linkerOutputDirectory);
        config.setOutputFileName(this.linkerFinalName);
        config.setOutputFileExtension(this.linkerFinalNameExt);
        config.setExternalLibDirectory(this.externalLibDirectory);
        config.setExternalLibFileNames(this.getLibFileNames());
        config.setEnvFactory(this.getEnvFactory());
        config.setUsingLinkerResponseFile(usingLinkerResponseFile);
        config.setCheckStaleLinkage(this.checkStaleLinkage);

        return config;
    }

    private Linker getLinker() throws MojoExecutionException {
        Linker linker;

        try {
            if (this.linkerProvider == null) {
                this.linkerProvider = this.compilerProvider;
            }

            linker = this.manager.getLinker(this.linkerProvider);
        } catch (NoSuchNativeProviderException pe) {
            throw new MojoExecutionException(pe.getMessage());
        }

        return linker;
    }

    /**
     *
     */
    private void attachPrimaryArtifact() {
        Artifact artifact = this.project.getArtifact();

        if (null == this.classifier) {
            artifact.setFile(new File(
                    this.linkerOutputDirectory + "/" + this.project.getBuild().getFinalName() + "."
                            + this.project.getArtifact().getArtifactHandler().getExtension()));
        } else {
            // install primary artifact as a classifier

            DefaultArtifact clone = new DefaultArtifact(
                    artifact.getGroupId(),
                    artifact.getArtifactId(),
                    artifact.getVersionRange().cloneOf(),
                    artifact.getScope(),
                    artifact.getType(),
                    classifier,
                    artifact.getArtifactHandler(),
                    artifact.isOptional());

            clone.setRelease(artifact.isRelease());
            clone.setResolvedVersion(artifact.getVersion());
            clone.setResolved(artifact.isResolved());
            clone.setFile(artifact.getFile());

            if (artifact.getAvailableVersions() != null) {
                clone.setAvailableVersions(new ArrayList<>(artifact.getAvailableVersions()));
            }

            clone.setBaseVersion(artifact.getBaseVersion());
            clone.setDependencyFilter(artifact.getDependencyFilter());

            if (artifact.getDependencyTrail() != null) {
                clone.setDependencyTrail(new ArrayList<>(artifact.getDependencyTrail()));
            }

            clone.setDownloadUrl(artifact.getDownloadUrl());
            clone.setRepository(artifact.getRepository());

            clone.setFile(new File(
                    this.linkerOutputDirectory + "/" + this.project.getBuild().getFinalName() + "."
                            + this.project.getArtifact().getArtifactHandler().getExtension()));

            project.setArtifact(clone);
        }
    }

    private void attachSecondaryArtifacts() {
        final String[] tokens;
        if (this.linkerSecondaryOutputExtensions != null) {
            tokens = Arrays.stream(this.linkerSecondaryOutputExtensions.split(","))
                    .filter(token -> !token.isEmpty())
                    .toArray(String[]::new);
        } else {
            tokens = new String[0];
        }

        for (String token : tokens) {
            // TODO: shouldn't need classifier
            String type = token.trim();
            Artifact artifact = new DefaultArtifact(
                    project.getGroupId(),
                    project.getArtifactId(),
                    project.getVersion(),
                    this.classifier,
                    type,
                    null,
                    artifactHandlerManager.getArtifactHandler(type));
            artifact.setFile(new File(
                    this.linkerOutputDirectory + "/" + this.project.getBuild().getFinalName() + "." + token.trim()));

            project.addAttachedArtifact(artifact);
        }
    }

    private List<String> getLibFileNames() throws MojoExecutionException {
        List<String> libList = new ArrayList<>();

        Set<Artifact> artifacts = this.project.getArtifacts();

        for (Artifact artifact : artifacts) {
            if (INCZIP_TYPE.equals(artifact.getType())) {
                continue;
            }

            String libFileName = this.getDependencyFile(artifact, true).getName();

            libList.add(libFileName);
        }

        return this.reorderLibDependencies(libList);
    }

    /**
     * convert dependencyLinkingOrders to a file list
     *
     * @return
     */
    private List<String> getDependenciesFileOrderList() throws MojoExecutionException {
        List<String> list = new ArrayList<>();

        if (this.linkingOrderLibs != null) {
            for (String element : linkingOrderLibs) {
                Artifact artifact = lookupDependencyUsingGroupArtifactIdPair(element);

                if (artifact != null) {
                    String libFileName = this.getDependencyFile(artifact, false).getName();

                    list.add(libFileName);
                } else {
                    throw new MojoExecutionException(element + " not found on project dependencies.");
                }
            }
        }

        return list;
    }

    /**
     * Look up library in dependency list using groupId:artifactId key Note: we can not use project.artifactMap due the
     * introduction of inczip dependency where 2 dependency with the same artifactId and groupId, but differs by
     * extension type make the map not suitable for lookup
     *
     * @param groupArtifactIdPair
     * @return
     * @throws MojoExecutionException
     */
    private Artifact lookupDependencyUsingGroupArtifactIdPair(String groupArtifactIdPair)
            throws MojoExecutionException {
        String[] tokens = Arrays.stream(groupArtifactIdPair.split(":"))
                .filter(token -> !token.isEmpty())
                .toArray(String[]::new);

        if (tokens.length != 2) {
            throw new MojoExecutionException("Invalid groupId and artifactId pair: " + groupArtifactIdPair);
        }

        Set<Artifact> allDependencyArtifacts = project.getArtifacts();

        for (Artifact artifact : allDependencyArtifacts) {
            if (INCZIP_TYPE.equals(artifact.getType())) {
                continue;
            }

            if (tokens[0].equals(artifact.getGroupId()) && tokens[1].equals(artifact.getArtifactId())) {
                return artifact;
            }
        }

        return null;
    }

    private List<String> reorderLibDependencies(List<String> libs) throws MojoExecutionException {
        List<String> requestedOrderList = getDependenciesFileOrderList();

        if (!requestedOrderList.isEmpty()) {
            // remove from original list first
            for (String s : requestedOrderList) {
                libs.remove(s);
            }

            requestedOrderList.addAll(libs);

            return requestedOrderList;
        } else {
            return libs;
        }
    }

    private File getDependencyFile(Artifact artifact, boolean doCopy) throws MojoExecutionException {

        File newLocation = new File(
                this.externalLibDirectory,
                artifact.getArtifactId() + "." + artifact.getArtifactHandler().getExtension());

        try {
            if (doCopy
                    && !artifact.getFile().isDirectory()
                    && (!newLocation.exists()
                            || newLocation.lastModified() <= artifact.getFile().lastModified())) {
                Files.createDirectories(newLocation.toPath().getParent());
                Files.copy(artifact.getFile().toPath(), newLocation.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ioe) {
            throw new MojoExecutionException(
                    "Unable to copy dependency to staging area.  Could not copy " + artifact.getFile() + " to "
                            + newLocation,
                    ioe);
        }

        return newLocation;
    }

    // //////////////////////////////////// UNIT TEST HELPERS
    // //////////////////////////////////

    /**
     * For unit test only
     */
    private LinkerConfiguration config;

    protected LinkerConfiguration getLgetLinkerConfiguration() {
        return this.config;
    }
}
