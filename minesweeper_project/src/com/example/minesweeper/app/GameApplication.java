/**
 * 扫雷游戏主应用程序类
 * 负责初始化游戏核心组件并启动UI
 */
package com.example.minesweeper.app;

// 导入游戏核心组件

import com.example.minesweeper.game.board.Board;
import com.example.minesweeper.game.board.BoardSize;
import com.example.minesweeper.game.generator.MineGenerator;
import com.example.minesweeper.game.generator.RandomMineGenerator;
import com.example.minesweeper.game.rule.GameRule;
import com.example.minesweeper.game.rule.StandardRule;
import com.example.minesweeper.game.state.GameState;
import com.example.minesweeper.ui.SwingUI;

import javax.swing.*;

public class GameApplication {
    private SwingUI currentUI;
    /**
     * 启动扫雷游戏的主方法
     * 创建游戏核心组件并初始化用户界面
     */
    public void start(BoardSize size) {
        // 1. 创建游戏棋盘，使用简单难度配置
        Board board = new Board(size);

        // 2. 创建地雷生成器并在地图上随机布置地雷
        MineGenerator generator = new RandomMineGenerator();

        // 3. 设置游戏规则（标准扫雷规则）
        GameRule rule = new StandardRule(generator);

        // 4. 初始化游戏状态管理器，跟踪游戏进度
        GameState state = new GameState(board);

        // 5. 在事件调度线程中启动Swing用户界面（确保线程安全）
        //这段代码把 UI 初始化和显示的逻辑放到 Swing 的事件分发线程（EDT（Event Dispatch Thread））中执行，保证线程安全，并正确显示游戏界面。
        // Java Swing 不是线程安全的，任何 UI 的创建、更新都必须在 EDT（Event Dispatch Thread）执行，否则可能出现：
        // UI 控件不刷新 界面卡顿 随机异常 按钮不响应

        SwingUtilities.invokeLater(() -> {
            currentUI = new SwingUI(state, rule);  // 创建UI，传入游戏状态和规则
            currentUI.show();  // 显示游戏窗口
        });
        //lambda表达式等价写法
       /* SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                SwingUI ui = new SwingUI(state, rule);
                ui.show();
            }
        });*/
    }
}