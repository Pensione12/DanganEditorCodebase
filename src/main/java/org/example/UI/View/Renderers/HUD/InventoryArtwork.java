package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.utils.ImageLoader;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Resolve legacy artwork only for display. Editor-supplied image paths take priority. */
final class InventoryArtwork {
    private static final String ICONS = "/GameAssets/Items/icons/";
    private static final String OLD_KEY = "/GameAssets/HUD/key_dorm.png";
    private final Map<String, Image> images = new HashMap<>();
    private final Map<Image, Image> thumbnails = new HashMap<>();

    private Image image(String path) {
        return images.computeIfAbsent(path, ImageLoader::load);
    }

    private Image resolve(InventoryItem item) {
        if (item == null) return image(ICONS + "empty.png");
        String path = item.image();
        // Older saves store the dorm key sprite for every gift.
        if (OLD_KEY.equals(path)) {
            if (item.type() == ItemType.GIFT) path = ICONS + item.id() + ".png";
            if (item.type() == ItemType.KEY) path = ICONS + "key.png";
        }
        if (!path.isBlank()) {
            Image art = image(path);
            if (!art.isError() && art.getWidth() > 1 && art.getHeight() > 1) return art;
        }
        return image(ICONS + item.type().name().toLowerCase(Locale.ROOT) + ".png");
    }

    void draw(GraphicsContext g, InventoryItem item, double cx, double cy, double side) {
        Image art = resolve(item);
        // Pre-filter large bundled illustrations once so small slots retain smooth outlines.
        if (side < 120 && art.getUrl() != null && art.getUrl().contains(ICONS)) {
            art = thumbnails.computeIfAbsent(art, full -> new Image(full.getUrl(), 104, 104, true, true));
        }
        if (art.isError() || art.getWidth() <= 1 || art.getHeight() <= 1) return;
        double scale = side / Math.max(art.getWidth(), art.getHeight());
        double width = art.getWidth() * scale, height = art.getHeight() * scale;
        g.drawImage(art, cx - width / 2, cy - height / 2, width, height);
    }
}
