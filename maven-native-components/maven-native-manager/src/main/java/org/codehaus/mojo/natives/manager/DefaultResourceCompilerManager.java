/*
 * The MIT License
 *
 * Copyright (c) 2004, The Codehaus
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies
 * of the Software, and to permit persons to whom the Software is furnished to do
 * so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.codehaus.mojo.natives.manager;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

import java.util.Map;

import org.codehaus.mojo.natives.compiler.ResourceCompiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named("native-resource-compiler-provider-manager")
@Singleton
public class DefaultResourceCompilerManager implements ResourceCompilerManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultResourceCompilerManager.class);

    private final Map<String, ResourceCompiler> providers;

    @Inject
    public DefaultResourceCompilerManager(Map<String, ResourceCompiler> providers) {
        this.providers = providers;

        if (providers.isEmpty()) {
            LOGGER.warn("No compiler providers configured.");
        }
    }

    @Override
    public ResourceCompiler getResourceCompiler(String providerType) throws NoSuchNativeProviderException {

        ResourceCompiler provider = providers.get(providerType);

        if (provider == null) {
            throw new NoSuchNativeProviderException(providerType);
        }

        return provider;
    }
}
