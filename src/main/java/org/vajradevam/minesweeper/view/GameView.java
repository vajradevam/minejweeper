package org.vajradevam.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.vajradevam.minesweeper.controller.GameController;
import org.vajradevam.minesweeper.model.Board;
import org.vajradevam.minesweeper.model.Cell;
import org.vajradevam.minesweeper.model.Difficulty;
import org.vajradevam.minesweeper.model.LeaderboardEntry;
import org.vajradevam.minesweeper.util.LeaderboardManager;

import java.util.Optional;

public class GameView {
    private final Stage stage;
    private final GameController controller;
    private final LeaderboardManager leaderboardManager;
    private GridPane boardPane;
    private CellButton[][] cellButtons;
    private Label minesLabel;
    private Label timerLabel;
    private Button resetButton;
    private BorderPane root;

    public GameView(Stage stage) {
        this.stage = stage;
        this.controller = new GameController();
        this.leaderboardManager = new LeaderboardManager();

        controller.setOnTimerUpdate(this::updateTimer);
        controller.setOnGameStateChange(this::updateBoard);

        setupUI();
        controller.newGame(Difficulty.MEDIUM);
    }

    private void setupUI() {
        root = new BorderPane();
        root.setPadding(new Insets(10));

        VBox topPanel = createTopPanel();
        MenuBar menuBar = createMenuBar();

        VBox topContainer = new VBox(menuBar, topPanel);
        root.setTop(topContainer);

        boardPane = new GridPane();
        boardPane.setAlignment(Pos.CENTER);
        boardPane.setHgap(1);
        boardPane.setVgap(1);
        boardPane.setPadding(new Insets(10));
        root.setCenter(boardPane);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/org/vajradevam/minesweeper/styles.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Minesweeper");
        stage.setResizable(false);
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        Menu gameMenu = new Menu("Game");
        MenuItem newGameItem = new MenuItem("New Game");
        newGameItem.setOnAction(e -> controller.newGame(controller.getCurrentDifficulty()));

        MenuItem leaderboardItem = new MenuItem("Leaderboard");
        leaderboardItem.setOnAction(e -> showLeaderboard());

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> stage.close());

        gameMenu.getItems().addAll(newGameItem, new SeparatorMenuItem(), leaderboardItem,
                                   new SeparatorMenuItem(), exitItem);

        Menu difficultyMenu = new Menu("Difficulty");
        ToggleGroup difficultyGroup = new ToggleGroup();

        for (Difficulty difficulty : new Difficulty[]{Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD}) {
            RadioMenuItem item = new RadioMenuItem(difficulty.toString());
            item.setToggleGroup(difficultyGroup);
            item.setOnAction(e -> controller.newGame(difficulty));
            if (difficulty == Difficulty.MEDIUM) {
                item.setSelected(true);
            }
            difficultyMenu.getItems().add(item);
        }

        MenuItem customItem = new MenuItem("Custom...");
        customItem.setOnAction(e -> showCustomDialog());
        difficultyMenu.getItems().addAll(new SeparatorMenuItem(), customItem);

