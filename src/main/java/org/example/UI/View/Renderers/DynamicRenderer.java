package org.example.UI.View.Renderers;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Objects.GameMapObject;
import org.example.Map.Objects.Item;
import org.example.UI.View.Renderers.HUD.DialogueHUDRenderer;
import org.example.World.GameWorld;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private static final Logger LOG = LoggerFactory.getLogger(DynamicRenderer.class);

    private static final Image INTERACT_ICON =
            new Image("file:" + "C:\\Users\\valor\\Downloads\\icons8-exclamation-mark-48.png");

    /**
     * {@link org.example.UI.View.GameView} uses it
     * Renders all dynamic objects for the current frame
     *
     * @param gc graphics context used for drawing
     * @param game current game world
     */
    public static void render(GraphicsContext gc, GameWorld game) {
        renderNPCs(gc, game);
        renderPlayer(gc, game.getPlayer());
        renderItems(gc, game);
        renderInteractionsNotes(gc, game);
    }

    /**
     * Renders {@link org.example.Map.Characters.Player}
     *
     * @param gc graphics context
     * @param player player
     */
    private static void renderPlayer(GraphicsContext gc, GameMapCharacter player) {
        renderCharacter(gc, player);
    }

    /**
     * Renders {@link org.example.Map.Characters.NPC}
     *
     * @param gc graphics context
     * @param game world, which will reach for npcs
     */
    private static void renderNPCs(GraphicsContext gc, GameWorld game) {
        GameMap map = game.getCurrentMap();

        for (GameMapCharacter character : map.getCharacters()) {
            renderCharacter(gc, character);
        }
    }

    /**
     * Renders notification that object near is interactable
     *
     * @param gc graphics context used for drawing
     * @param game world, which will reach for int.objs
     */
    private static void renderInteractionsNotes(GraphicsContext gc, GameWorld game) {
        double x = game.getPlayer().getX();
        double y = game.getPlayer().getY();

        Interactable interactable = game.getInteractableAt(x,y);
        if(interactable == null) {
            return;
        }

        double iX =  interactable.getX() + 5;
        double iY =  interactable.getY() - 20;

        gc.drawImage(INTERACT_ICON, iX, iY, 16, 16);

    }

    /**
     * Renders a {@link GameMapCharacter}
     *
     * @param gc graphics context
     * @param ch character to render
     */
    private static void renderCharacter(GraphicsContext gc, GameMapCharacter ch) {
        Image sprite = ch.getCurrentSprite();

        if (sprite == null) {
            LOG.warn("WARNING: npcsprite is null");
            return;
        }

        gc.drawImage(sprite, ch.getX() * 16, ch.getY() * 16, ch.getWidth(), ch.getHeight());

    }

    private static void renderItems(GraphicsContext gc, GameWorld game) {
        GameMap map = game.getCurrentMap();
        for (GameMapObject obj : map.getObjects()) {
            if (!(obj instanceof Item item)) {
                continue;
            }

            if (item.isPickedUp()) {
                continue;
            }

            String image = item.getImage();
            Image sprite = new Image(image);

            gc.drawImage(sprite, item.getX(), item.getY(), item.getWidth(), item.getHeight());
        }
    }
}
