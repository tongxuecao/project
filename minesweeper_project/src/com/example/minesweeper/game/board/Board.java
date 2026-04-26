package com.example.minesweeper.game.board;

import com.example.minesweeper.game.cell.Cell;

public class Board {
    private final int rows;
    private final int cols;
    private final int mineCount;
    private final Cell[][] cells;
    private final BoardSize size;
    public Board(BoardSize size) {
        this.rows = size.rows;
        this.cols = size.cols;
        this.mineCount = size.mines;
        this.size=size;
        //创建单元格
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new Cell();
            }
        }
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getMineCount() { return mineCount; }

    public Cell getCell(int r, int c) { return cells[r][c]; }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }
    public BoardSize getSize(){
        return  size;
    }
}
