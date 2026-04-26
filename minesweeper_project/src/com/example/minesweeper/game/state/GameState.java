package com.example.minesweeper.game.state;

import com.example.minesweeper.game.board.Board;
import com.example.minesweeper.ui.NorthPanel;

/**
 * 游戏状态管理类
 * 负责维护游戏的整体状态，包括游戏状态和棋盘对象
 */
public class GameState {
    private GameStatus status = GameStatus.RUNNING;  // 当前游戏状态，默认为运行中
    private final Board board;                       // 游戏棋盘对象
    private boolean isFirstClick = true;  // 标记是否是第一次点击
    private NorthPanel panel;
    /**
     * 构造函数，初始化游戏状态
     * @param board 游戏棋盘，包含所有格子和地雷信息
     */
    public GameState(Board board) {
        this.board = board;
    }
    //第一次点击逻辑
    public boolean isFirstClick() { return isFirstClick; }
    public void setFirstClick(boolean firstClick) { this.isFirstClick = firstClick; }
    //

    public void setNorthPanel(NorthPanel panel) {
        this.panel = panel;
    }

    public NorthPanel getNorthPanel() {
        return panel;
    }

    /**
     * 获取当前游戏状态
     * @return 游戏状态枚举值（RUNNING, WIN, LOSE等）
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * 设置游戏状态
     * @param status 新的游戏状态
     */
    public void setStatus(GameStatus status) {
        this.status = status;
    }

    /**
     * 获取游戏棋盘
     * @return 棋盘对象，包含所有格子的状态信息
     */
    public Board getBoard() {
        return board;
    }
}