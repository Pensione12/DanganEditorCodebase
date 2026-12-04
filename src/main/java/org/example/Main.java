package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.UI.Controllers.ScreenController;

public class Main extends Application {
    private ScreenController screens;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mystery");
        primaryStage.setFullScreen(true);
        screens = new ScreenController(primaryStage);
        screens.showMenu();
    }

    @Override
    public void stop() {
        if (screens != null) screens.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
