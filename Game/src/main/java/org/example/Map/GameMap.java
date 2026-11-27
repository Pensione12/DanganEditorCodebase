package org.example.Map;

import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.GameMapObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single map in the game.
 * Stores layers, objects such as walls, doors, and items
 * Also provides collision and interaction logic
 */
public class GameMap {

    /** Unique id for each map */
    private final String id;

    private final int width;
    private final int height;

    private List<GameMapObject> objs = new ArrayList<>();
    private List<int[][]> layers = new ArrayList<>();

    /**
     * Constuctor template for abstract class GameMap
     *
     * @param id unique map id
     * @param width map width
     * @param height map height
     *
     */
    public GameMap(String id, int width, int height) {
    }

    public String getId() {
        return this.id;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<GameMapObject> getObjects() {
        return this.objs;
    }

    public void setLayers(List<int[][]> layers) {
        this.layers = layers;
    }

    public List<int[][]> getLayers() {
        return layers;
    }

    /**
     * Checks whether move into x,y is allowed
     * Verifies map boundaries then for objects {@link Colideable}
     *
     *
     * @param x target X
     * @param y target Y
     * @return true if move is allowed
     */
    public boolean canMoveTo(double x, double y) {
        return null;
    }

    /**
     * Adds a new object to the map
     * Objects with the same position will not be added for a second time
     *
     * @param object object for adding
     * @return true if the object was added successfully, false otherwise
     */
    public boolean addObject(GameMapObject object) {
        return false;
    }

    /**
     * Finds the closest interactable object near the player
     *
     * @param playerX player position on X
     * @param playerY player position on Y
     * @return nearest interactable object in interaction range, if not found = null
     */
    public Interactable getInteractable(double playerX, double playerY) {
        return null;
    }

    /**
     * Moves a entity to the (x,y) position
     * @param entity character to be moved
     * @param x position on x to move
     * @param y position on y to move
     */
    public void moveEntity(GameMapCharacter entity, int x, int y) {
    }

    /**
     * Moves a object to the (x,y) position
     * @param object object to be moved
     * @param x position on x to move
     * @param y position on y to move
     */
    public void moveObject(GameMapObject object, int x, int y) {
    }
}
