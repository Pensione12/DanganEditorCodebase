package org.example.Map;

import org.example.Dialogue.DialogueLine;
import org.example.Dialogue.DialogueScene;
import org.example.Map.Characters.Player;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.Item;
import org.example.Map.Objects.ItemType;
import org.example.States.DialogueType;
import org.example.World.GameWorld;
import org.junit.jupiter.api.Test;
import org.example.States.SpriteStates;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InteractionTest {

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

        DialogueLine line = new DialogueLine("Nagito", SpriteStates.HAPPY, "Hello", DialogueType.IMPORTANT);
        DialogueScene dc = new DialogueScene("test", "start", "end", List.of(line));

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
    void lockedDoorWithRequiredItem_unlocksAndSends() {
        Player player = new Player(16, 16, 1, 1, Map.of(), "Nagito Komaeda");
        GameWorld world = new GameWorld(player);

        GameMap dorm = new GameMap("dorm", 20, 20);
        GameMap hallway = new GameMap("hallway", 20, 20);

        world.addMap(dorm);
        world.addMap(hallway);
        world.setCurrentMap(dorm);

        String path = "/GameAssets/HUD/key_dorm.png";

        Item dormKey = new Item(16, 16, 0, 0, "Dorm Key", ItemType.KEY, path);
        player.addtoInventory(dormKey);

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