        menuBar.getMenus().addAll(gameMenu, difficultyMenu);
        return menuBar;
    }

    private VBox createTopPanel() {
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));

        HBox statusBar = new HBox(20);
        statusBar.setAlignment(Pos.CENTER);

        minesLabel = new Label("Mines: 0");
        minesLabel.getStyleClass().add("status-label");

        resetButton = new Button("😊");
        resetButton.getStyleClass().add("reset-button");
        resetButton.setOnAction(e -> controller.newGame(controller.getCurrentDifficulty()));

        timerLabel = new Label("Time: 0:00");
        timerLabel.getStyleClass().add("status-label");

        statusBar.getChildren().addAll(minesLabel, resetButton, timerLabel);
        panel.getChildren().add(statusBar);

        return panel;
    }

    private void updateBoard() {
        Board board = controller.getBoard();
        if (board == null) return;

        boolean dimensionsChanged = cellButtons == null ||
                                   cellButtons.length != board.getRows() ||
                                   cellButtons[0].length != board.getCols();

        boolean isNewGame = board.isFirstClick() && !board.isGameOver();

        if (dimensionsChanged || isNewGame) {
            createBoard(board);
        } else {
            refreshBoard();
        }

        updateMinesLabel();
        updateResetButton();

        if (board.isGameOver()) {
            handleGameOver();
        }

        stage.sizeToScene();
    }

    private void createBoard(Board board) {
        boardPane.getChildren().clear();
        cellButtons = new CellButton[board.getRows()][board.getCols()];

        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                Cell cell = board.getCell(i, j);
                CellButton button = new CellButton(cell);

                final int row = i;
                final int col = j;
                button.setupClickHandlers(
                    () -> controller.revealCell(row, col),
                    () -> controller.toggleFlag(row, col)
                );

                cellButtons[i][j] = button;
                boardPane.add(button, j, i);
            }
        }
    }

    private void refreshBoard() {
        Board board = controller.getBoard();
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                cellButtons[i][j].updateAppearance();
            }
        }
    }

    private void updateMinesLabel() {
        Board board = controller.getBoard();
        if (board != null) {
            minesLabel.setText("Mines: " + board.getRemainingMines());
        }
    }

    private void updateTimer() {
        timerLabel.setText("Time: " + controller.getFormattedTime());
    }

    private void updateResetButton() {
        Board board = controller.getBoard();
        if (board == null) return;

        if (board.isGameOver()) {
            resetButton.setText(board.isGameWon() ? "😎" : "😵");
        } else {
            resetButton.setText("😊");
        }
    }

    private void handleGameOver() {
        Board board = controller.getBoard();

        if (board.isGameWon()) {
            if (controller.getCurrentDifficulty() != Difficulty.CUSTOM) {
                int time = controller.getElapsedSeconds();
                if (leaderboardManager.isTopScore(time, controller.getCurrentDifficulty())) {
                    promptForName(time);
                } else {
                    showWinDialog(false);
                }
            } else {
                showWinDialog(false);
            }
        }
    }

    private void promptForName(int time) {
        TextInputDialog dialog = new TextInputDialog("Player");
        dialog.setTitle("Congratulations!");
        dialog.setHeaderText("You made it to the leaderboard!");
        dialog.setContentText("Enter your name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                LeaderboardEntry entry = new LeaderboardEntry(name.trim(), time,
                                                              controller.getCurrentDifficulty());
                leaderboardManager.addEntry(entry);
                showWinDialog(true);
            }
        });
    }

    private void showWinDialog(boolean isTopScore) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Won!");
        alert.setHeaderText("Congratulations!");

        String message = "You completed the game in " + controller.getFormattedTime() + "!";
        if (isTopScore) {
            message += "\nYou've made it to the leaderboard!";
        }
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showCustomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Custom Game");
        dialog.setHeaderText("Configure custom game settings");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        Spinner<Integer> rowsSpinner = new Spinner<>(5, 30, 16);
        Spinner<Integer> colsSpinner = new Spinner<>(5, 50, 16);
        Spinner<Integer> minesSpinner = new Spinner<>(1, 200, 40);

        grid.add(new Label("Rows:"), 0, 0);
        grid.add(rowsSpinner, 1, 0);
        grid.add(new Label("Columns:"), 0, 1);
        grid.add(colsSpinner, 1, 1);
        grid.add(new Label("Mines:"), 0, 2);
        grid.add(minesSpinner, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int rows = rowsSpinner.getValue();
            int cols = colsSpinner.getValue();
            int mines = minesSpinner.getValue();

            if (mines >= rows * cols) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Number of mines must be less than total cells!");
                alert.showAndWait();
                return;
            }

            controller.newGame(rows, cols, mines);
        }
    }

    private void showLeaderboard() {
        LeaderboardView leaderboardView = new LeaderboardView(leaderboardManager);
        leaderboardView.show();
    }

    public void show() {
        stage.show();
    }
}
