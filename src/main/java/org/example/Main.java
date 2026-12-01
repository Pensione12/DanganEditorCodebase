package org.example;
import javafx.application.Application;
import javafx.stage.Stage;
import org.example.Map.Characters.Player;
import org.example.Save.SaveManager;
import org.example.States.Chapter;
import org.example.States.SpriteStates;
import org.example.UI.View.GameView;
import org.example.UI.View.MainMenu;
import org.example.World.GameWorld;
import org.example.World.GameWorldLoader;
import org.example.utils.GameMusic;
import org.example.utils.VideoPlayer;

import java.util.HashMap;
import java.util.Map;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mystery");
        var menu = new MainMenu(() -> startGame(primaryStage, false), primaryStage::close);
        primaryStage.setFullScreen(true);
        menu.show(primaryStage);
        GameMusic.getInstance().playMenu();
    }

    private boolean startGame(Stage stage, boolean resume) {
        stage.setFullScreen(true);
        String basePath = "/sprites/characters/Nagito Komaeda";
        Map<SpriteStates, String> playerSprites = new HashMap<>();
        playerSprites.put(SpriteStates.STILL, basePath + "/STILL.png");
        playerSprites.put(SpriteStates.WALK1,  basePath + "/WALK1.png");

        Player player = new Player(16, 16, 12, 7, playerSprites, "Nagito Komaeda");

        GameWorld world = new GameWorld(player);
        if (resume) {
            if (!SaveManager.load(world)) return false;
        } else {
            world.giveAllGifts();
            world.setCurrent_chapter(Chapter.PROLOGUE);
            world.setCurrent_day(1);
            GameWorldLoader.enterDay(world);
            if (world.getCurrentMap() == null) return false;

            GameMusic.getInstance().stop();
            VideoPlayer.getInstance().play("/CutScenes/opening.mp4");
        }

        boolean fullscreen = stage.isFullScreen();
        new GameView(world).show(stage);
        if (fullscreen && !stage.isFullScreen()) stage.setFullScreen(true);
        return true;
    }

    @Override
    public void stop() {
        GameMusic.getInstance().stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
