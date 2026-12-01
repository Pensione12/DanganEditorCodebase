package org.example.utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.scene.image.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Resolves dialogue portraits from each character's poses.json on the JavaFX thread. */
public final class PortraitLoader {
    private static final Logger LOG = LoggerFactory.getLogger(PortraitLoader.class);
    private static final int CACHE_SIZE = 16;

    private static final Map<String, Map<String, String>> CATALOGS = new HashMap<>();
    private static final LinkedHashMap<String, Image> IMAGES = new LinkedHashMap<>(CACHE_SIZE, .75f, true);

    private PortraitLoader() {}

    public static Image load(String speaker, String poseId) {
        if (speaker == null || speaker.isBlank()) return null;
        String folder = "/sprites/characters/" + speaker.strip() + "/";
        var poses = CATALOGS.computeIfAbsent(folder, PortraitLoader::readCatalog);
        var image = poseId == null ? null : loadImage(folder, poses.get(poseId));
        return image == null ? loadImage(folder, poses.get("neutral")) : image;
    }

    private static Map<String, String> readCatalog(String folder) {
        try (var reader = ResourceLoader.openReader(folder + "poses.json")) {
            if (reader == null) return Map.of();
            var poses = new Gson().fromJson(reader, new TypeToken<Map<String, String>>() {});
            return poses == null ? Map.of() : poses;
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot read poses in {}", folder, exception);
            return Map.of();
        }
    }

    private static Image loadImage(String folder, String file) {
        if (file == null || file.isBlank()) return null;
        String path = folder + file;
        if (IMAGES.containsKey(path)) return IMAGES.get(path);

        Image image = null;
        try {
            var resource = ResourceLoader.find(path);
            if (resource != null) {
                var loaded = new Image(resource.toExternalForm());
                if (!loaded.isError()) image = loaded;
            }
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot read portrait {}", path, exception);
        }

        IMAGES.put(path, image);
        if (IMAGES.size() > CACHE_SIZE) IMAGES.pollFirstEntry();
        return image;
    }
}
