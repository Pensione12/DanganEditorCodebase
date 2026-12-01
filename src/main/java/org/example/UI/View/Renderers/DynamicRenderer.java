package org.example.UI.View.Renderers;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Objects.GameMapObject;
import org.example.Map.Objects.ItemPickup;
import org.example.UI.View.Renderers.HUD.HudLayout;
import org.example.World.GameWorld;
import org.example.utils.ImageLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Renders the exploration characters, items, and interaction prompts in map coordinates. */
public class DynamicRenderer {
    private static final Logger LOG = LoggerFactory.getLogger(DynamicRenderer.class);
    private static final double TILE_SIZE = 16;
    private static final Color CHARACTER_SHADOW = Color.rgb(33, 28, 40, 0.23);
    private static final HudLayout UI = HudLayout.section("exploration");
    private static final Image INTERACT_ICON = UI.image("interactionIcon", "/GameAssets/HUD/mark.png");

    public static void render(GraphicsContext gc, GameWorld game, double seconds) {
        GameMap map = game.getCurrentMap();
        for (GameMapCharacter character : map.getCharacters()) {
            renderCharacter(gc, character, seconds);
        }
        renderCharacter(gc, game.getPlayer(), seconds);
        renderItems(gc, map, seconds);
        renderInteractionPrompt(gc, game, seconds);
    }

    private static void renderInteractionPrompt(GraphicsContext gc, GameWorld game, double seconds) {
        Player player = game.getPlayer();
        Interactable interactable = game.getInteractableAt(player.getX(), player.getY());
        if (interactable == null) {
            return;
        }

        double objectX = interactable.getX() + TILE_SIZE / 2;
        double objectY = interactable.getY();
        if (interactable instanceof GameMapCharacter character) {
            objectX = character.getX() * TILE_SIZE + character.getWidth() / 2.0;
            objectY = character.getY() * TILE_SIZE;
        } else if (interactable instanceof GameMapObject object) {
            objectX = object.getX() + object.getWidth() / 2;
        }
        if (INTERACT_ICON == null) return;

        double height = UI.number("interactionHeight", 16);
        double width = UI.number("interactionWidth", 0);
        if (width <= 0) width = height * INTERACT_ICON.getWidth() / INTERACT_ICON.getHeight();
        double lift = 2 * Math.sin(seconds * 5);
        gc.drawImage(INTERACT_ICON, objectX - width / 2, objectY - UI.number("interactionLift", 19) - lift, width, height);
    }

    private static void renderCharacter(GraphicsContext gc, GameMapCharacter character, double seconds) {
        Image sprite = character.getCurrentSprite();
        if (sprite == null || sprite.isError()) {
            LOG.warn("Missing exploration sprite for {}", character.getName());
            return;
        }

        double scale = Math.min(character.getWidth() / sprite.getWidth(), character.getHeight() / sprite.getHeight());
        double width = sprite.getWidth() * scale;
        double height = sprite.getHeight() * scale;
        double centerX = character.getX() * TILE_SIZE + character.getWidth() / 2.0;
        double groundY = character.getY() * TILE_SIZE + character.getHeight();
        double lift = 0.35 * (1 + Math.sin(seconds * 3 + character.getX() + character.getY()));
        boolean facingLeft = false;
        if (character instanceof Player player) {
            lift += player.getWalkLift();
            facingLeft = player.isFacingLeft();
        }
        gc.setFill(CHARACTER_SHADOW);
        gc.fillOval(centerX - width * 0.36, groundY - 1.7, width * 0.72, 3.4);

        gc.save();
        gc.translate(centerX, groundY - lift);
        gc.scale(facingLeft ? -1 : 1, 1);
        gc.drawImage(sprite, -width / 2, -height, width, height);
        gc.restore();
    }

    private static void renderItems(GraphicsContext gc, GameMap map, double seconds) {
        for (GameMapObject object : map.getObjects()) {
            if (!(object instanceof ItemPickup item) || item.isPickedUp()) {
                continue;
            }
            Image sprite = ImageLoader.load(item.item().image());
            if (sprite.isError()) {
                continue;
            }
            double scale = Math.min(item.getWidth() / sprite.getWidth(), item.getHeight() / sprite.getHeight());
            double width = sprite.getWidth() * scale;
            double height = sprite.getHeight() * scale;
            double x = item.getX() + (item.getWidth() - width) / 2;
            double y = item.getY() + (item.getHeight() - height) / 2;
            double lift = 0.9 * (1 + Math.sin(seconds * 4 + item.getX()));
            gc.drawImage(sprite, x, y - lift, width, height);
        }
    }
}
