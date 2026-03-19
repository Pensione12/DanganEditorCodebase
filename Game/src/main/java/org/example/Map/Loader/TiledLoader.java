package org.example.Map.Loader;

import com.google.gson.*;

import java.io.FileNotFoundException;
import java.io.FileReader;

public class TiledLoader {

    public static TiledMapData load(String path) {
        TiledMapData mpData = new TiledMapData();

        try {
            JsonObject json = JsonParser.parseReader(new FileReader(path)).getAsJsonObject();
            mpData.width = json.get("width").getAsInt();
            mpData.height = json.get("height").getAsInt();

            JsonArray layers = json.getAsJsonArray("layers");

            for(JsonElement layerElement : layers) {
                JsonObject layer = layerElement.getAsJsonObject();
                String layerType = layer.get("type").getAsString();


                if(layerType.equals("tilelayer")) {
                    int width = layer.get("width").getAsInt();
                    int height = layer.get("height").getAsInt();

                    JsonArray data = layer.getAsJsonArray("data");
                    int[][] tiles = new int[height][width];

                    for(int idx = 0; idx < data.size(); idx++) {
                        int tileID = data.get(idx).getAsInt();
                        int x = idx % width;
                        int y = idx / width;

                        tiles[y][x] = tileID;
                    }
                    mpData.tiles = tiles;
                }

                if(layerType.equals("objectgroup"))
                {
                    JsonArray objects = layer.getAsJsonArray("objects");

                    for(JsonElement objElement : objects) {
                        JsonObject obj = objElement.getAsJsonObject();

                        TiledObjectData data = new TiledObjectData();

                        if(obj.has("class")){
                            data.type = obj.get("class").getAsString();
                        } else if (obj.has("type")) {
                            data.type = obj.get("type").getAsString();
                        }

                        data.x = (int) obj.get("x").getAsDouble();
                        data.y = (int) obj.get("y").getAsDouble();
                        data.width = obj.get("width").getAsDouble();
                        data.height = obj.get("height").getAsDouble();

                        if(obj.has("properties")) {
                            JsonArray props = obj.getAsJsonArray("properties");

                            for(JsonElement propElement : props) {
                                JsonObject prop = propElement.getAsJsonObject();
                                String name = prop.get("name").getAsString();
                                JsonElement valueElement = prop.get("value");

                                Object value;

                                if(valueElement.isJsonPrimitive()) {
                                    JsonPrimitive prim = valueElement.getAsJsonPrimitive();

                                    if(prim.isNumber()) {
                                        value = prim.getAsInt();
                                    } else if (prim.isBoolean()) {
                                        value = prim.getAsBoolean();
                                    } else {
                                        value = prim.getAsString();
                                    }
                                } else {
                                    value = null;
                                }

                                data.properties.put(name, value);
                            }
                        }
                        mpData.objects.add(data);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: No such map found");
            throw new RuntimeException(e);
        } catch (Exception e) {
            System.out.println("ERROR: Exception occured pretty bad" + e);
        }
        return mpData;
    }
}
