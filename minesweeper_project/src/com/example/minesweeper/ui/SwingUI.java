package com.example.minesweeper.ui;

import com.example.minesweeper.game.board.Board;
import com.example.minesweeper.game.board.BoardSize;
import com.example.minesweeper.game.cell.Cell;
import com.example.minesweeper.game.cell.CellStatus;
import com.example.minesweeper.game.rule.GameRule;
import com.example.minesweeper.game.state.GameState;
import com.example.minesweeper.game.state.GameStatus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static java.lang.System.exit;

/**
 * 扫雷游戏的Swing图形用户界面类
 * 负责游戏的视觉展示和用户交互
 */
public class SwingUI {

    private final GameState state;      // 游戏状态对象，用于跟踪游戏进度和结果
    private final GameRule rule;        // 游戏规则对象，处理游戏逻辑
    private final JFrame frame;         // 主窗口
    private final JButton[][] buttons;  // 按钮网格，对应游戏棋盘上的每个格子
    private int showMineCount;          // 显示雷个数

    // 缓存图片资源
    private static final int IMAGE_SIZE = 30;
    private static Image flagImage = null;
    private static Image mineImage = null;
    private static boolean imagesLoaded = false;

    /**
     * 构造函数，初始化UI
     * @param state 游戏状态
     * @param rule 游戏规则
     */
    public SwingUI(GameState state, GameRule rule) {
        this.state = state;
        this.rule = rule;
        showMineCount = state.getBoard().getMineCount();

        // 加载并缓存图片
        loadAndCacheImages();

        //得到面板布局
        Board board = state.getBoard();
        // 根据棋盘大小创建按钮数组
        buttons = new JButton[board.getRows()][board.getCols()];
        // 创建主窗口
        frame = new JFrame("Minesweeper");
        //初始化菜单
        Menu menu = new Menu(frame, state);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // 设置关闭操作
        frame.setLayout(new BorderLayout()); // 设置布局管理器
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // 弹出确认对话框
                int option = JOptionPane.showConfirmDialog(
                        frame,
                        "确定要退出游戏吗？",
                        "提示",
                        JOptionPane.YES_NO_OPTION
                );
                if (option == JOptionPane.YES_OPTION) {
                    exit(0); // 用户选择"是"，则关闭窗口
                }
                // 用户选择"否"，则什么也不做，窗口保持打开
            }
        });
        initUI(); // 初始化UI组件
    }

    // 添加图片缓存加载方法
    private synchronized void loadAndCacheImages() {
        if (!imagesLoaded) {
            try {
                // 加载旗子图片
                ImageIcon originalFlagIcon = new ImageIcon("src/com/example/minesweeper/resource/旗子.png");
                if (originalFlagIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                    flagImage = originalFlagIcon.getImage().getScaledInstance(IMAGE_SIZE, IMAGE_SIZE, Image.SCALE_SMOOTH);
                    System.out.println("旗子图片加载成功，尺寸: " + IMAGE_SIZE + "x" + IMAGE_SIZE);
                } else {
                    System.err.println("警告: 旗子图片加载失败或未完成");
                    // 创建默认图片
                    flagImage = createDefaultImage(Color.RED);
                }

                // 加载地雷图片
                ImageIcon originalMineIcon = new ImageIcon("src/com/example/minesweeper/resource/雷.png");
                if (originalMineIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                    mineImage = originalMineIcon.getImage().getScaledInstance(IMAGE_SIZE, IMAGE_SIZE, Image.SCALE_SMOOTH);
                    System.out.println("地雷图片加载成功，尺寸: " + IMAGE_SIZE + "x" + IMAGE_SIZE);
                } else {
                    System.err.println("警告: 地雷图片加载失败或未完成");
                    // 创建默认图片
                    mineImage = createDefaultImage(Color.BLACK);
                }

                imagesLoaded = true;
                System.out.println("图片缓存加载完成");

            } catch (Exception e) {
                System.err.println("图片缓存加载异常: " + e.getMessage());
                e.printStackTrace();
                // 创建默认图片
                flagImage = createDefaultImage(Color.RED);
                mineImage = createDefaultImage(Color.BLACK);
                imagesLoaded = true;
            }
        }
    }

    // 创建默认图片的辅助方法
    private Image createDefaultImage(Color color) {
        BufferedImage image = new BufferedImage(IMAGE_SIZE, IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(color);
        g2d.fillRect(0, 0, IMAGE_SIZE, IMAGE_SIZE);
        g2d.setColor(Color.WHITE);
        if (color == Color.RED) {
            g2d.drawString("旗", IMAGE_SIZE/3, IMAGE_SIZE*2/3);
        } else {
            g2d.drawString("雷", IMAGE_SIZE/3, IMAGE_SIZE*2/3);
        }
        g2d.dispose();
        return image;
    }

    public JFrame getFrame() {
        return frame;
    }

    /**
     * 初始化用户界面组件
     */
    private void initUI() {
        //北方面板
        NorthPanel pNorth;
        //初始化北方面板
        pNorth = new NorthPanel(0, frame, state);
        //传递pNorth引用
        state.setNorthPanel(pNorth);
        //获取面板
        Board board = state.getBoard();
        // 创建网格面板，用于放置所有按钮
        JPanel grid = new JPanel(new GridLayout(board.getRows(), board.getCols()));
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                JButton btn = new JButton(); // 创建一个按钮代表一个格子
                btn.setMargin(new Insets(0, 0, 0, 0)); // 设置边距为0，使按钮紧凑
                btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16)); // 设置字体
                btn.setPreferredSize(new Dimension(35, 35)); // 按钮设置为大小合适的正方形
                final int rr = r, cc = c; // 用于内部类访问的final变量
                // 添加鼠标监听器处理点击事件
                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        // 如果游戏不在进行中，忽略点击
                        if (state.getStatus() != GameStatus.RUNNING) return;//只有游戏运行中鼠标事件才可以触发
                        // 左键点击：打开格子
                        if (SwingUtilities.isLeftMouseButton(e)) {
                            if (state.getBoard().getCell(rr, cc).getStatus() != CellStatus.FLAGGED) {
                                rule.onOpen(state, rr, cc); // 调用游戏规则处理打开操作
                                updateView(); // 更新界面显示
                                checkEnd(); // 检查游戏是否结束
                            }
                        }
                        // 右键点击：标记或取消标记旗帜
                        else if (SwingUtilities.isRightMouseButton(e)) {
                            if(!state.isFirstClick()) {
                                if (showMineCount >0) {
                                    if (board.inBounds(rr, cc) && btn.isEnabled()) { // 只能在没点过的按钮添加旗子，并且改变旗子的数量
                                        board.getCell(rr, cc).toggleFlag(); // 切换旗帜状态
                                        showMineCount = state.getBoard().getMineCount() - rule.getFlagCount(state);// 总雷数-当前旗子个数。设置完旗子后再计数
                                        pNorth.setFlagCountText("剩余雷数:" + showMineCount);
                                        rule.areAllMinesFlaggedWin(board, state);
                                        updateView(); // 更新界面显示
                                        checkEnd();
                                    }
                                } //防止所有旗子都放完后showMineCount归零无法取消旗子放置
                                else if (showMineCount==0&& board.getCell(rr, cc).getStatus()==CellStatus.FLAGGED) {
                                    if (board.inBounds(rr, cc) && btn.isEnabled()) { // 只能在没点过的按钮添加旗子，并且改变旗子的数量
                                        board.getCell(rr, cc).toggleFlag(); // 切换旗帜状态
                                        showMineCount = state.getBoard().getMineCount() - rule.getFlagCount(state);// 总雷数-当前旗子个数。设置完旗子后再计数
                                        pNorth.setFlagCountText("剩余雷数:" + showMineCount);
                                        updateView(); // 更新界面显示
                                    }
                                }
                            }
                        }
                    }
                });
                buttons[r][c] = btn; // 将按钮保存到数组
                grid.add(btn); // 将按钮添加到网格面板
            }
        }
        frame.add(pNorth, BorderLayout.NORTH);
        frame.add(grid, BorderLayout.CENTER); // 将网格面板添加到窗口中央
        frame.pack(); // 调整窗口大小以适应内容
        frame.setLocationRelativeTo(null); // 将窗口置于屏幕中央
    }

    /**
     * 显示游戏窗口
     */
    public void show() {
        updateView(); // 更新视图以显示初始状态
        frame.setVisible(true); // 显示窗口
    }

    /**
     * 更新界面显示，根据每个格子的状态设置按钮的文本和样式
     */
    private void updateView() {
        Board board = state.getBoard();

        // 确保图片已加载 - 修改这里：不再每次重新加载图片
        if (!imagesLoaded) {
            loadAndCacheImages();
        }

        // 直接使用缓存的图片 - 修改这里：不再创建新的ImageIcon
        ImageIcon flagIcon = new ImageIcon(flagImage);
        ImageIcon mineIcon = new ImageIcon(mineImage);

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                JButton btn = buttons[r][c];
                // 根据格子状态设置按钮
                if (cell.getStatus() == CellStatus.HIDDEN) {
                    // 隐藏状态：显示空按钮
                    btn.setIcon(null); // 隐蔽图片
                    btn.setEnabled(true);
                } else if (cell.getStatus() == CellStatus.FLAGGED) {
                    // 旗帜状态：显示旗子图片
                    btn.setIcon(flagIcon); // 使用缓存的图片
                    btn.setEnabled(true);
                    if (cell.isMine() && state.getStatus() == GameStatus.LOSE) {
                        btn.setBackground(Color.RED); // 点到雷后显示所有雷，如果被放了旗子 放旗子的那个按钮边框变红
                    }
                } else if (cell.getStatus() == CellStatus.OPEN) {

                    if (cell.isMine()) {
                        // 展示地雷图片
                        btn.setBackground(Color.RED);
                        btn.setIcon(mineIcon); // 使用缓存的图片
                    } else {
                        // 打开状态：禁用按钮，显示内容，
                        btn.setEnabled(false);
                        // 如果不是地雷：显示周围地雷数（0显示为空）
                        int n = cell.getAdjacentMines();
                        btn.setText(n == 0 ? "" : Integer.toString(n));
                        btn.setBackground(null); // 重置背景色
                    }
                }
            }
        }
    }

    /**
     * 检查游戏是否结束，如果结束则显示相应对话框
     */
    private void checkEnd() {
        // 游戏胜利：显示胜利对话框
        if (state.getStatus() == GameStatus.WIN) {
            JOptionPane.showMessageDialog(frame, "You win!", "Victory", JOptionPane.INFORMATION_MESSAGE);
            // 记录排名
            writeRanking(state);
        }
        // 游戏失败：先更新视图（显示所有地雷），然后显示失败对话框
        else if (state.getStatus() == GameStatus.LOSE) {
            updateView(); // 显示所有地雷
            JOptionPane.showMessageDialog(frame, "BOOM! You hit a mine.", "Game Over", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 将当前游戏记录写入排行榜文件
     * @param state 游戏状态对象，包含游戏难度和用时信息
     */
    void writeRanking(GameState state) {
        // 获取游戏用时（秒）
        int time = state.getNorthPanel().getElapsedSeconds();

        // 获取玩家姓名（通过输入对话框）
        String playerName = JOptionPane.showInputDialog(
                null,
                "恭喜完成游戏！\n请输入您的姓名以保存记录：",
                "保存游戏记录",
                JOptionPane.QUESTION_MESSAGE
        );
        // 如果玩家取消了输入或输入为空，使用默认名称
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "匿名玩家";
        } else {
            playerName = playerName.trim();
        }

        // 获取当前日期
        String currentDate = java.time.LocalDate.now().toString();

        // 构建记录字符串：玩家名,用时(秒),日期
        String record = String.format("%s,%d,%s", playerName, time, currentDate);

        // 根据游戏难度确定文件名
        String fileName;
        String difficultyName;

        // 假设Board类有getSize()方法返回BoardSize
        BoardSize boardSize = state.getBoard().getSize();

        switch (boardSize) {
            case EASY:
                fileName = "EasyRanking.txt";
                difficultyName = "简单";
                break;
            case MEDIUM:
                fileName = "MediumRanking.txt";
                difficultyName = "中等";
                break;
            case HARD:
                fileName = "HardRanking.txt";
                difficultyName = "困难";
                break;
            default:
                fileName = "EasyRanking.txt";
                difficultyName = "简单";
        }

        // 文件路径
        String filePath = "src/com/example/minesweeper/resource/" + fileName;

        try {
            // 创建目录（如果不存在）
            File directory = new File("src/com/example/minesweeper/resource/");
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 读取现有记录
            List<String> records = new ArrayList<>();
            File file = new File(filePath);

            if (file.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.trim().isEmpty()) {
                            records.add(line);
                        }
                    }
                }
            }
            // 添加新记录
            records.add(record);
            // 按用时排序（升序，用时越短排名越靠前）
            Collections.sort(records, new Comparator<String>() {
                @Override
                public int compare(String o1, String o2) {
                    try {
                        String[] parts1 = o1.split(",");
                        String[] parts2 = o2.split(",");

                        if (parts1.length >= 2 && parts2.length >= 2) {
                            int time1 = Integer.parseInt(parts1[1].trim());
                            int time2 = Integer.parseInt(parts2[1].trim());
                            return Integer.compare(time1, time2); // 按用时升序排列
                        }
                    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                        // 如果解析失败，保持原顺序
                    }
                    return 0;
                }
            });
            // 只保留前50条记录（防止文件过大）
            if (records.size() > 50) {
                records = records.subList(0, 50);
            }
            // 写入文件
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new FileWriter(filePath))) {
                for (String r : records) {
                    writer.println(r);
                }
            }
            // 显示成功消息
            JOptionPane.showMessageDialog(
                    null,
                    String.format("记录已保存！\n难度：%s\n用时：%d秒\n姓名：%s\n日期：%s\n您目前排名第%d名",
                            difficultyName, time, playerName, currentDate,
                            records.indexOf(record) + 1),
                    "保存成功",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException e) {
            // 文件写入失败
            JOptionPane.showMessageDialog(
                    null,
                    "保存排行榜失败：" + e.getMessage(),
                    "保存失败",
                    JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }
}