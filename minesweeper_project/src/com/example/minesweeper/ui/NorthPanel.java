package com.example.minesweeper.ui; // 请根据你的项目结构调整包名

import com.example.minesweeper.app.GameApplication;
import com.example.minesweeper.game.state.GameState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 用于在JPanel上显示游戏时间的计时器面板。
 * 它以“秒”为单位计时，并提供一个标签用于显示。
 */
public class NorthPanel extends JPanel {

    // 显示时间的标签
    private final JLabel timeLabel;
    // Swing计时器，用于定期更新显示
    private final Timer swingTimer;
    // 记录游戏开始后经过的秒数
    private int elapsedSeconds;
    //again按钮
    private JButton again;
    //旗子数记录
    private JLabel FlagCountLabel;
    //
    /**
     * 构造一个计时器面板。
     * @param initialSeconds 初始秒数，通常为0。
     */
    public NorthPanel(int initialSeconds, JFrame frame, GameState state) {
        // 设置面板布局和初始状态
        this.elapsedSeconds = initialSeconds;
        this.setLayout(new BorderLayout());
        //设置排列面板
        this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        //显示旗子个数标签
        FlagCountLabel = new JLabel("剩余雷数:"+state.getBoard().getMineCount());
        FlagCountLabel.setFont(new Font("楷体", Font.BOLD, 15));
        FlagCountLabel.setForeground(Color.BLUE);
        FlagCountLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        this.add(FlagCountLabel);
        // 添加弹性空间（将按钮推到中间）
        this.add(Box.createHorizontalGlue());
        //Again按钮
        again = new JButton();
        // 设置正方形尺寸
        int buttonSize = 35;
        ImageIcon originalFlagIcon = new ImageIcon("src/com/example/minesweeper/resource/笑脸.png");
        Image flagImage = originalFlagIcon.getImage().getScaledInstance(buttonSize, buttonSize, Image.SCALE_SMOOTH);
        Dimension squareSize = new Dimension(buttonSize, buttonSize);

        again.setPreferredSize(squareSize);
        again.setMaximumSize(squareSize);  // BoxLayout 特别重视 maximumSize
        again.setMinimumSize(squareSize);
        again.setIcon(new ImageIcon(flagImage));
        // 添加事件监听器
        again.addActionListener(e -> {
            frame.dispose();
            new GameApplication().start(state.getBoard().getSize());
            setButton("笑脸.png");
        });
        this.add(again);
        // 添加弹性空间（将时间标签推到右侧）
        this.add(Box.createHorizontalGlue());
        // 创建并配置显示标签
        timeLabel = new JLabel("时间: 0 秒", SwingConstants.CENTER);
        timeLabel.setFont(new Font("楷体", Font.BOLD, 15)); // 使用等宽字体，美观且稳定
        timeLabel.setForeground(Color.BLUE); // 可根据游戏主题调整颜色
        this.add(timeLabel);
        // 初始化并启动计时器 (每1000毫秒，即1秒触发一次)
        swingTimer = new Timer(1000, new ActionListener() { // 注意：创建后不会自动启动，需要调用 startTimer() 方法
            @Override
            public void actionPerformed(ActionEvent e) {
                elapsedSeconds++;
                updateDisplay();
            }
        });
    }
    public void setButton(String pathButton){
        int buttonSize = 35;
        ImageIcon originalFlagIcon = new ImageIcon("src/com/example/minesweeper/resource/"+pathButton);
        Image flagImage = originalFlagIcon.getImage().getScaledInstance(buttonSize, buttonSize, Image.SCALE_SMOOTH);
        Dimension squareSize = new Dimension(buttonSize, buttonSize);
        again.setPreferredSize(squareSize);
        again.setMaximumSize(squareSize);  // BoxLayout 特别重视 maximumSize
        again.setMinimumSize(squareSize);
        again.setIcon(new ImageIcon(flagImage));
    }
    public void setFlagCountText(String s) {
        FlagCountLabel.setText(s);
    }
    /**
     * 更新标签显示的文本。
     */
    private void updateDisplay() {
        // 简单格式：时间: XX 秒
        timeLabel.setText(String.format("时间: %d 秒", elapsedSeconds));
    }
    /**
     * 启动计时器。
     */
    public void startTimer() {
        if (!swingTimer.isRunning()) {
            swingTimer.start();
        }
    }

    /**
     * 停止计时器。
     */
    public void stopTimer() {
        if (swingTimer.isRunning()) {
            swingTimer.stop();
        }
    }
    //获取时间
    public int getElapsedSeconds() {
        return elapsedSeconds;
    }
}