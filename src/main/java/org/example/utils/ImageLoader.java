package org.example.utils;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

/**
 * Resolves image paths from either the classpath or the filesystem.
 */
public final class ImageLoader {
    private static final Logger LOG = LoggerFactory.getLogger(ImageLoader.class);
    private static final Set<String> MISSING = new HashSet<>();

    private ImageLoader() {
    }

    public static Image load(String path) {
        if (path == null || path.isBlank()) {
            LOG.warn("Image path is blank");
            return placeholder();
        }

        String normalized = path.trim();

        if (normalized.startsWith("jar:") || normalized.startsWith("file:") || normalized.startsWith("http:") || normalized.startsWith("https:")) {
            return new Image(normalized);
        }

        URL resource = ImageLoader.class.getResource(normalized);
        if (resource == null) {
            String resourcePath = normalized.startsWith("/") ? normalized.substring(1) : normalized;
            resource = ImageLoader.class.getClassLoader().getResource(resourcePath);
        }
        if (resource != null) {
            return new Image(resource.toExternalForm());
        }

        File file = new File(normalized);
        if (file.exists()) {
            return new Image(file.toURI().toString());
        }

        if (MISSING.add(path)) {
            LOG.warn("Image resource not found: {}", path);
        }
        return placeholder();
    }

    private static Image placeholder() {
        return new WritableImage(1, 1);
    }
}
