package org.example.UI;
import javafx.application.Application;
import javafx.stage.Stage;
import org.example.Map.Characters.Player;
import org.example.Map.Characters.SpriteStates;
import org.example.Map.GameMap;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.UI.View.GameView;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.example.World.GameWorld;

import java.util.HashMap;
import java.util.Map;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        Map<SpriteStates, String> playerSprites = new HashMap<>();
        playerSprites.put(SpriteStates.STILL, "C:\\Users\\valor\\Downloads\\d-mode-nagito-komaeda-pixel-icon-29.png");
        playerSprites.put(SpriteStates.WALK1, "C:\\Users\\valor\\Downloads\\walk1.png");
        playerSprites.put(SpriteStates.WALK2, "C:\\Users\\valor\\Downloads\\Danganronpa_V3_Bonus_Mode_Nagito_Komaeda_Pixel_Icon_29.png");

        Player player = new Player(16, 16, 12, 7, playerSprites);

        GameWorld world = new GameWorld(player);

        String mapPath = "C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\MyDorm0.tmj";

        TiledMapData tiledMap = TiledLoader.load(mapPath);
        GameMap map = MapLoader.loadMap(mapPath);

        world.addMap(map);
        world.setCurrentMap(map);

        GameView gameView = new GameView(world, BackgroundRenderer.renderBackground(tiledMap));
        gameView.show(primaryStage);

        primaryStage.setTitle("Mystery");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
