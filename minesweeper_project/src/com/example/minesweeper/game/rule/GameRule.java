package com.example.minesweeper.game.rule;

import com.example.minesweeper.game.board.Board;
import com.example.minesweeper.game.state.GameState;

public interface GameRule {
    void onOpen(GameState state, int r, int c);
    int getFlagCount(GameState state);
    void areAllMinesFlaggedWin(Board board, GameState state);
}
