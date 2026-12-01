package org.example.Map;

import org.example.Dialogue.DialogueLine;
import org.example.Dialogue.DialogueScene;
import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.Map.Characters.Player;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.Data.TiledObjectData;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.ItemPickup;
import org.example.States.DialogueType;
import org.example.World.GameWorld;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InteractionTest {

    @Test
    void tiledPickupUsesCatalogItemAndCanOnlyBeCollectedOnce() {
        var player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        var world = new GameWorld(player);
        world.giveAllGifts();
        assertFalse(player.getInventory().isEmpty());
        assertTrue(player.getInventory().stream().allMatch(item -> item.type() == ItemType.GIFT));

        var data = new TiledMapData();
        var object = new TiledObjectData();
        object.id = 40;
        object.type = "ITEM";
        object.properties.put("itemId", "key_dorm");
        data.objects.add(object);
        var map = MapLoader.loadMap("dorm.tmj", world, data);
        var pickup = assertInstanceOf(ItemPickup.class, map.getObjects().getFirst());
        var interaction = new Interaction(player, world);

        pickup.interact(interaction);

        assertEquals(40, pickup.placementId());
        assertSame(world.findItem("key_dorm"), player.getInventory().getLast());
        assertFalse(pickup.canBeInteracted());
        assertTrue(player.removeItemById("key_dorm"));
        pickup.interact(interaction);
        assertFalse(player.getInventory().contains(world.findItem("key_dorm")));
    }

    @Test
    void doInteraction_withNullDoesNothing() {
        Player player = new Player(16, 16, 0, 0, Map.of(), "Nagito Komaeda");
        GameWorld world = new GameWorld(player);
        Interaction interaction = new Interaction(player, world);

        assertDoesNotThrow(() -> interaction.doInteraction(null));
    }

    @Test
    void doorInteraction_changesCurrentMapAndPlayerPosition() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        GameWorld world = new GameWorld(player);

        GameMap firstMap = new GameMap("classroom", 20, 20);
        GameMap secondMap = new GameMap("hallway", 20, 20);

        world.addMap(firstMap);
        world.addMap(secondMap);
        world.setCurrentMap(firstMap);

        DialogueLine line = new DialogueLine("Nagito", "happy", "Hello", DialogueType.IMPORTANT);
        DialogueScene dc = new DialogueScene("test", List.of(line));

        Door door = new Door(16, 16, 32, 32, "hallway",
                5, 7, false, "NULL", dc);

        Interaction interaction = new Interaction(player, world);

        door.interact(interaction);

        assertEquals("hallway", world.getCurrentMapID());
        assertEquals(5, player.getX());
        assertEquals(7, player.getY());
    }

    @Test
    void playerWithoutRequiredItem_doorDoesNotSendPlayerToTargetMap() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        GameWorld world = new GameWorld(player);

        GameMap dorm = new GameMap("dorm", 20, 20);
        GameMap hallway = new GameMap("hallway", 20, 20);

        world.addMap(dorm);
        world.addMap(hallway);
        world.setCurrentMap(dorm);

        Door door = new Door(16, 16, 32, 32,
                "hallway", 5, 7, true,
                "Dorm Key", null);

        Interaction interaction = new Interaction(player, world);

        door.interact(interaction);

        assertEquals("dorm", world.getCurrentMapID());
        assertEquals(1, player.getX());
        assertEquals(1, player.getY());
        assertTrue(door.isLocked());
    }

    @Test
    void doorWithMissingTarget_keepsKeyAndCurrentMap() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        GameWorld world = new GameWorld(player);
        GameMap dorm = new GameMap("dorm", 20, 20);
        world.addMap(dorm);
        world.setCurrentMap(dorm);

        InventoryItem key = new InventoryItem("key_dorm", "Dorm Key", ItemType.KEY, "/GameAssets/HUD/key_dorm.png", "");
        player.addItem(key);
        Door door = new Door(16, 16, 32, 32, "missing", 5, 7, true, "Dorm Key", null);

        door.interact(new Interaction(player, world));

        assertSame(dorm, world.getCurrentMap());
        assertEquals(1, player.getX());
        assertEquals(1, player.getY());
        assertTrue(door.isLocked());
        assertTrue(player.getInventory().contains(key));
    }

    @Test
    void lockedDoorWithRequiredItem_unlocksAndSends() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        GameWorld world = new GameWorld(player);

        GameMap dorm = new GameMap("dorm", 20, 20);
        GameMap hallway = new GameMap("hallway", 20, 20);

        world.addMap(dorm);
        world.addMap(hallway);
        world.setCurrentMap(dorm);

        String path = "/GameAssets/HUD/key_dorm.png";

        InventoryItem dormKey = new InventoryItem("key_dorm", "Dorm Key", ItemType.KEY, path, "");
        player.addItem(dormKey);

        int inv_size = player.getInventory().size();

        Door door = new Door(16, 16, 32, 32, "hallway",
                5, 7, true, "Dorm Key", null);

        Interaction interaction = new Interaction(player, world);
        door.interact(interaction);

        assertEquals("hallway", world.getCurrentMapID());
        assertEquals(5, player.getX());
        assertEquals(7, player.getY());
        assertEquals(player.getInventory().size(), inv_size-1);
        assertFalse(door.isLocked());
    }

}