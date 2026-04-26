package com.example.minesweeper.ui;

import com.example.minesweeper.app.GameApplication;
import com.example.minesweeper.game.board.BoardSize;

import javax.swing.*;
import java.awt.*;

public class StartWindow extends JFrame {
    private JButton button1, button2, button3, button4;
    public StartWindow() {
        initUI();
    }
    private void initUI() {
        // 设置窗口属性
        setTitle("欢迎进入扫雷游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 360);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // 1. 创建背景面板（保持图片原始比例）
        JPanel backgroundPanel = new JPanel() {
            private Image backgroundImage;

            {
                // 加载图片
                ImageIcon icon = new ImageIcon("src/com/example/minesweeper/resource/开始界面背景图片.png");
                backgroundImage = icon.getImage();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // 计算居中位置
                    int imgWidth = backgroundImage.getWidth(this);
                    int imgHeight = backgroundImage.getHeight(this);
                    int panelWidth = getWidth();
                    int panelHeight = getHeight();

                    // 计算缩放比例
                    double widthRatio = (double) panelWidth / imgWidth;
                    double heightRatio = (double) panelHeight / imgHeight;
                    double scale = Math.min(widthRatio, heightRatio);

                    // 计算缩放后的尺寸
                    int scaledWidth = (int) (imgWidth * scale);
                    int scaledHeight = (int) (imgHeight * scale);

                    // 计算居中位置
                    int x = (panelWidth - scaledWidth) / 2;
                    int y = (panelHeight - scaledHeight) / 2;

                    // 绘制图片
                    g.drawImage(backgroundImage, x, y, scaledWidth, scaledHeight, this);
                }
            }
        };

        // 2. 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 20, 50, 20));
        mainPanel.setOpaque(false);

        // 3. 创建按钮
        button1 = new JButton("简单模式");
        button2 = new JButton("中等模式");
        button3 = new JButton("困难模式");
        button4 = new JButton("退出游戏");

        // 设置按钮属性
        //设置字体
        Font font=new Font("楷体",Font.BOLD,20);
        button1.setFont(font);
        button2.setFont(font);
        button3.setFont(font);
        button4.setFont(font);
        Dimension buttonSize = new Dimension(150, 40);
        button1.setPreferredSize(buttonSize);
        button1.setMaximumSize(buttonSize);

        button2.setPreferredSize(buttonSize);
        button2.setMaximumSize(buttonSize);

        button3.setPreferredSize(buttonSize);
        button3.setMaximumSize(buttonSize);

        button4.setPreferredSize(buttonSize);
        button4.setMaximumSize(buttonSize);

        // 设置按钮对齐方式
        button1.setAlignmentX(Component.CENTER_ALIGNMENT);
        button2.setAlignmentX(Component.CENTER_ALIGNMENT);
        button3.setAlignmentX(Component.CENTER_ALIGNMENT);
        button4.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 添加按钮
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(button1);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(button2);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(button3);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(button4);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // 按钮事件
        button1.addActionListener(e -> {
            this.dispose();
            GameApplication gameApp = new GameApplication();
            gameApp.start(BoardSize.EASY);
        });

        button2.addActionListener(e -> {
            this.dispose();
            GameApplication gameApp = new GameApplication();
            gameApp.start(BoardSize.MEDIUM);
        });

        button3.addActionListener(e -> {
            this.dispose();
            GameApplication gameApp = new GameApplication();
            gameApp.start(BoardSize.HARD);
        });

        button4.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                    this,
                    "确定要退出游戏吗？",
                    "提示",
                    JOptionPane.YES_NO_OPTION
            );
            if (option == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        // 添加主面板到背景面板
        backgroundPanel.add(mainPanel, BorderLayout.CENTER);

        // 设置内容面板
        setContentPane(backgroundPanel);

        setVisible(true);
    }
}