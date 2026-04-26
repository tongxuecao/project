package com.example.minesweeper.ui;

import com.example.minesweeper.game.board.BoardSize;
import com.example.minesweeper.game.state.GameState;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class Menu {
    //菜单条
    JMenuBar menuBar;
    //游戏菜单
    JMenu gameMenu;
    JMenuItem newGameItem,quit; //新游戏,退出
    //帮助菜单
    JMenu helpMenu;
    JMenuItem gameRule, about; //游戏规则，关于
    //排行榜
    JMenu RankingList;
    JMenuItem lookRanking;
    Menu(JFrame frame, GameState state) {
        //初始化游戏菜单
        gameMenu = new JMenu("游戏");
        newGameItem=new JMenuItem("新游戏");
        newGameItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new StartWindow();
            }
        });
        quit=new JMenuItem("离开");
        quit.addActionListener(e -> {
            // 点击退出游戏按钮
            int option = JOptionPane.showConfirmDialog(
                    frame,
                    "确定要退出游戏吗？",
                    "提示",
                    JOptionPane.YES_NO_OPTION
            );
            if (option == JOptionPane.YES_OPTION) {
                frame.dispose();
            }
        });
        gameMenu.add(newGameItem);
        gameMenu.add(quit);

        //初始化帮助菜单
        helpMenu = new JMenu("帮助");
        gameRule = new JMenuItem("游戏规则");
        gameRule.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //创建对话框
                /*模态定位：对话框会相对于父窗口居中显示，生命周期关联：
                当父窗口关闭时，对话框通常也会关闭
                窗口堆叠：对话框总是显示在父窗口之上
                第三个参数含义：是否为模态对话框*/
                JDialog dialogIntroduce = new JDialog(frame,"游戏介绍",true);
                //创建文本介绍区
                JTextArea textArea = new JTextArea();
                textArea.setLineWrap(true);
                textArea.setEditable(false);
                textArea.append("   游戏目标是避开所有地雷。点击格子翻开它，若为数字则表示周围八个格子中的地雷数，若为雷则表示游戏失败。" +
                        "右键可标记疑似地雷的格子，会产生旗子标志，再次右键可以取消旗子。");
                textArea.setFont(new Font("楷体", Font.BOLD, 20));
                dialogIntroduce.add(textArea, BorderLayout.CENTER);
                dialogIntroduce.setSize(300, 200);
                dialogIntroduce.setLocationRelativeTo(frame);
                dialogIntroduce.setVisible(true);
            }
        });
        about = new JMenuItem("关于游戏");
        about.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //创建对话框
                JDialog dialogIntroduce = new JDialog(frame,"关于游戏",true);
                //创建文本介绍区
                JTextArea textArea = new JTextArea();
                textArea.setLineWrap(true);
                textArea.setEditable(false);
                textArea.append("   此游戏制作于2025年12月，用于Java课程设计。");
                textArea.setFont(new Font("楷体", Font.BOLD, 20));
                dialogIntroduce.add(textArea, BorderLayout.CENTER);
                dialogIntroduce.setSize(300, 200);
                dialogIntroduce.setLocationRelativeTo(frame);
                dialogIntroduce.setVisible(true);
            }
        });

        //初始化排行榜
        RankingList=new JMenu("排行榜");
        lookRanking=new JMenuItem("查看排行榜");
        lookRanking.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRankingDialog(frame,state);

            }
        });
        helpMenu.add(gameRule);
        helpMenu.add(about);
        RankingList.add(lookRanking);
        //向菜单条添加菜单
        menuBar = new JMenuBar();
        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        menuBar.add(RankingList);
        frame.setJMenuBar(menuBar);

    }
    private void showRankingDialog(JFrame frame, GameState state) {
        // 创建对话框
        JDialog dialog = new JDialog(frame, "排行榜 - 前十名", true);
        dialog.setLayout(new BorderLayout(10, 10));

        // 获取当前难度对应的文件名
        String fileName;
        String difficultyName;
        switch(state.getBoard().getSize()) {
            case BoardSize.MEDIUM:
                fileName = "MediumRanking.txt";
                difficultyName = "中等难度";
                break;
            case BoardSize.HARD:
                fileName = "HardRanking.txt";
                difficultyName = "困难难度";
                break;
            default:
                fileName = "EasyRanking.txt";
                difficultyName = "简单难度";
        }

        // 标题标签
        JLabel titleLabel = new JLabel(difficultyName + " - 排行榜", SwingConstants.CENTER);
        titleLabel.setFont(new Font("楷体", Font.BOLD, 18));
        titleLabel.setForeground(Color.BLUE);

        // 读取并处理排行榜数据
        List<String> top10Records = getTop10Ranking(fileName);

        // 创建表格显示数据
        String[] columnNames = {"排名", "玩家姓名", "用时(秒)", "日期"};
        Object[][] data = new Object[Math.min(top10Records.size(),10)][4];

        for (int i = 0; i < Math.min(top10Records.size(),10); i++) {
            String record = top10Records.get(i);
            // 记录格式: 玩家名,时间,日期
            String[] parts = record.split(",");
            data[i][0] = i + 1; // 排名
            data[i][1] = (parts.length > 0) ? parts[0].trim() : "未知";
            data[i][2] = (parts.length > 1) ? parts[1].trim() : "0";
            data[i][3] = (parts.length > 2) ? parts[2].trim() : "-";
        }

        // 创建表格
        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("楷体", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("楷体", Font.BOLD, 14));

        // 居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 添加滚动条
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(400, 250));

        // 信息标签
        JLabel infoLabel = new JLabel("仅显示前十名记录", SwingConstants.CENTER);
        infoLabel.setFont(new Font("楷体", Font.ITALIC, 12));
        infoLabel.setForeground(Color.GRAY);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dialog.dispose());
        closeButton.setFont(new Font("楷体", Font.PLAIN, 14));
        buttonPanel.add(closeButton);

        // 添加组件到对话框
        dialog.add(titleLabel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(infoLabel, BorderLayout.SOUTH);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // 设置对话框属性
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private List<String> getTop10Ranking(String fileName) {
        List<String> records = new ArrayList<>();
        File file = new File("src/com/example/minesweeper/resource/" + fileName);

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    records.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("读取排行榜文件失败: " + e.getMessage());
        }

        // 按时间排序（假设记录格式为: 玩家名,时间,日期）
        Collections.sort(records, new Comparator<String>() {
            @Override
            public int compare(String o1, String o2) {
                try {
                    String[] parts1 = o1.split(",");
                    String[] parts2 = o2.split(",");

                    if (parts1.length >= 2 && parts2.length >= 2) {
                        int time1 = Integer.parseInt(parts1[1].trim());
                        int time2 = Integer.parseInt(parts2[1].trim());
                        return Integer.compare(time1, time2); // 时间短的排在前面
                    }
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    // 如果解析失败，保持原顺序
                }
                return 0;
            }
        });

        // 只返回前10条记录
        return records.subList(0, Math.min(records.size(), 10));
    }
}
