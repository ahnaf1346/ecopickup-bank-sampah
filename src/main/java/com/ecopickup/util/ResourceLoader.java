package com.ecopickup.util;

import java.io.File;
import java.net.URL;

public class ResourceLoader {

    /**
     * Highly robust resource loader that attempts to find and return the URL
     * of a resource. This supports direct IDE run profiles (IntelliJ IDEA/Eclipse),
     * Maven CLI runs, JAR packages, and standard classloaders by using multiple
     * relative and absolute fallback paths.
     *
     * @param path The path to the resource (e.g., "/fxml/MainLayout.fxml")
     * @return The URL of the resource, or null if not found.
     */
    public static URL getResource(String path) {
        if (path == null) {
            return null;
        }

        // 1. Try standard Class-based resource lookup
        URL url = ResourceLoader.class.getResource(path);
        if (url != null) {
             return url;
        }

        // 2. Try ClassLoader-based lookup (no leading slash)
        String cleanPath = path.startsWith("/") ? path.substring(1) : path;
        url = ResourceLoader.class.getClassLoader().getResource(cleanPath);
        if (url != null) {
            return url;
        }

        // 3. Try Thread Context ClassLoader lookup
        try {
            ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
            if (contextClassLoader != null) {
                url = contextClassLoader.getResource(cleanPath);
                if (url != null) {
                    return url;
                }
            }
        } catch (Exception ignored) {
        }

        // 4. Try Direct File System lookup (Very common fallback if IntelliJ hasn't copied resources to target/classes yet)
        try {
            // Probe relative to the current project working directory
            File file = new File("src/main/resources" + (path.startsWith("/") ? path : "/" + path));
            if (file.exists() && file.isFile()) {
                return file.toURI().toURL();
            }
        } catch (Exception ignored) {
        }

        // 5. Try alternative standard directories in IntelliJ target folders
        try {
            File file = new File("target/classes" + (path.startsWith("/") ? path : "/" + path));
            if (file.exists() && file.isFile()) {
                return file.toURI().toURL();
            }
        } catch (Exception ignored) {
        }

        System.err.println("[ResourceLoader] WARNING: Resource not found for path: " + path);
        return null;
    }
}
