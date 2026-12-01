package org.example.Map;

import org.example.Map.Loader.MapLoader;
import org.example.World.GameWorld;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapLoaderTest {

    @Test
    void preservesFractionalObjectAndCharacterPositions(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("room.tmj");
        Files.writeString(path, """
                {
                  "width": 10,
                  "height": 10,
                  "tilesets": [],
                  "layers": [{
                    "type": "objectgroup",
                    "objects": [
                      {"type": "WALL", "x": 20.25, "y": 21.75, "width": 16, "height": 16},
                      {"type": "NPC", "name": "Test NPC", "x": 25.5, "y": 33.25,
                       "width": 0, "height": 0, "properties": [
                         {"name": "dialogue", "type": "string", "value": "shuichi_intro"}
                       ]}
                    ]
                  }]
                }
                """);

        GameMap map = MapLoader.loadMap(path.toString(), new GameWorld(null));
        assertEquals(20.25, map.getObjects().getFirst().getX());
        assertEquals(21.75, map.getObjects().getFirst().getY());
        assertEquals(25.5 / 16, map.getCharacters().getFirst().getX());
        assertEquals(33.25 / 16, map.getCharacters().getFirst().getY());
    }
}
