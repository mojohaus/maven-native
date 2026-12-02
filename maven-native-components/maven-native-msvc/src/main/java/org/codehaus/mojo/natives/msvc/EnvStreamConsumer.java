package org.codehaus.mojo.natives.msvc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.codehaus.plexus.util.cli.StreamConsumer;

public class EnvStreamConsumer implements StreamConsumer {

    public static final String START_PARSING_INDICATOR =
            "================================This is the beginning of env parsing================================";

    private Map<String, String> envs = new HashMap<>();

    private boolean startParsing;

    @Override
    public void consumeLine(String line) {

        if (line.startsWith(START_PARSING_INDICATOR)) {
            this.startParsing = true;
            return;
        }

        if (this.startParsing) {
            String[] tokens = Arrays.stream(line.split("="))
                    .filter(token -> !token.isEmpty())
                    .toArray(String[]::new);
            if (tokens.length == 2) {
                envs.put(tokens[0], tokens[1]);
            }
        } else {
            System.out.println(line);
        }
    }

    public Map<String, String> getParsedEnv() {
        return this.envs;
    }
}
