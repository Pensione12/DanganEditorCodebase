package org.example.Map;

/**
 * Implementing this interface implies that object might be colideable
 * which means you can allow it to be passable thought or not
 */
public interface Colideable {
    /**
     * Determines whether this object blocks movement
     * @return true if movement through this object is not allowed
     */
    boolean blocksMovement();
}
