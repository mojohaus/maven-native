package org.codehaus.mojo.natives.util;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class FileUtil {

    /**
     * Returns a relative path for the targetFile relative to the base directory.
     *
     * @param workingDirectory base directory as returned by File.getCanonicalPath()
     * @param targetFile target file
     * @return relative path of target file. Returns targetFile if there were no commonalities between the base and the
     *         target
     * @author Curt Arnold
     */
    public static File getRelativeFile(File workingDirectory, File targetFile) {
        try {
            //
            // remove trailing file separator
            //
            String canonicalBase = workingDirectory.getCanonicalFile().getAbsolutePath();

            if (canonicalBase.charAt(canonicalBase.length() - 1) == File.separatorChar) {
                canonicalBase = canonicalBase.substring(0, canonicalBase.length() - 1);
            }

            //
            // get canonical name of target and remove trailing separator
            //

            String canonicalTarget;

            if ("OS/400".equals(System.getProperty("os.name"))) {
                canonicalTarget = targetFile.getPath();
            } else {
                canonicalTarget = targetFile.getCanonicalPath();
            }

            if (canonicalTarget.charAt(canonicalTarget.length() - 1) == File.separatorChar) {
                canonicalTarget = canonicalTarget.substring(0, canonicalTarget.length() - 1);
            }

            if (canonicalTarget.equals(canonicalBase)) {
                return new File(".");
            }

            //
            // see if the prefixes are the same
            //
            if (canonicalBase.startsWith("\\\\")) {
                //
                // UNC file name, if target file doesn't also start with same
                // server name, don't go there
                int endPrefix = canonicalBase.indexOf('\\', 2);
                String prefix1 = canonicalBase.substring(0, endPrefix);
                String prefix2 = canonicalTarget.substring(0, endPrefix);
                if (!prefix1.equals(prefix2)) {
                    return new File(canonicalTarget);
                }
            } else {
                if (canonicalBase.startsWith(":\\", 1)) {
                    int endPrefix = 2;
                    String prefix1 = canonicalBase.substring(0, endPrefix);
                    String prefix2 = canonicalTarget.substring(0, endPrefix);
                    if (!prefix1.equals(prefix2)) {
                        return new File(canonicalTarget);
                    }
                } else {
                    if (canonicalBase.charAt(0) == '/') {
                        if (canonicalTarget.charAt(0) != '/') {
                            return new File(canonicalTarget);
                        }
                    }
                }
            }

            char separator = File.separatorChar;
            int lastSeparator = -1;
            int minLength = canonicalBase.length();

            if (canonicalTarget.length() < minLength) {
                minLength = canonicalTarget.length();
            }

            int firstDifference = minLength + 1;

            //
            // walk to the shorter of the two paths
            // finding the last separator they have in common
            for (int i = 0; i < minLength; i++) {
                if (canonicalTarget.charAt(i) == canonicalBase.charAt(i)) {
                    if (canonicalTarget.charAt(i) == separator) {
                        lastSeparator = i;
                    }
                } else {
                    firstDifference = lastSeparator + 1;
                    break;
                }
            }

            StringBuilder relativePath = new StringBuilder(50);

            //
            // walk from the first difference to the end of the base
            // adding "../" for each separator encountered
            //
            if (canonicalBase.length() > firstDifference) {
                relativePath.append("..");
                for (int i = firstDifference; i < canonicalBase.length(); i++) {
                    if (canonicalBase.charAt(i) == separator) {
                        relativePath.append(separator);
                        relativePath.append("..");
                    }
                }
            }

            if (canonicalTarget.length() > firstDifference) {
                //
                // append the rest of the target
                //

                if (relativePath.length() > 0) {
                    relativePath.append(separator);
                }

                relativePath.append(canonicalTarget.substring(firstDifference));
            }

            return new File(relativePath.toString());

        } catch (IOException ex) {
            // TODO more handling
        }

        return targetFile;
    }

    /**
     * Returns the extension of a file name or path, without the dot, or an empty string if the last path segment has
     * none.
     *
     * @param fileName file name or path
     * @return the extension, possibly empty
     */
    public static String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');

        return dot > fileName.lastIndexOf(File.separatorChar) ? fileName.substring(dot + 1) : "";
    }

    /**
     * Returns a file name or path without its extension and the dot in front of it, unchanged if there is none.
     *
     * @param fileName file name or path
     * @return the name without extension
     */
    public static String removeExtension(String fileName) {
        return getExtension(fileName).isEmpty() ? fileName : fileName.substring(0, fileName.lastIndexOf('.'));
    }

    public static File[] breakPaths(String paths) {
        String[] tokens = Arrays.stream(paths.split(","))
                .filter(token -> !token.isEmpty())
                .toArray(String[]::new);

        File[] files = new File[tokens.length];

        for (int i = 0; i < tokens.length; ++i) {
            files[i] = new File(tokens[i]);
        }

        return files;
    }

    /**
     * @param path String
     * @param baseDirectory String
     * @return relative path to a base directory if possible
     */
    public static String truncatePath(String path, String baseDirectory) {
        if (path.contains(baseDirectory)) {
            path = path.substring(path.indexOf(baseDirectory) + baseDirectory.length());
            if (path.startsWith(File.separator)) {
                path = path.substring(File.separator.length());
            }
        }
        return path;
    }
}
