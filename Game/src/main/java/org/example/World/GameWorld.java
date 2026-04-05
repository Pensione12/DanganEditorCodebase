package org.example.World;

import org.example.Map.GameMap;
import org.example.Map.Characters.Player;
import org.example.Map.Interactable;

import java.util.HashMap;
import java.util.Map;

public class GameWorld {

    private final Map<String, GameMap> maps = new HashMap<>();
    protected GameMap currentMap;
    private Player player;

    public GameWorld(Player player) {
        this.player = player;
    }

    public void addMap(GameMap map) {
        maps.put(map.getId(), map);
    }

    public void setPlayer(Player plr) {
        this.player = plr;
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getCurrentMapID() {
        return currentMap.getId();
    }

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public void setCurrentMap(GameMap map) {
        if(!(maps.containsKey(map.getId()))) {
            this.addMap(map);
        }
        this.currentMap = map;
    }

    public void changeMap(String mapId, int x, int y) {
        currentMap = maps.get(mapId);
        if(!maps.containsKey(mapId)) {
            System.out.println("ERROR: map not found" + mapId);
        }
        player.setPosition(x, y);
        System.out.println("changed map to..." + mapId);
    }

    public Interactable getInteractableAt(int x, int y) {
        return currentMap.getInteractable(x,y);
    }
}
