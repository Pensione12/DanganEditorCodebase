package org.example.UI;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Characters.NPC;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.World.GameWorld;

public class DynamicRenderer {

    public static void render(GraphicsContext gc, GameWorld game) {
        GameMap map = game.getCurrentMap();

//        for(NPC npc : map.getNPCs()) {
//            renderCharacter(gc, npc);
//        } sm.h like this

        renderPlayer(gc, game.getPlayer());
        renderInteractionsNotes(gc, game);

        //gc.drawImage(); // dont forget to add player animation logic in gamemapcharacter later
    }

    private static void renderPlayer(GraphicsContext gc, GameMapCharacter player) {
        renderCharacter(gc, player);
    }

//    private static void renderNPCs(GraphicsContext gc, GameWorld game) {
//        GameMap map = game.getCurrentMap();
//        //add npc in tiled? or read somehow his pos and store all npcs
//    }

    private static void renderInteractionsNotes(GraphicsContext gc, GameWorld game) {
        int x = game.getPlayer().getX();
        int y = game.getPlayer().getY();

        Interactable interactable = game.getInteractableAt(x,y);
        if(interactable == null) {
            return;
        }

        gc.fillText("!", x, y-10);
    }

    private static void renderCharacter(GraphicsContext gc, GameMapCharacter ch) {
        Image sprite = ch.getCurrentSprite();

        if (sprite == null) {
            System.out.println("sprite is null");
            return;
        }

        gc.drawImage(sprite, ch.getX() * 16, ch.getY() * 16, ch.getWidth(), ch.getHeight());
        System.out.println("rendering...");

    }
}
