package org.codehaus.mojo.natives.linker;

import javax.inject.Named;

import java.io.File;

import org.codehaus.mojo.natives.NativeBuildException;
import org.codehaus.mojo.natives.util.CommandLineUtil;
import org.codehaus.plexus.util.cli.Commandline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named("default")
public class DefaultRanlib implements Ranlib {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    protected Logger getLogger() {
        return logger;
    }

    @Override
    public void run(File file) throws NativeBuildException {
        Commandline cl = new Commandline();

        cl.setExecutable("ranlib");

        cl.createArg().setValue(file.getAbsolutePath());

        CommandLineUtil.execute(cl, this.getLogger());
    }
}
