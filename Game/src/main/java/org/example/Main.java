package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interaction;
import org.example.Map.Objects.Door;
import org.example.World.GameWorld;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Scene scene = new Scene(root, 900, 900);
        primaryStage.setScene(scene);
        primaryStage.show();

        Player player = new Player(1,1, 1,1,
                new String[]{"smth"});
        GameWorld world = new GameWorld(player);
        GameMap map1 = new GameMap(100, "classroom", 100);
        GameMap map2 = new GameMap(100, "Halway", 100);

        world.setCurrentMap(map1);
        world.addMap(map2);

        System.out.println("Current map rn " + world.getCurrentMap().getId());

        Interaction interaction = new Interaction(player, world);

        Door door = new Door(10,10,1,1, "filename",
                "Halway", 2, 2);

        world.getCurrentMap().addObject(door);
        interaction.doInteraction();

        System.out.println("Current map rn " + world.getCurrentMap().getId());


    }

    public static void main(String[] args) {
        launch(args);
    }
}
