package org.example.UI.Controllers;

import javafx.stage.Stage;
import org.example.UI.View.GameView;
import org.example.UI.View.MainMenu;
import org.example.World.GameWorldLoader;
import org.example.utils.GameMusic;
import org.example.utils.VideoPlayer;

public final class ScreenController {
    private final Stage stage;
    private final GameMusic music = GameMusic.getInstance();
    private final MainMenu menu;
    private GameView game;

    public ScreenController(Stage stage) {
        this.stage = stage;
        menu = new MainMenu(this::startNewGame, stage::close);
        stage.setOnHidden(event -> close());
    }

    public void showMenu() {
        boolean fullscreen = stage.isFullScreen();
        closeGame();
        menu.show(stage);
        restoreFullscreen(fullscreen);
        music.playMenu();
    }

    private boolean startNewGame() {
        var world = GameWorldLoader.newGame();
        if (world.getCurrentMap() == null) return false;

        boolean fullscreen = stage.isFullScreen();
        game = new GameView(world, this::showMenu);
        music.stop();
        VideoPlayer.getInstance().playImmediately("/CutScenes/opening.mp4");
        game.show(stage);
        restoreFullscreen(fullscreen);
        return true;
    }

    private void restoreFullscreen(boolean fullscreen) {
        if (fullscreen && !stage.isFullScreen()) stage.setFullScreen(true);
    }

    private void closeGame() {
        if (game == null) return;
        game.close();
        game = null;
    }

    public void close() {
        closeGame();
        music.stop();
    }
}
