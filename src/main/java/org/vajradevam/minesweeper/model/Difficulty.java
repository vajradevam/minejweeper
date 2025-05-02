package org.vajradevam.minesweeper.model;

public enum Difficulty {
    EASY(9, 9, 10),
    MEDIUM(16, 16, 40),
    HARD(16, 30, 99),
    CUSTOM(0, 0, 0);

    private final int rows;
    private final int cols;
    private final int mines;

    Difficulty(int rows, int cols, int mines) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getMines() {
        return mines;
    }

    @Override
    public String toString() {
        if (this == CUSTOM) {
            return "Custom";
        }
        return name().charAt(0) + name().substring(1).toLowerCase() +
               " (" + rows + "x" + cols + ", " + mines + " mines)";
    }
}
