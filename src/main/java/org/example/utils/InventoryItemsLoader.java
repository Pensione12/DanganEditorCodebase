package org.example.utils;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.example.Inventory.InventoryItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class InventoryItemsLoader {
    private static final Logger LOG = LoggerFactory.getLogger(InventoryItemsLoader.class);

    public static Map<String, InventoryItem> load(String path) {
        try (var reader = ResourceLoader.openReader(path)) {
            if (reader == null) {
                LOG.warn("Item catalog not found: {}", path);
                return Map.of();
            }

            var items = new Gson().fromJson(reader, InventoryItem[].class);
            if (items == null) {
                return Map.of();
            }

            Map<String, InventoryItem> catalog = new LinkedHashMap<>();
            for (var item : items) {
                if (item == null || catalog.putIfAbsent(item.id(), item) != null) {
                    throw new JsonParseException("Missing item or duplicate item ID");
                }
            }
            return Collections.unmodifiableMap(catalog);
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot load item catalog {}", path, exception);
            return Map.of();
        }
    }
}
