package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.example.Map.Objects.Item;
import org.example.World.GameWorld;
import org.example.utils.ImageLoader;


/**
 * Renders the player's inventory overlay.
 * The inventory HUD is drawn only when the inventory is open. It displays a
 * panel and the items currently stored in the players inventory.
 */
public class InventoryHUDRenderer {

    private static final double BOX_X = 0;
    private static final double BOX_Y = 0;
    private static final double BOX_W = 230;
    private static final double BOX_H = 100;

    /**
     * Draws the inventory HUD when the inventory is open.
     *
     * @param gc graphics context
     * @param game GameWorld for info about inventory
     */
    public static void render(GraphicsContext gc, GameWorld game) {
        if (!game.isInventoryOpen()) {
            return;
        }

        gc.save();
        gc.translate(400 - BOX_W, 300 - BOX_H);
        gc.scale(2, 2);
        drawInventoryBox(gc);
        drawItems(gc, game);
        gc.restore();
    }

    private static void drawInventoryBox(GraphicsContext gc) {
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillRoundRect(BOX_X, BOX_Y, BOX_W, BOX_H, 12, 12);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(BOX_X, BOX_Y, BOX_W, BOX_H, 12, 12);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 14));
        gc.fillText("Inventory", BOX_X + 15, BOX_Y + 20);
    }

    private static void drawItems(GraphicsContext gc, GameWorld game) {
        int size = 32;
        int gap = 8;

        double startX = BOX_X + 15;
        double startY = BOX_Y + 38;

        int maxColumns = (int) ((BOX_W - 30) / (size + gap));

        for (int i = 0; i < game.getPlayer().getInventory().size(); i++) {
            Item item = game.getPlayer().getInventory().get(i);

            int col = i % maxColumns;
            int row = i / maxColumns;

            double x = startX + col * (size + gap);
            double y = startY + row * (size + gap);

            if (y + size > BOX_Y + BOX_H - 8) {
                break;
            }

            gc.setFill(Color.rgb(255, 255, 255, 0.15));
            gc.fillRoundRect(x - 3, y - 3, size + 6, size + 6, 6, 6);

            String image = item.getImage();
            Image sprite = ImageLoader.load(image);

            gc.drawImage(
                    sprite, x, y, size, size
            );
        }
    }
}
