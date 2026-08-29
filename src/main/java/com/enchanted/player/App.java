package com.enchanted.player;

import com.enchanted.player.gui.PlayerWindow;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        PlayerWindow window = new PlayerWindow();
        window.show(primaryStage);
    }
}