package org.example.Inventory;

public record InventoryItem(String id, String name, ItemType type, String image, String description) {
    public InventoryItem {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item ID and name are required");
        }
        type = type == null ? ItemType.NORMAL : type;
        image = image == null ? "" : image;
        description = description == null ? "" : description;
    }
}
