package org.example.Map.Characters;

import org.example.Map.Objects.Item;
import org.example.Map.Objects.ItemType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlayerInventoryTest {

    @Test
    void addToInventory_addsItemOnlyOnce() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        Item key = new Item(16, 16, 0, 0, "Dorm Key", ItemType.KEY,
                "src/main/resources/GameAssets/HUD/key_dorm.png");

        player.addtoInventory(key);
        player.addtoInventory(key);

        assertEquals(1, player.getInventory().size());
        assertTrue(player.getInventory().contains(key));
    }

    @Test
    void hasItem_isCaseInsensitive() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        Item key = new Item(16, 16, 0, 0, "Dorm Key", ItemType.KEY,
                "src/main/resources/GameAssets/HUD/key_dorm.png");

        player.addtoInventory(key);

        assertTrue(player.hasItem("Dorm Key"));
        assertTrue(player.hasItem("dorm key"));
        assertTrue(player.hasItem("DORM KEY"));
    }

    @Test
    void removeItemByName_removesMatchingItemAndKeepsOtherItems() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        Item key = new Item(16, 16, 0, 0, "key", ItemType.KEY,
                "src/main/resources/GameAssets/HUD/key_dorm.png");

        Item note = new Item(16, 16, 0, 0, "note", ItemType.NOTE,
                "src/main/resources/GameAssets/HUD/key_dorm.png");

        player.addtoInventory(key);
        player.addtoInventory(note);

        boolean removed = player.removeItemByName("key");

        assertTrue(removed);
        assertFalse(player.hasItem("key"));
        assertTrue(player.hasItem("note"));
        assertEquals(1, player.getInventory().size());
    }

    @Test
    void removeItemByName_returnsFalseWhenItemDoesNotExist() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");

        Item key = new Item(16, 16, 0, 0, "key", ItemType.KEY,
                "src/main/resources/GameAssets/HUD/key_dorm.png");
        player.addtoInventory(key);

        boolean removed = player.removeItemByName("key1");

        assertFalse(removed);
        assertEquals(1, player.getInventory().size());
        assertTrue(player.hasItem("key"));
    }
}