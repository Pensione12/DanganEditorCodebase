package org.example.Save;

import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interaction;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.ItemPickup;
import org.example.World.GameWorld;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class SaveManagerTest {
    private static final InventoryItem KEY = new InventoryItem("key_dorm", "Dorm Key", ItemType.KEY,
            "/GameAssets/HUD/key_dorm.png", "Opens the dorm.");

    @Test
    void awardedItemDoesNotHideMatchingPickup() {
        GameWorld world = world();
        world.getPlayer().addItem(KEY);
        var save = SaveManager.capture(world);

        GameWorld restored = world();
        var pickup = addKey(restored.getCurrentMap());
        var inventory = SaveManager.loadInventory(save);
        SaveManager.restoreMapObjects(restored, save, inventory);

        assertEquals(List.of(KEY), inventory);
        assertFalse(pickup.isPickedUp());
    }

    @Test
    void collectedKeyStaysCollectedAndDoorStaysUnlockedAfterKeyIsConsumed() {
        GameWorld world = world();
        var pickup = addKey(world.getCurrentMap());
        var door = addDoor(world.getCurrentMap());
        var interaction = new Interaction(world.getPlayer(), world);
        pickup.interact(interaction);
        door.interact(interaction);
        assertTrue(world.getPlayer().getInventory().isEmpty());
        assertFalse(door.isLocked());

        var save = SaveManager.capture(world);
        GameWorld restored = world();
        var restoredPickup = addKey(restored.getCurrentMap());
        var restoredDoor = addDoor(restored.getCurrentMap());
        var otherPickup = addKey(restored.getMaps().get("hallway"));
        SaveManager.restoreMapObjects(restored, save, SaveManager.loadInventory(save));

        assertTrue(restoredPickup.isPickedUp());
        assertFalse(restoredDoor.isLocked());
        assertFalse(otherPickup.isPickedUp());
    }

    @Test
    void legacySaveUsesNameToRestorePickupAndItemId() {
        Properties save = new Properties();
        save.setProperty("inventorySize", "1");
        save.setProperty("inventory.0.name", "key_dorm");
        save.setProperty("inventory.0.type", "KEY");

        GameWorld restored = world();
        var pickup = addKey(restored.getCurrentMap());
        var inventory = SaveManager.loadInventory(save);
        SaveManager.restoreMapObjects(restored, save, inventory);

        assertEquals("key_dorm", inventory.getFirst().id());
        assertTrue(pickup.isPickedUp());
    }

    private static GameWorld world() {
        var player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        var world = new GameWorld(player);
        world.setCurrentMap(new GameMap("dorm", 20, 20));
        world.addMap(new GameMap("hallway", 20, 20));
        return world;
    }

    private static ItemPickup addKey(GameMap map) {
        var pickup = new ItemPickup(40, 16, 16, 32, 32, KEY);
        assertTrue(map.addObject(pickup));
        return pickup;
    }

    private static Door addDoor(GameMap map) {
        var door = new Door(41, 16, 16, 48, 32, "hallway", 5, 7, true, null, KEY.id(), null);
        assertTrue(map.addObject(door));
        return door;
    }
}
