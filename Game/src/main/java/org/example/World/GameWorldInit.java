package org.example.World;

import org.example.Map.Characters.Player;

/**
 * Responsible for initializing the game world before gameplay starts
 * This class is intended to load game data for example:
 * name of the chapter
 * Maps
 * spawn positions
 *
 * from the file
 */
public class GameWorldInit extends GameWorld {

    /**
     * Constructor for GameWorld
     *
     * @param player player instance used in the world
     */
    public GameWorldInit(Player player) {
        super(player);
    }

    /**
     * Loads  world configuration from the given file
     *
     * @param path path to the  file
     */
    public void loadFromFile(String path) {
    }

    /**
     * Creates and returns a initialized game world
     * Uses loadFromFile
     *
     * @return initialized game world
     */
    public GameWorld createWorld() {
        return null;
    }
}
