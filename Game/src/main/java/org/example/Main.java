package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interaction;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.Map.Loader.TiledMapData;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.GameMapObject;
import org.example.World.GameWorld;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Scene scene = new Scene(root, 900, 900);
        primaryStage.setScene(scene);
        primaryStage.show();

        GameMap map = MapLoader.loadMap("C:\\Users\\valor\\Documents\\Tiled\\Jsons\\MyDorm1.tmj");

        System.out.println("=== MAP INFO ===");
        System.out.println("ID: " + map.getId());
        System.out.println("Size: " + map.getWidth() + " x " + map.getHeight());

        System.out.println("\n=== OBJECTS ===");

        for (GameMapObject obj : map.getObjects()) {

            System.out.println("Object: " + obj.getClass().getSimpleName());
            System.out.println("Position: " + obj.getX() + ", " + obj.getY());

            if (obj instanceof Door door) {
                System.out.println(" -> Target map: " + door.getTargetmapID());
                System.out.println(" -> Target pos: " + door.getTargetXpos() + ", " + door.getTargetYpos());
            }

            System.out.println("-------------------");
        }

        Player player = new Player(1,1,150,150, new String[] {"hi.txt"});
        GameWorld game = new GameWorld(player);

        game.setCurrentMap(map);

        Interaction interaction = new Interaction(player, game);

        interaction.doInteraction(game.getCurrentMap().getInteractable(player.getX(), player.getY()));
    }
    public static void main(String[] args) {
        launch(args);
    }
}
