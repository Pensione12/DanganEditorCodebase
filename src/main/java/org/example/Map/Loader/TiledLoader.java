package org.example.Map.Loader;

import com.google.gson.*;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.Data.TiledObjectData;
import org.example.Map.Loader.Data.TiledTileSet;
import org.example.Map.Loader.Data.TiledTileSetInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.example.utils.ResourceLoader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;


/**
 * Loads and parses map data from Tiled TMJ files.
 * Parses objects, layers, ids, into better format.
 * Loads all essential info for futher usage in {@link MapLoader}
 * and stores them in {@link TiledMapData}.
 * Uses gson library for working with Jsons.
 */
public class TiledLoader {
    private static final Logger LOG = LoggerFactory.getLogger(TiledLoader.class);
    /**
     * Loads Tiled map data from a file.
     *
     * @param path path to the TMJ file
     * @return {@link TiledMapData} structure for holding info.
     */
    public static TiledMapData load(String path) {
        TiledMapData mpData = new TiledMapData();

        try {
            URL map = ResourceLoader.find(path);
            if (map == null) throw new IOException("Map not found: " + path);
            JsonObject json;
            try (var reader = new InputStreamReader(map.openStream(), StandardCharsets.UTF_8)) {
                json = JsonParser.parseReader(reader).getAsJsonObject();
            }
            mpData.width = json.get("width").getAsInt();
            mpData.height = json.get("height").getAsInt();

            JsonArray layers = json.getAsJsonArray("layers");
            JsonArray tileSets = json.getAsJsonArray("tilesets");

            for (JsonElement tsElement : tileSets) {
                JsonObject tsObj = tsElement.getAsJsonObject();
                LOG.info("INFO: Tileset JSON: {}", tsObj);
                int firstgid = tsObj.get("firstgid").getAsInt();

                String tsxSource = tsObj.get("source").getAsString();

                String source = tsxSource.replace('\\', '/');
                TiledTileSetInfo info = TileSetLoader.load(new URL(map, source), firstgid);
                if (info == null) {
                    String name = source.substring(source.lastIndexOf('/') + 1);
                    info = TileSetLoader.load(ResourceLoader.find("/GameAssets/Tilesets/" + name), firstgid);
                }

                if(info != null) {
                    mpData.tileSets.add(new TiledTileSet(info));
                } else {
                    LOG.error("ERROR: Tileset wasnt loaded. May contain visual bugs");
                }
            }

            for (JsonElement layerElement : layers) {
                JsonObject layer = layerElement.getAsJsonObject();
                String layerType = layer.get("type").getAsString();


                if (layerType.equals("tilelayer")) {
                    int width = layer.get("width").getAsInt();
                    int height = layer.get("height").getAsInt();

                    JsonArray data = layer.getAsJsonArray("data");
                    int[][] tiles = new int[height][width];

                    for (int idx = 0; idx < data.size(); idx++) {
                        int tileID = data.get(idx).getAsInt();
                        int x = idx % width;
                        int y = idx / width;

                        tiles[y][x] = tileID;
                    }
                    mpData.layers.add(tiles);
                }

                if (layerType.equals("objectgroup")) {
                    JsonArray objects = layer.getAsJsonArray("objects");

                    for (JsonElement objElement : objects) {
                        JsonObject obj = objElement.getAsJsonObject();

                        TiledObjectData data = new TiledObjectData();
                        if (obj.has("id")) {
                            data.id = obj.get("id").getAsInt();
                        }

                        if (obj.has("name")) {
                            data.name = obj.get("name").getAsString();
                        }

                        if (obj.has("class")) {
                            data.type = obj.get("class").getAsString();
                        } else if (obj.has("type")) {
                            data.type = obj.get("type").getAsString();
                        }

                        data.x = obj.get("x").getAsDouble();
                        data.y = obj.get("y").getAsDouble();
                        data.width = obj.get("width").getAsDouble();
                        data.height = obj.get("height").getAsDouble();

                        if (obj.has("properties")) {
                            JsonArray props = obj.getAsJsonArray("properties");

                            for (JsonElement propElement : props) {
                                JsonObject prop = propElement.getAsJsonObject();
                                String name = prop.get("name").getAsString();
                                JsonElement valueElement = prop.get("value");

                                Object value = getObject(valueElement);
                                data.properties.put(name, value);
                            }
                        }
                        mpData.objects.add(data);
                    }
                }
            }
            return mpData;
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot load map {}", path, exception);
            return new TiledMapData();
        }
    }

    private static Object getObject(JsonElement valueElement) {
        Object value;

        if (valueElement.isJsonPrimitive()) {
            JsonPrimitive prim = valueElement.getAsJsonPrimitive();
            if (prim.isNumber()) {
                value = prim.getAsInt();
            } else if (prim.isBoolean()) {
                value = prim.getAsBoolean();
            } else {
                value = prim.getAsString();
            }
        } else {
            value = null;
        }
        return value;
    }
}
