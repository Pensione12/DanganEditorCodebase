package org.example.Map;

import org.example.Map.Objects.Wall;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameMapTest {

    @Test
    void canMoveTo_returnsFalseOutsideMapBounds() {
        GameMap map = new GameMap("room", 10, 10);

        assertFalse(map.canMoveTo(-1, 0));
        assertFalse(map.canMoveTo(0, -1));
        assertFalse(map.canMoveTo(10, 0));
        assertFalse(map.canMoveTo(0, 10));
    }

    @Test
    void canMoveTo_returnsFalseWhenPositionOverlapsWall() {
        GameMap map = new GameMap("room", 10, 10);

        Wall wall = new Wall(16, 16, 32, 32);
        map.addObject(wall);

        assertFalse(map.canMoveTo(2, 2));
    }

    @Test
    void canMoveTo_returnsTrueWhenNoCollision() {
        GameMap map = new GameMap("room", 10, 10);

        Wall wall = new Wall(16, 16, 32, 32);
        map.addObject(wall);

        assertTrue(map.canMoveTo(1, 1));
        assertTrue(map.canMoveTo(3, 3));
    }

    @Test
    void addObject_doesNotAddTwoObjectsAtSamePosition() {
        GameMap map = new GameMap("room", 10, 10);

        Wall firstWall = new Wall(16, 16, 32, 32);
        Wall secondWall = new Wall(16, 16, 32, 32);

        assertTrue(map.addObject(firstWall));
        assertFalse(map.addObject(secondWall));
        assertEquals(1, map.getObjects().size());
    }
}