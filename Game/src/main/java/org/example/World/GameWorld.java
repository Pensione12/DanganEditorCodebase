package org.example.World;

import org.example.Map.GameMap;
import org.example.Map.Characters.Player;

import java.util.HashMap;
import java.util.Map;

public class GameWorld {

    private final Map<String, GameMap> maps = new HashMap<>();
    private GameMap currentMap;
    private Player player;

    public void addMap(GameMap map) {
        maps.put(map.getId(), map);
    }

    public void setPlayer(Player plr) {
        this.player = plr;
    }

    public Player getPlayer() {
        return this.player;
    }

    public GameMap getCurrentMap() {
        return this.currentMap;
    }

    public void changeMap(String mapId, int x, int y) {
        currentMap = maps.get(mapId);
        player.setPosition(x, y);
        System.out.println("changed map to..." + mapId);
    }




}
