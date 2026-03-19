package org.example.Map.Loader;

import org.example.Map.GameMap;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.GameMapObject;
import org.example.Map.Objects.Wall;

import java.io.FileReader;

public class MapLoader {

    public static GameMap loadMap(String path) {
        TiledMapData tiledData = TiledLoader.load(path);

        GameMap map = new GameMap(getMapID(path), tiledData.width, tiledData.height);

        map.setLayers(tiledData.layers);

        for(TiledObjectData objData : tiledData.objects) {
            GameMapObject obj = null;
            System.out.println("Got obj type" + objData.type.toUpperCase());
            switch (objData.type.toUpperCase()) {
                case "DOOR":
                    String targetMapID = objData.properties.get("targetMapID").toString();
                    int targetX = (int) objData.properties.get("targetX");
                    int targetY = (int) objData.properties.get("targetY");

                    obj = new Door(objData.width, objData.height, objData.x, objData.y, targetMapID, targetX, targetY);
                    break;

                case "WALL":
                    obj = new Wall(objData.width, objData.height, objData.x, objData.y);
                    break;
            }

            if(obj != null) {
                map.addObject(obj);
            }
        }

        return map;
    }

    private static String getMapID(String path) {
        String filename = new java.io.File(path).getName();
        return filename.replace(".tmj", "");
    }
}
