package org.example.UI.View.Renderers.HUD;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import javafx.scene.image.Image;
import org.example.utils.ImageLoader;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/** HUD measurements use the logical coordinates defined by GameViewport. */
public final class HudLayout {
    private static final String PATH = "/GameAssets/HUD/layout.json";
    private static final Logger LOG = LoggerFactory.getLogger(HudLayout.class);
    private static final JsonObject CONFIG = load();

    private final JsonObject values;

    private HudLayout(JsonObject values) {
        this.values = values;
    }

    public static HudLayout section(String name) {
        var section = CONFIG.get(name);
        return new HudLayout(section != null && section.isJsonObject() ? section.getAsJsonObject() : new JsonObject());
    }

    public double number(String key, double fallback) {
        var value = values.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) return fallback;

        double number = value.getAsDouble();
        return Double.isFinite(number) ? number : fallback;
    }

    public String asset(String key, String fallback) {
        var value = values.get(key);
        if (value == null) return fallback;
        if (value.isJsonNull()) return null;

        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : fallback;
    }

    public Image image(String key, String fallback) {
        String path = asset(key, fallback);
        if (path == null || path.isBlank()) return null;

        var image = ImageLoader.load(path);
        return image.isError() || image.getWidth() <= 1 || image.getHeight() <= 1 ? null : image;
    }

    private static JsonObject load() {
        try (var reader = ResourceLoader.openReader(PATH)) {
            if (reader != null) {
                var layout = JsonParser.parseReader(reader);
                if (layout.isJsonObject()) return layout.getAsJsonObject();
                LOG.warn("Expected an object in {}", PATH);
            }
        } catch (IOException | JsonParseException exception) {
            LOG.warn("Cannot load HUD layout {}", PATH, exception);
        }
        return new JsonObject();
    }
}
