package org.vajradevam.minesweeper;

import javafx.application.Application;
import javafx.stage.Stage;
import org.vajradevam.minesweeper.view.GameView;

public class MinesweeperApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        GameView gameView = new GameView(primaryStage);
        gameView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
