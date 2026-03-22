package org.example.UI;

import javafx.scene.canvas.GraphicsContext;
import org.example.Map.Characters.Player;
import org.example.World.GameWorld;

public class DynamicRenderer {

    public static void render(GraphicsContext gc, GameWorld game) {
        Player pl = game.getPlayer();
        //gc.drawImage(); // dont forget to add player animation logic in gamemapcharacter later
    }
}
