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
    private List<GameMapCharacter> characters = new ArrayList<>();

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
            System.out.println("Cant");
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
            double objLeft = obj.getX();
            double objTop = obj.getY();
            double objRight = objLeft + obj.getWidth();
            double objBottom = objTop + obj.getHeight();

            boolean overlaps = (playerLeft < objRight) &&
                    (playerRight > objLeft) && (playerTop < objBottom)
                    && (playerBottom > objTop);

            if (overlaps) {
                return false;
            }
        }

        return true;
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
        //add later, will ig return closest interactable
        // should return Interactable type obj
        Interactable closest = null;
        double minDist = Double.MAX_VALUE;
        double maxDist = 1.0 * 16;

        for(GameMapObject obj : objs) {

            double posx = obj.getX();
            double posy = obj.getY();

            if(obj instanceof Interactable interactable && interactable.canBeInteracted()) {

                double dx = obj.getX() - playerX * 16;
                double dy = obj.getY() - playerY * 16;

                double distance = Math.sqrt(dx*dx + dy*dy);

                if(distance < minDist && distance < maxDist) {
                    minDist = distance;
                    closest = interactable;
                }
            }
        }
        System.out.println(closest);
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

