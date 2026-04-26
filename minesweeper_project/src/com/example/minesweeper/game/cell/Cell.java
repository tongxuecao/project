package com.example.minesweeper.game.cell;

public class Cell {
    private boolean mine = false;
    private int adjacentMines = 0;
    private CellStatus status = CellStatus.HIDDEN;

    public void setMine() { this.mine = true; }
    public boolean isMine() { return mine; }

    public void setAdjacentMines(int n) { this.adjacentMines = n; }
    public int getAdjacentMines() { return adjacentMines; }

    public CellStatus getStatus() { return status; }

    public boolean open() {
        if (status == CellStatus.HIDDEN) {
            status = CellStatus.OPEN;
            return true;
        }
        return false;
    }

    public void toggleFlag() {
        if (status == CellStatus.HIDDEN)
            status = CellStatus.FLAGGED;
        else if (status == CellStatus.FLAGGED)
            status = CellStatus.HIDDEN;
    }
}
