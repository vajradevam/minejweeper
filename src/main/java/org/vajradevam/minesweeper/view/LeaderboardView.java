package org.vajradevam.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.vajradevam.minesweeper.model.Difficulty;
import org.vajradevam.minesweeper.model.LeaderboardEntry;
import org.vajradevam.minesweeper.util.LeaderboardManager;

import java.util.List;

public class LeaderboardView {
    private final LeaderboardManager leaderboardManager;
    private final Stage stage;
    private TabPane tabPane;

    public LeaderboardView(LeaderboardManager leaderboardManager) {
        this.leaderboardManager = leaderboardManager;
        this.stage = new Stage();
        setupUI();
    }

    private void setupUI() {
        stage.setTitle("Leaderboard");
        stage.initModality(Modality.APPLICATION_MODAL);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        for (Difficulty difficulty : new Difficulty[]{Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD}) {
            Tab tab = new Tab(difficulty.name());
            tab.setContent(createLeaderboardTable(difficulty));
            tabPane.getTabs().add(tab);
        }

        root.setCenter(tabPane);

        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setPadding(new Insets(10, 0, 0, 0));

        Button clearButton = new Button("Clear All");
        clearButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Clear Leaderboard");
            alert.setHeaderText("Are you sure?");
            alert.setContentText("This will clear all leaderboard entries.");

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                leaderboardManager.clearLeaderboard();
                refreshTables();
            }
        });

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> stage.close());

        buttonBar.getChildren().addAll(clearButton, closeButton);
        root.setBottom(buttonBar);

        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
    }

    private VBox createLeaderboardTable(Difficulty difficulty) {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        TableView<LeaderboardEntry> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<LeaderboardEntry, Integer> rankColumn = new TableColumn<>("Rank");
        rankColumn.setPrefWidth(60);
        rankColumn.setCellValueFactory(param -> {
            int index = table.getItems().indexOf(param.getValue()) + 1;
            return new javafx.beans.property.SimpleIntegerProperty(index).asObject();
        });

        TableColumn<LeaderboardEntry, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setPrefWidth(200);
        nameColumn.setCellValueFactory(param ->
            new javafx.beans.property.SimpleStringProperty(param.getValue().getPlayerName()));

        TableColumn<LeaderboardEntry, String> timeColumn = new TableColumn<>("Time");
        timeColumn.setPrefWidth(100);
        timeColumn.setCellValueFactory(param ->
            new javafx.beans.property.SimpleStringProperty(param.getValue().getFormattedTime()));

        TableColumn<LeaderboardEntry, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setPrefWidth(200);
        dateColumn.setCellValueFactory(param ->
            new javafx.beans.property.SimpleStringProperty(param.getValue().getFormattedDate()));

        table.getColumns().addAll(rankColumn, nameColumn, timeColumn, dateColumn);

        List<LeaderboardEntry> entries = leaderboardManager.getEntries(difficulty);
        table.getItems().addAll(entries);

        if (entries.isEmpty()) {
            Label emptyLabel = new Label("No entries yet. Be the first!");
            emptyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gray;");
            container.getChildren().add(emptyLabel);
            container.setAlignment(Pos.CENTER);
        } else {
            container.getChildren().add(table);
        }

        return container;
    }

    private void refreshTables() {
        tabPane.getTabs().clear();
        for (Difficulty difficulty : new Difficulty[]{Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD}) {
            Tab tab = new Tab(difficulty.name());
            tab.setContent(createLeaderboardTable(difficulty));
            tabPane.getTabs().add(tab);
        }
    }

    public void show() {
        stage.showAndWait();
    }
}
