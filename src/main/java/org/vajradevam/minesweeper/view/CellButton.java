package org.vajradevam.minesweeper.view;

import javafx.scene.control.Button;
import javafx.scene.input.MouseButton;
import org.vajradevam.minesweeper.model.Cell;

public class CellButton extends Button {
    private final Cell cell;
    private static final int CELL_SIZE = 35;

    public CellButton(Cell cell) {
        this.cell = cell;
        setPrefSize(CELL_SIZE, CELL_SIZE);
        setMinSize(CELL_SIZE, CELL_SIZE);
        setMaxSize(CELL_SIZE, CELL_SIZE);
        getStyleClass().add("cell-button");
        updateAppearance();
    }

    public void updateAppearance() {
        getStyleClass().removeAll("revealed", "flagged", "mine", "mine-exploded",
                                   "number-1", "number-2", "number-3", "number-4",
                                   "number-5", "number-6", "number-7", "number-8");

        if (cell.isRevealed()) {
            getStyleClass().add("revealed");
            if (cell.isMine()) {
                setText("");
                getStyleClass().add("mine");
            } else if (cell.getAdjacentMines() > 0) {
                setText(String.valueOf(cell.getAdjacentMines()));
                getStyleClass().add("number-" + cell.getAdjacentMines());
            } else {
                setText("");
            }
        } else if (cell.isFlagged()) {
            setText("");
            getStyleClass().add("flagged");
        } else {
            setText("");
        }
    }

    public void setExploded() {
        getStyleClass().add("mine-exploded");
    }

    public Cell getCell() {
        return cell;
    }

    public void setupClickHandlers(Runnable onLeftClick, Runnable onRightClick) {
        setOnMousePressed(event -> {
            event.consume();
            if (event.getButton() == MouseButton.PRIMARY) {
                onLeftClick.run();
            } else if (event.getButton() == MouseButton.SECONDARY) {
                onRightClick.run();
            }
        });
    }
}
