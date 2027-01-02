package org.codehaus.mojo.natives.msvc;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MSVC2019EnvFactoryTest {
    private static final Logger logger = LoggerFactory.getLogger(MSVC2019EnvFactoryTest.class);

    @Test
    @EnabledIfEnvironmentVariable(named = "VS160COMNTOOLS", matches = ".+")
    void msvc2019x64Env() {
        MSVC2019x64EnvFactory envFact = new MSVC2019x64EnvFactory();
        Map<String, String> env = envFact.getEnvironmentVariables();
        logger.info(envFact.getClass().getName() + "env=" + env);
        Map<String, String> envCaseInsenstiveKeys = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        envCaseInsenstiveKeys.putAll(env);
        assertTrue(envCaseInsenstiveKeys.containsKey("VSINSTALLDIR"));
        assertTrue(envCaseInsenstiveKeys.containsKey("INCLUDE"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_HOST_ARCH"));
        assertEquals("x64", envCaseInsenstiveKeys.get("VSCMD_ARG_HOST_ARCH"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_TGT_ARCH"));
        assertEquals("x64", envCaseInsenstiveKeys.get("VSCMD_ARG_TGT_ARCH"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "VS160COMNTOOLS", matches = ".+")
    void msvc2019x86Env() {
        MSVC2019x86EnvFactory envFact = new MSVC2019x86EnvFactory();
        Map<String, String> env = envFact.getEnvironmentVariables();
        logger.info(envFact.getClass().getName() + ":env=" + env);
        Map<String, String> envCaseInsenstiveKeys = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        envCaseInsenstiveKeys.putAll(env);
        assertTrue(envCaseInsenstiveKeys.containsKey("VSINSTALLDIR"));
        assertTrue(envCaseInsenstiveKeys.containsKey("INCLUDE"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_HOST_ARCH"));
        assertEquals("x86", envCaseInsenstiveKeys.get("VSCMD_ARG_HOST_ARCH"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_TGT_ARCH"));
        assertEquals("x86", envCaseInsenstiveKeys.get("VSCMD_ARG_TGT_ARCH"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "VS160COMNTOOLS", matches = ".+")
    void msvc2019x86AMD64Env() {
        MSVC2019x86AMD64EnvFactory envFact = new MSVC2019x86AMD64EnvFactory();
        Map<String, String> env = envFact.getEnvironmentVariables();
        logger.info(envFact.getClass().getName() + ":env=" + env);
        Map<String, String> envCaseInsenstiveKeys = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        envCaseInsenstiveKeys.putAll(env);
        assertTrue(envCaseInsenstiveKeys.containsKey("VSINSTALLDIR"));
        assertTrue(envCaseInsenstiveKeys.containsKey("INCLUDE"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_HOST_ARCH"));
        assertEquals("x86", envCaseInsenstiveKeys.get("VSCMD_ARG_HOST_ARCH"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_TGT_ARCH"));
        assertEquals("x64", envCaseInsenstiveKeys.get("VSCMD_ARG_TGT_ARCH"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "VS160COMNTOOLS", matches = ".+")
    void msvc2019amd64x864Env() {
        MSVC2019AMD64x86EnvFactory envFact = new MSVC2019AMD64x86EnvFactory();
        Map<String, String> env = envFact.getEnvironmentVariables();
        logger.info(envFact.getClass().getName() + ":env=" + env);
        Map<String, String> envCaseInsenstiveKeys = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        envCaseInsenstiveKeys.putAll(env);
        assertTrue(envCaseInsenstiveKeys.containsKey("VSINSTALLDIR"));
        assertTrue(envCaseInsenstiveKeys.containsKey("INCLUDE"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_HOST_ARCH"));
        assertEquals("x64", envCaseInsenstiveKeys.get("VSCMD_ARG_HOST_ARCH"));
        assertTrue(envCaseInsenstiveKeys.containsKey("VSCMD_ARG_TGT_ARCH"));
        assertEquals("x86", envCaseInsenstiveKeys.get("VSCMD_ARG_TGT_ARCH"));
    }
}
