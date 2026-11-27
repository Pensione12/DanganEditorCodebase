package org.example.UI.View.Renderers;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.World.GameWorld;

/**
 * Renders dynamic game objects that may change every frame.
 * For example:
 * - player
 * - NPCS
 * - interaction notes
 * Unlike {@link BackgroundRenderer}, this class works with the current game state
 * and draws objects based on their current position and sprite state
 */
public class DynamicRenderer {

    private static final Image INTERACT_ICON;

    /**
     * {@link org.example.UI.View.GameView} uses it
     * Renders all dynamic objects for the current frame
     *
     * @param gc graphics context used for drawing
     * @param game current game world
     */
    public static void render(GraphicsContext gc, GameWorld game) {
    }

    /**
     * Renders {@link org.example.Map.Characters.Player}
     *
     * @param gc graphics context
     * @param player player
     */
    private static void renderPlayer(GraphicsContext gc, GameMapCharacter player) {
//        renderCharacter(gc, player);
    }

    /**
     * Renders {@link org.example.Map.Characters.NPC}
     *
     * @param gc graphics context
     * @param game world, which will reach for npcs
     */
    private static void renderNPCs(GraphicsContext gc, GameWorld game) {

    }

    /**
     * Renders notification that object near is interactable
     *
     * @param gc graphics context used for drawing
     * @param game world, which will reach for int.objs
     */
    private static void renderInteractionsNotes(GraphicsContext gc, GameWorld game) {
    }

    /**
     * Renders a {@link GameMapCharacter}
     *
     * @param gc graphics context
     * @param ch character to render
     */
    private static void renderCharacter(GraphicsContext gc, GameMapCharacter ch) {
    }
}
