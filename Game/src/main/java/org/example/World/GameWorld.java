package org.example.World;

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
    protected GameMap currentMap;
    private Player player;

    /**
     * Constructor for GameWorld
     *
     * @param player player instance used in the world
     */
    public GameWorld(Player player) {
    }

    public void addMap(GameMap map) {
        maps.put(map.getId(), map);
    }

    public void setPlayer(Player plr) {
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getCurrentMapID() {
        return currentMap.getId();
    }

    public GameMap getCurrentMap() {
    }

    /**
     * Sets the active map
     * If the map is not yet registered in the world its added automatically
     *
     * @param map map to become active
     */
    public void setCurrentMap(GameMap map) {
    }

    /**
     * Sets active map and moves player to (x,y)
     *
     * @param mapId ID of the destination map
     * @param x target player position on x
     * @param y target player position on y
     */
    public void changeMap(String mapId, int x, int y) {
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
