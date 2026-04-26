package com.example.minesweeper.game.rule;

import com.example.minesweeper.game.board.Board;
import com.example.minesweeper.game.cell.Cell;
import com.example.minesweeper.game.cell.CellStatus;
import com.example.minesweeper.game.generator.MineGenerator;
import com.example.minesweeper.game.state.GameState;
import com.example.minesweeper.game.state.GameStatus;


/**
 * 标准扫雷游戏规则实现类
 * 实现了GameRule接口，定义玩家点击格子时的游戏逻辑
 */
public class StandardRule implements GameRule {

    private final MineGenerator generator;

    public StandardRule(MineGenerator generator) {
        this.generator = generator;
    }
    /**
     * 处理玩家点击打开格子的操作
     *
     * @param state 游戏状态对象
     * @param r 点击格子的行坐标
     * @param c 点击格子的列坐标
     */
    @Override
    public void onOpen(GameState state, int r, int c) {
        // 获取游戏棋盘
        Board board = state.getBoard();
        // 边界检查：如果坐标超出棋盘范围，直接返回
        if (!board.inBounds(r, c)) return;
        // 如果是第一次点击//
        if (state.isFirstClick()) {
            // 1. 先布雷，但要避开当前点击的格子
            generator.placeMinesExceptArea(state.getBoard(), r, c);
            state.getNorthPanel().startTimer();
            // 2. 标记已经进行过第一次点击
            state.setFirstClick(false);
        }
        // 执行正常的点击逻辑（现在可以安全点击）获取指定位置的格子
        Cell cell = board.getCell(r, c);

        // 情况1：点击到地雷 - 游戏失败
        if (cell.isMine()) {
            // 计时暂停
            state.getNorthPanel().stopTimer();
            // 失败黄脸
            state.getNorthPanel().setButton("失望脸.png");
            // 设置游戏状态为失败
            state.setStatus(GameStatus.LOSE);
            // 揭示棋盘上所有地雷（让玩家看到所有地雷位置）
            revealAllMines(board);
            return;
        }

        // 情况2：点击到安全格子 - 使用洪水填充算法打开相邻格子
        floodFill(board, r, c);

        // 检查游戏是否获胜（所有非雷格子都已打开）
        if (isCleared(board)) {
            // 设置游戏状态为获胜
            state.getNorthPanel().stopTimer();
            state.setStatus(GameStatus.WIN);
        }
        // 注意：如果没有获胜，游戏状态保持RUNNING（在GameState中默认）
    }
    public void areAllMinesFlaggedWin(Board board, GameState state){
        if (areAllMinesFlagged(board)) {
            // 设置游戏状态为获胜
            state.getNorthPanel().stopTimer();
            state.setStatus(GameStatus.WIN);
        }
    }
    /**
     * 洪水填充算法（递归实现）
     * 用于自动打开相邻的安全格子，直到遇到有数字的格子（周围有雷）或边界
     *
     * @param board 游戏棋盘
     * @param r 当前处理格子的行坐标
     * @param c 当前处理格子的列坐标
     */
    private void floodFill(Board board, int r, int c) {
        // 边界检查
        if (!board.inBounds(r, c)) return;

        // 获取当前格子
        Cell cell = board.getCell(r, c);

        // 尝试打开格子，如果格子已经打开或无法打开（如标记为旗子），则返回
        if (!cell.open()) return;

        // 如果当前格子周围有地雷（数字>0），则停止递归（不继续打开相邻格子）
        if (cell.getAdjacentMines() > 0) return;

        // 递归处理当前格子的所有8个相邻格子（上、下、左、右、四个对角线方向）
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                // 排除自身（dr=0且dc=0的情况）
                if (dr != 0 || dc != 0) {
                    floodFill(board, r + dr, c + dc);
                }
            }
        }
    }

    /**
     * 检查游戏是否获胜
     * 获胜条件：所有非地雷格子都已经被打开
     *
     * @param board 游戏棋盘
     * @return true-游戏获胜（所有非雷格子已打开）；false-游戏尚未获胜
     */
    private boolean isCleared(Board board) {
        // 遍历棋盘的每一个格子
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                // 如果格子不是地雷且尚未打开，则游戏尚未获胜
                if (!cell.isMine() && cell.getStatus() != CellStatus.OPEN) {
                    return false;
                }
            }
        }
        // 所有非地雷格子都已打开，游戏获胜
        return true;
    }
    private boolean areAllMinesFlagged(Board board) {
        // 遍历棋盘的每一个格子
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                // 如果格子是地雷且尚未标旗子，则游戏尚未获胜
                if (cell.isMine() && cell.getStatus() != CellStatus.FLAGGED) {
                    return false;
                }
            }
        }
        //若所有地雷都标为旗子则获胜
        return true;
    }
    @Override
    public int getFlagCount(GameState state){
        int flagCount=0;
        for (int i = 0; i <state.getBoard().getRows(); i++) {
            for (int j = 0; j <state.getBoard().getCols() ; j++) {
                if(state.getBoard().getCell(i,j).getStatus()== CellStatus.FLAGGED){
                  flagCount++;
                }
            }
        }
        return flagCount;
    }

    /**
     * 揭示棋盘上所有地雷
     * 在玩家踩到地雷游戏失败时调用，让玩家看到所有地雷的位置
     *
     * @param board 游戏棋盘
     */
    private void revealAllMines(Board board) {
        // 遍历棋盘的每一个格子
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                // 如果格子是地雷，则将其打开（显示）
                if (cell.isMine()) {
                    cell.open();
                }
            }
        }
    }
}