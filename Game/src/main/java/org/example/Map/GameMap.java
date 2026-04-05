package org.example.Map;

import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.GameMapObject;

import java.util.ArrayList;
import java.util.List;

public class GameMap {

    private final String id;
    private final int width;
    private final int height;

    private List<GameMapObject> objs = new ArrayList<>();
    private List<int[][]> layers = new ArrayList<>();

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

    public boolean canMoveTo(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return false;
        }

        //later add check for player and colideable
        //but check only closest to him tiles
        return true;
    }

    public boolean addObject(GameMapObject object) {
        for(GameMapObject obj : objs) {
            if(obj.getX() == object.getX() && obj.getY() == object.getY()) {
                return false;
            }
        }
        objs.add(object);
        return true;
    }

    public Interactable getInteractable(int playerX, int playerY) {
        //add later, will ig return closest interactable
        // should return Interactable type obj
        Interactable closest = null;
        double minDist = Double.MAX_VALUE;

        for(GameMapObject obj : objs) {

            int posx = obj.getX();
            int posy = obj.getY();

            if (Math.abs(playerX - posx) > 1 || Math.abs(playerY - posy) > 1) {
                continue;
            }

            if(obj instanceof Interactable interactable && interactable.canBeInteracted()) {

                double dx = obj.getX() - playerX;
                double dy = obj.getY() - playerY;

                double distance = Math.sqrt(dx*dx + dy*dy);

                if(distance < minDist) {
                    minDist = distance;
                    closest = interactable;
                }
            }
        }
        return closest;
    }

   public void moveEntity(GameMapCharacter entity, int x, int y) {
        entity.setPosition(x, y);
   }

   public void moveObject(GameMapObject object, int x, int y) {
        object.setPosition(x,y);
   }
}
