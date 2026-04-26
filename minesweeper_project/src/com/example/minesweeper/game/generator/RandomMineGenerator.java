package com.example.minesweeper.game.generator;

import com.example.minesweeper.game.board.Board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 随机布雷生成器实现类（使用洗牌算法优化）
 * 负责在棋盘上随机放置地雷并计算相邻地雷数
 */
public class RandomMineGenerator implements MineGenerator {
    /**
     * 在棋盘上随机放置地雷并计算相邻地雷数
     * @param board 游戏棋盘对象
     */
    @Override
    public void placeMinesExceptArea(Board board, int safeRow, int safeCol) {
        Random random = new Random();
        List<int[]> allPositions = new ArrayList<>();

        // 生成所有可能的位置列表
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (!isInSafeArea(r, c, safeRow, safeCol, 1)) {
                    allPositions.add(new int[]{r, c});
                }//创建位置坐标：new int[]{r, c} 创建一个包含两个整数的数组，存储行索引 r 和列索引 c
                                                  //添加到列表：将这个坐标数组添加到 allPositions 列表中
            }
        }

        // 使用Fisher-Yates洗牌算法随机打乱位置列表
        Collections.shuffle(allPositions, random);

        // 取前mineCount个位置放置地雷
        for (int i = 0; i < board.getMineCount(); i++) {
            int[] position = allPositions.get(i);//得到打乱后的坐标，数组只有0，1
            board.getCell(position[0], position[1]).setMine();//在随机的坐标上设置地雷
        }

        // 计算每个非地雷格子周围的相邻地雷数
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (!board.getCell(r, c).isMine()) {
                    // 设置相邻地雷数量
                    board.getCell(r, c).setAdjacentMines(count(board, r, c));
                }
            }
        }
    }
    private boolean isInSafeArea(int r, int c, int centerRow, int centerCol, int radius) {
        return Math.abs(r - centerRow) <= radius && Math.abs(c - centerCol) <= radius;
    }
    /**
     * 统计指定格子周围8个方向的地雷数量
     * @param board 游戏棋盘
     * @param r 目标格子的行索引
     * @param c 目标格子的列索引
     * @return 相邻地雷数量
     */
    private int count(Board board, int r, int c) {
        int count = 0;
        // 遍历周围的8个相邻格子
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int nr = r + dr, nc = c + dc; // 相邻格子的坐标
                // 检查是否在棋盘范围内且为地雷
                if (board.inBounds(nr, nc) && board.getCell(nr, nc).isMine()) {
                    count++;
                }
            }
        }
        return count;
    }
}