package org.example.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Resolves text resources from the classpath first and the filesystem second.
 */
public final class ResourceLoader {
    private static final Logger LOG = LoggerFactory.getLogger(ResourceLoader.class);

    private ResourceLoader() {
    }

    public static Reader openReader(String path) throws IOException {
        if (path == null || path.isBlank()) {
            throw new IOException("Resource path is blank");
        }

        String normalized = path.trim().replace('\\', '/');
        String absoluteResourcePath = normalized.startsWith("/") ? normalized : "/" + normalized;
        String resourcePath = absoluteResourcePath.substring(1);

        if (resourcePath.startsWith("src/main/resources/")) {
            resourcePath = resourcePath.substring("src/main/resources/".length());
            absoluteResourcePath = "/" + resourcePath;
        }

        InputStream stream = ResourceLoader.class.getResourceAsStream(absoluteResourcePath);
        if (stream == null) {
            stream = ResourceLoader.class.getClassLoader().getResourceAsStream(resourcePath);
        }
        if (stream != null) {
            return new InputStreamReader(stream, StandardCharsets.UTF_8);
        }

        File file = new File(normalized);
        if (file.exists()) {
            return new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
        }

        LOG.debug("Resource not found: {}", path);
        return null;
    }
}
