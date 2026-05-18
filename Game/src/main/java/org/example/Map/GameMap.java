package org.example.Map;

import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Objects.GameMapObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single map in the game.
 * Stores layers, objects such as walls, doors, and items
 * Also provides collision and interaction logic
 */
public class GameMap {

    private static final Logger LOG = LoggerFactory.getLogger(GameMap.class);
    /** Unique id for each map */
    private final String id;

    private final int width;
    private final int height;

    private List<GameMapObject> objs = new ArrayList<>();
    private List<GameMapCharacter> characters = new ArrayList<>();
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
        this.width = width;
        this.id = id;
        this.height = height;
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

    public void addCharacter(GameMapCharacter character) {
        characters.add(character);
    }

    public List<GameMapCharacter> getCharacters() {
        return characters;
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

        if (x < 0 || y < 0 || x >= width || y >= height) {
            LOG.warn("WARNING: Can't move to x: " + x + " y: " + y);
            return false;
        }

        int tileSize = 16;

        double playerLeft = x * tileSize;
        double playerTop = y * tileSize;
        double playerRight = playerLeft + tileSize;
        double playerBottom = playerTop + tileSize;

        for (GameMapObject obj : objs) {
            if (!(obj instanceof Colideable col) || !col.blocksMovement()) {
                continue;
            }
            if (overlaps(playerLeft, playerTop, playerRight, playerBottom,
                    obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight())) {
                return false;
            }
        }

        for (GameMapCharacter character : characters) {
            if (!(character instanceof Colideable col) || !col.blocksMovement()) {
                continue;
            }
            if (overlaps(playerLeft, playerTop, playerRight, playerBottom,
                    character.getX() * tileSize, character.getY() * tileSize,
                    character.getWidth(), character.getHeight())) {
                return false;
            }
        }

        return true;
    }

    private boolean overlaps(double left, double top, double right, double bottom,
                             double objLeft, double objTop, double objWidth, double objHeight) {
        double objRight = objLeft + objWidth;
        double objBottom = objTop + objHeight;

        return (left < objRight) &&
                (right > objLeft) &&
                (top < objBottom) &&
                (bottom > objTop);
    }

    /**
     * Adds a new object to the map
     * Objects with the same position will not be added for a second time
     *
     * @param object object for adding
     * @return true if the object was added successfully, false otherwise
     */
    public boolean addObject(GameMapObject object) {
        for(GameMapObject obj : objs) {
            if(obj.getX() == object.getX() && obj.getY() == object.getY()) {
                return false;
            }
        }
        objs.add(object);
        return true;
    }

    /**
     * Finds the closest interactable object near the player
     *
     * @param playerX player position on X
     * @param playerY player position on Y
     * @return nearest interactable object in interaction range, if not found = null
     */
    public Interactable getInteractable(double playerX, double playerY) {
        Interactable closest = null;
        double minDist = Double.MAX_VALUE;

        int tileSize = 16;

        double playerCenterX = playerX * tileSize + tileSize / 2.0;
        double playerCenterY = playerY * tileSize + tileSize / 2.0;

        double maxDist = 32;

        for (GameMapObject obj : objs) {
            if (obj instanceof Interactable interactable && interactable.canBeInteracted()) {
                double objCenterX = obj.getX() + obj.getWidth() / 2.0;
                double objCenterY = obj.getY() + obj.getHeight() / 2.0;

                double dx = objCenterX - playerCenterX;
                double dy = objCenterY - playerCenterY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < minDist && distance < maxDist) {
                    minDist = distance;
                    closest = interactable;
                }
            }
        }

        for (GameMapCharacter character : characters) {
            if (character instanceof Interactable interactable && interactable.canBeInteracted()) {
                double charCenterX = character.getX() * tileSize + character.getWidth() / 2.0;
                double charCenterY = character.getY() * tileSize + character.getHeight() / 2.0;

                double dx = charCenterX - playerCenterX;
                double dy = charCenterY - playerCenterY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < minDist && distance < maxDist) {
                    minDist = distance;
                    closest = interactable;
                }
            }
        }

        return closest;
    }

    /**
     * Moves a entity to the (x,y) position
     * @param entity character to be moved
     * @param x position on x to move
     * @param y position on y to move
     */
    public void moveEntity(GameMapCharacter entity, int x, int y) {
        entity.setPosition(x, y);
    }

    /**
     * Moves a object to the (x,y) position
     * @param object object to be moved
     * @param x position on x to move
     * @param y position on y to move
     */
    public void moveObject(GameMapObject object, int x, int y) {
        object.setPosition(x,y);
    }
}