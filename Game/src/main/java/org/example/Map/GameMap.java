package org.example.Map;

import java.util.ArrayList;
import java.util.List;

public class GameMap {

    private final String id;
    private final int width;
    private final int height;

    private List<GameMapObject> objs = new ArrayList<>();

    public GameMap(int width, String id, int height) {
        this.width = width;
        this.id = id;
        this.height = height;
    }

    public String getId() {
        return this.id;
    }

    public boolean addObject(GameMapObject object) {
        //dont forget to add check for posibility it cannot be added
        //still will return true fo now
        objs.add(object);
        return true;
    }

    public List<GameMapObject> getObjects() {
        return this.objs;
    }

    public boolean canMoveTo(int x, int y) {
        if(x<0 || y<0 || x >= width || y >= height) {
            return false;
        }

        //later add check for player and colideable
        //but check only closest to him tiles

        return true;
    }

    public void getInteractable() {
        //add later, will ig return closest interactable
        // should return Interactable type obj
        System.out.println("Got iteractable...");
    }
}
