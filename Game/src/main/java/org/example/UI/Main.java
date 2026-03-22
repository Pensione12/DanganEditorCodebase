package org.example.UI;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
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

        Player player = new Player(1,1,185,192, new String[] {"hi.txt"});
        GameWorld game = new GameWorld(player);

        GameMap map = MapLoader.loadMap("C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\MyDorm0.tmj");
        GameMap hallway = MapLoader.loadMap("C:\\Users\\valor\\Documents\\Tiled\\hallway.tmj");

        game.addMap(map);
        game.addMap(hallway);

        game.setCurrentMap(map);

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

        TiledMapData map1 = TiledLoader.load("C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\MyDorm0.tmj");

        Canvas canvas = new Canvas(800, 600);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        root.setCenter(canvas);
        gc.save();
        gc.scale(2, 2);
        gc.setImageSmoothing(false);
        WritableImage bg = BackgroundRenderer.renderBackground(map1);
        gc.restore();

        primaryStage.setScene(scene);
        primaryStage.show();


        Interaction interaction = new Interaction(player, game);

//        Interactable obj = interaction.world().getInteractableAt(player.getX(), player.getY());
//        if(obj != null) {
//            obj.interact(interaction);
//        }

        System.out.println("Cur level " + game.getCurrentMap());
    }
    public static void main(String[] args) {
        launch(args);
    }
}
