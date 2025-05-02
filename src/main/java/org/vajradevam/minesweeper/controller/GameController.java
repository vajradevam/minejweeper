package org.vajradevam.minesweeper.controller;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.vajradevam.minesweeper.model.Board;
import org.vajradevam.minesweeper.model.Difficulty;

public class GameController {
    private Board board;
    private Difficulty currentDifficulty;
    private Timeline timer;
    private int elapsedSeconds;
    private Runnable onTimerUpdate;
    private Runnable onGameStateChange;

    public GameController() {
        this.currentDifficulty = Difficulty.MEDIUM;
        initializeTimer();
    }

    private void initializeTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            elapsedSeconds++;
            if (onTimerUpdate != null) {
                onTimerUpdate.run();
            }
        }));
        timer.setCycleCount(Animation.INDEFINITE);
    }

    public void newGame(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
        this.board = new Board(difficulty.getRows(), difficulty.getCols(), difficulty.getMines());
        resetTimer();
        notifyGameStateChange();
    }

    public void newGame(int rows, int cols, int mines) {
        this.currentDifficulty = Difficulty.CUSTOM;
        this.board = new Board(rows, cols, mines);
        resetTimer();
        notifyGameStateChange();
    }

    public void revealCell(int row, int col) {
        if (board == null || board.isGameOver()) {
            return;
        }

        if (board.isFirstClick()) {
            startTimer();
        }

        board.revealCell(row, col);

        if (board.isGameOver()) {
            stopTimer();
        }

        notifyGameStateChange();
    }

    public void toggleFlag(int row, int col) {
        if (board == null || board.isGameOver()) {
            return;
        }

        board.toggleFlag(row, col);
        notifyGameStateChange();
    }

    private void startTimer() {
        elapsedSeconds = 0;
        timer.play();
    }

    private void stopTimer() {
        timer.stop();
    }

    private void resetTimer() {
        timer.stop();
        elapsedSeconds = 0;
        if (onTimerUpdate != null) {
            onTimerUpdate.run();
        }
    }

    private void notifyGameStateChange() {
        if (onGameStateChange != null) {
            onGameStateChange.run();
        }
    }

    public Board getBoard() {
        return board;
    }

    public Difficulty getCurrentDifficulty() {
        return currentDifficulty;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public void setOnTimerUpdate(Runnable onTimerUpdate) {
        this.onTimerUpdate = onTimerUpdate;
    }

    public void setOnGameStateChange(Runnable onGameStateChange) {
        this.onGameStateChange = onGameStateChange;
    }
}
