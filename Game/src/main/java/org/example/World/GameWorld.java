package org.example.World;

import org.example.Dialogue.DialogueManager;
import org.example.Map.GameMap;
import org.example.Map.Characters.Player;
import org.example.Map.Interactable;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the global game world state
 * Stores the player, all loaded maps, and the currently active map
 * It also make basic world operations such as changing maps and
 * retrieving interactable objects near the player
 */
public class GameWorld {

    private final Map<String, GameMap> maps = new HashMap<>();
    private DialogueManager dialogueManager = new DialogueManager();
    protected GameMap currentMap;
    private Player player;


    /**
     * Constructor for GameWorld
     *
     * @param player player instance used in the world
     */
    public GameWorld(Player player) {
        this.player = player;
    }

    public void addMap(GameMap map) {
        if (map == null) {
            System.out.println("ERROR: tried to add null map");
            return;
        }

        maps.put(map.getId(), map);
        System.out.println("Added map: " + map.getId());
    }

    public void setPlayer(Player plr) {
    }

    public DialogueManager getDialogueManager() {
        return dialogueManager;
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getCurrentMapID() {
        return currentMap.getId();
    }

    public GameMap getCurrentMap() {
        return this.currentMap;
    }

    /**
     * Sets the active map
     * If the map is not yet registered in the world its added automatically
     *
     * @param map map to become active
     */
    public void setCurrentMap(GameMap map) {
        if(!(maps.containsKey(map.getId()))) {
            this.addMap(map);
        }
        this.currentMap = map;
    }
    /**
     * Sets active map and moves player to (x,y)
     *
     * @param mapId ID of the destination map
     * @param x target player position on x
     * @param y target player position on y
     */
    public void changeMap(String mapId, int x, int y) {
        currentMap = maps.get(mapId);
        if(!maps.containsKey(mapId)) {
            System.out.println("ERROR: map not found" + mapId);
        }

        GameMap nextMap = maps.get(mapId);

        System.out.println("Trying to change to: " + mapId);
        System.out.println("Available maps: " + maps.keySet());

        if (nextMap == null) {
            System.out.println("ERROR: map not found: " + mapId);
            System.out.println("Available maps: " + maps.keySet());
            return;
        }

        player.setPosition(x, y);
        System.out.println("changed map to..." + mapId);

    }

    /**
     * Finds the closest interactable object near the player
     *
     * @param x player position on X
     * @param y player position on Y
     * @return nearest interactable object in interaction range, if not found = null
     */
    public Interactable getInteractableAt(double x, double y) {
        return currentMap.getInteractable(x,y);
    }
}

