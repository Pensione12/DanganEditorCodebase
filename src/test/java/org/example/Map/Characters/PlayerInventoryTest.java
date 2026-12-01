package org.example.Map.Characters;

import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlayerInventoryTest {

    @Test
    void addToInventory_addsItemOnlyOnce() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        InventoryItem key = new InventoryItem("key_dorm", "Dorm Key", ItemType.KEY,
                "/GameAssets/HUD/key_dorm.png", "");

        player.addItem(key);
        player.addItem(key);

        assertEquals(1, player.getInventory().size());
        assertTrue(player.getInventory().contains(key));
    }

    @Test
    void hasItem_isCaseInsensitive() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        InventoryItem key = new InventoryItem("key_dorm", "Dorm Key", ItemType.KEY,
                "/GameAssets/HUD/key_dorm.png", "");

        player.addItem(key);

        assertTrue(player.hasItem("Dorm Key"));
        assertTrue(player.hasItem("dorm key"));
        assertTrue(player.hasItem("DORM KEY"));
    }

    @Test
    void removeItemByName_removesMatchingItemAndKeepsOtherItems() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        InventoryItem key = new InventoryItem("key", "key", ItemType.KEY,
                "/GameAssets/HUD/key_dorm.png", "");

        InventoryItem note = new InventoryItem("note", "note", ItemType.NOTE,
                "/GameAssets/HUD/key_dorm.png", "");

        player.addItem(key);
        player.addItem(note);

        boolean removed = player.removeItemByName("key");

        assertTrue(removed);
        assertFalse(player.hasItem("key"));
        assertTrue(player.hasItem("note"));
        assertEquals(1, player.getInventory().size());
    }

    @Test
    void removeItemByName_returnsFalseWhenItemDoesNotExist() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        InventoryItem key = new InventoryItem("key", "key", ItemType.KEY,
                "/GameAssets/HUD/key_dorm.png", "");
        player.addItem(key);

        boolean removed = player.removeItemByName("key1");

        assertFalse(removed);
        assertEquals(1, player.getInventory().size());
        assertTrue(player.hasItem("key"));
    }
}