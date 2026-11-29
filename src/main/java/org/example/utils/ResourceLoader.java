package org.example.utils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Finds bundled resources and supports files supplied by the editor. */
public final class ResourceLoader {
    private ResourceLoader() {}

    public static URL find(String path) throws IOException {
        if (path == null || path.isBlank()) throw new IOException("Resource path is blank");
        String name = path.trim().replace('\\', '/');
        if (name.startsWith("src/main/resources/")) {
            name = name.substring("src/main/resources/".length());
        }
        URL resource = ResourceLoader.class.getResource(name.startsWith("/") ? name : "/" + name);
        if (resource != null) return resource;
        Path file = Path.of(path.trim());
        return Files.exists(file) ? file.toUri().toURL() : null;
    }

    public static Reader openReader(String path) throws IOException {
        URL resource = find(path);
        return resource == null ? null : new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8);
    }

    public static List<String> list(String folder, String extension) throws IOException {
        URL resource = find(folder);
        if (resource == null) return List.of();
        if (resource.openConnection() instanceof JarURLConnection jar) {
            jar.setUseCaches(false);
            String prefix = jar.getEntryName() + "/";
            try (var file = jar.getJarFile()) {
                return file.stream().map(entry -> entry.getName())
                        .filter(name -> name.startsWith(prefix) && name.endsWith(extension))
                        .filter(name -> !name.substring(prefix.length()).contains("/"))
                        .map(name -> "/" + name).sorted().toList();
            }
        }
        try (var files = Files.list(Path.of(resource.toURI()))) {
            return files.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(extension))
                    .map(name -> folder + "/" + name).sorted().toList();
        } catch (java.net.URISyntaxException exception) {
            throw new IOException(exception);
        }
    }
}
