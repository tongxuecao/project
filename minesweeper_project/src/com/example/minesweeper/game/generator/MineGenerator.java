package com.example.minesweeper.game.generator;

import com.example.minesweeper.game.board.Board;

public interface MineGenerator {
    public void placeMinesExceptArea(Board board, int safeRow, int safeCol);
}
