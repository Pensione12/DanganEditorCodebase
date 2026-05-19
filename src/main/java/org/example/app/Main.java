package org.example.app;
import javafx.application.Application;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import org.example.Map.Characters.Player;
import org.example.Sound.SoundManager;
import org.example.States.Chapter;
import org.example.States.SpriteStates;
import org.example.Map.GameMap;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.example.UI.View.GameView;
import org.example.World.GameWorld;
import org.example.World.GameWorldLoader;

import java.util.HashMap;
import java.util.Map;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        SoundManager.loadSound("shot", "/Sounds/shot.wav");
        SoundManager.loadSound("hit", "/Sounds/hit.wav");

        String basePath = "/sprites/characters/Nagito Komaeda";
        Map<SpriteStates, String> playerSprites = new HashMap<>();
        playerSprites.put(SpriteStates.STILL, basePath + "/STILL.png");
        playerSprites.put(SpriteStates.WALK1,  basePath + "/WALK1.png");
        playerSprites.put(SpriteStates.WALK2,  basePath + "/WALK1.png");
        playerSprites.put(SpriteStates.HAPPY, basePath + "/HAPPY.png");
        playerSprites.put(SpriteStates.EXCITED, basePath + "/EXCITED.png");

        Player player = new Player(16, 16, 12, 7, playerSprites, "Nagito Komaeda");

        GameWorld world = new GameWorld(player);
        world.setCurrent_chapter(Chapter.PROLOGUE);
        world.setCurrent_day(1);

        GameWorldLoader.loadDay(world);

        GameView gameView = new GameView(world);
        gameView.show(primaryStage);

        primaryStage.setTitle("Mystery");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
