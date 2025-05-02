package org.vajradevam.minesweeper.model;

import java.util.*;

public class Board {
    private final int rows;
    private final int cols;
    private final int totalMines;
    private final Cell[][] cells;
    private int revealedCells;
    private int flaggedCells;
    private boolean gameOver;
    private boolean gameWon;
    private boolean firstClick;

    public Board(int rows, int cols, int mines) {
        this.rows = rows;
        this.cols = cols;
        this.totalMines = mines;
        this.cells = new Cell[rows][cols];
        this.revealedCells = 0;
        this.flaggedCells = 0;
        this.gameOver = false;
        this.gameWon = false;
        this.firstClick = true;

        initializeCells();
    }

    private void initializeCells() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    public void placeMines(int excludeRow, int excludeCol) {
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < totalMines) {
            int row = random.nextInt(rows);
            int col = random.nextInt(cols);

            if (!cells[row][col].isMine() && !(row == excludeRow && col == excludeCol)) {
                cells[row][col].setMine(true);
                minesPlaced++;
            }
        }

        calculateAdjacentMines();
    }

    private void calculateAdjacentMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (!cells[i][j].isMine()) {
                    int count = 0;
                    for (Cell neighbor : getNeighbors(i, j)) {
                        if (neighbor.isMine()) {
                            count++;
                        }
                    }
                    cells[i][j].setAdjacentMines(count);
                }
            }
        }
    }

    private List<Cell> getNeighbors(int row, int col) {
        List<Cell> neighbors = new ArrayList<>();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int newRow = row + i;
                int newCol = col + j;
                if (isValid(newRow, newCol)) {
                    neighbors.add(cells[newRow][newCol]);
                }
            }
        }
        return neighbors;
    }

    private boolean isValid(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public boolean revealCell(int row, int col) {
        if (!isValid(row, col) || cells[row][col].isRevealed() || cells[row][col].isFlagged()) {
            return false;
        }

        if (firstClick) {
            placeMines(row, col);
            firstClick = false;
        }

        Cell cell = cells[row][col];
        cell.setRevealed(true);
        revealedCells++;

        if (cell.isMine()) {
            gameOver = true;
            revealAllMines();
            return true;
        }

        if (cell.getAdjacentMines() == 0) {
            revealAdjacentCells(row, col);
        }

        checkWin();
        return true;
    }

    private void revealAdjacentCells(int row, int col) {
        for (Cell neighbor : getNeighbors(row, col)) {
            if (!neighbor.isRevealed() && !neighbor.isFlagged()) {
                revealCell(neighbor.getRow(), neighbor.getCol());
            }
        }
    }

    private void revealAllMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (cells[i][j].isMine()) {
                    cells[i][j].setRevealed(true);
                }
            }
        }
    }

    public void toggleFlag(int row, int col) {
        if (!isValid(row, col) || cells[row][col].isRevealed()) {
            return;
        }

        Cell cell = cells[row][col];
        if (cell.isFlagged()) {
            cell.setFlagged(false);
            flaggedCells--;
        } else {
            cell.setFlagged(true);
            flaggedCells++;
        }
    }

    private void checkWin() {
        int totalCells = rows * cols;
        if (revealedCells == totalCells - totalMines) {
            gameWon = true;
            gameOver = true;
        }
    }

    public Cell getCell(int row, int col) {
        if (isValid(row, col)) {
            return cells[row][col];
        }
        return null;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getTotalMines() {
        return totalMines;
    }

    public int getFlaggedCells() {
        return flaggedCells;
    }

    public int getRemainingMines() {
        return totalMines - flaggedCells;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    public boolean isFirstClick() {
        return firstClick;
    }
}
