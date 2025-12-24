// MainFrame.java（完整版，添加评论数显示）
package view;

import controller.PostController;
import model.Post;
import model.Section;
import model.User;
import service.CommentService;
import util.PermissionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;

public class MainFrame extends JFrame {
    private User currentUser;
    private JComboBox<Object> sectionCombo;
    private JComboBox<String> sortCombo;
    private JTextField searchField;
    private JTable postTable;
    private DefaultTableModel tableModel;
    private JButton newPostButton;
    private JButton refreshButton;
    private JButton viewDetailButton;
    private JButton profileButton;
    private JButton deleteButton;
    private JButton topButton;
    public PostController postController;
    private CommentService commentService;

    public MainFrame(User user) {
        this.currentUser = user;
        this.postController = new PostController(this);
        this.commentService = new CommentService();

        setTitle("校园论坛系统 - " + user.getNickname() + " (" + user.getRole() + ")");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JToolBar toolBar = new JToolBar();
        toolBar.setBackground(new Color(173, 216, 230)); // 浅蓝
        toolBar.setForeground(Color.BLACK);
        toolBar.setFloatable(false);

        JLabel rangeLabel = new JLabel("查看范围：");
        rangeLabel.setForeground(Color.BLACK);
        rangeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        toolBar.add(rangeLabel);
        sectionCombo = new JComboBox<>();
        sectionCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        toolBar.add(sectionCombo);

        toolBar.addSeparator();
        JLabel sortLabel = new JLabel("排序：");
        sortLabel.setForeground(Color.BLACK);
        sortLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        toolBar.add(sortLabel);
        sortCombo = new JComboBox<>(new String[]{"按时间排序（最新在前）", "按热度排序（点赞最多在前）"});
        sortCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        toolBar.add(sortCombo);

        toolBar.addSeparator();
        JLabel searchLabel = new JLabel("搜索关键词：");
        searchLabel.setForeground(Color.BLACK);
        searchLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        toolBar.add(searchLabel);
        searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 所有登录用户都可以搜索
        toolBar.add(searchField);

        JButton searchBtn = new JButton("搜索");
        searchBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        searchBtn.setBackground(new Color(30, 144, 255));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(e -> postController.loadPosts());

        // 所有登录用户都可以搜索
        toolBar.add(searchBtn);

        add(toolBar, BorderLayout.NORTH);

        // 更新表格列名，添加"评论"列
        String[] columns = {"ID", "标题", "作者@版块", "附件", "发布时间", "浏览", "点赞", "评论", "置顶"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 5 || columnIndex == 6 || columnIndex == 7) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        postTable = new JTable(tableModel);
        postTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        postTable.setRowHeight(35);

        // 设置列宽
        postTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        postTable.getColumnModel().getColumn(1).setPreferredWidth(300); // 标题
        postTable.getColumnModel().getColumn(2).setPreferredWidth(200); // 作者@版块
        postTable.getColumnModel().getColumn(3).setPreferredWidth(100); // 附件
        postTable.getColumnModel().getColumn(4).setPreferredWidth(150); // 发布时间
        postTable.getColumnModel().getColumn(5).setPreferredWidth(60);  // 浏览
        postTable.getColumnModel().getColumn(6).setPreferredWidth(60);  // 点赞
        postTable.getColumnModel().getColumn(7).setPreferredWidth(60);  // 评论
        postTable.getColumnModel().getColumn(8).setPreferredWidth(60);  // 置顶

        // 设置列居中
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < postTable.getColumnCount(); i++) {
            if (i == 5 || i == 6 || i == 7 || i == 8) { // 数字列和置顶列居中
                postTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        JScrollPane scrollPane = new JScrollPane(postTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(new Color(245, 245, 245));

        // 发新帖按钮 - 所有用户都可以
        newPostButton = new JButton("发新帖");
        newPostButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        newPostButton.setBackground(new Color(30, 144, 255));
        newPostButton.setForeground(new Color(30, 144, 255));
        newPostButton.setPreferredSize(new Dimension(100, 40));
        buttonPanel.add(newPostButton);

        // 刷新按钮 - 所有用户都可以
        refreshButton = new JButton("刷新");
        refreshButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        refreshButton.setBackground(new Color(100, 149, 237));
        refreshButton.setForeground(new Color(100, 149, 237));
        refreshButton.setPreferredSize(new Dimension(100, 40));
        buttonPanel.add(refreshButton);

        // 查看详情按钮 - 所有用户都可以
        viewDetailButton = new JButton("查看详情");
        viewDetailButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        viewDetailButton.setBackground(new Color(0, 128, 0));
        viewDetailButton.setForeground(new Color(0, 128, 0));
        viewDetailButton.setPreferredSize(new Dimension(100, 40));
        buttonPanel.add(viewDetailButton);

        // 删除按钮 - 只对版主和管理员显示
        deleteButton = new JButton("删除");
        deleteButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        deleteButton.setBackground(new Color(255, 69, 0));
        deleteButton.setForeground(new Color(255, 69, 0));
        deleteButton.setPreferredSize(new Dimension(100, 40));
        deleteButton.addActionListener(e -> deletePost());
        // 普通用户看不到删除按钮
        if (!"user".equals(user.getRole())) {
            buttonPanel.add(deleteButton);
        }

        // 置顶按钮 - 只对版主和管理员显示
        topButton = new JButton("置顶/取消");
        topButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        topButton.setBackground(new Color(255, 165, 0));
        topButton.setForeground(new Color(255, 165, 0));
        topButton.setPreferredSize(new Dimension(100, 40));
        topButton.addActionListener(e -> toggleTop());
        // 普通用户看不到置顶按钮
        if (!"user".equals(user.getRole())) {
            buttonPanel.add(topButton);
        }

        // 个人信息维护按钮 - 所有用户都可以
        profileButton = new JButton("个人信息");
        profileButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        profileButton.setBackground(new Color(255, 165, 0));
        profileButton.setForeground(new Color(255, 165, 0));
        profileButton.setPreferredSize(new Dimension(100, 40));
        buttonPanel.add(profileButton);

        add(buttonPanel, BorderLayout.SOUTH);

        newPostButton.addActionListener(e -> postController.openNewPost());
        refreshButton.addActionListener(e -> postController.loadPosts());
        viewDetailButton.addActionListener(e -> postController.viewPostDetail());
        profileButton.addActionListener(e -> postController.openProfileEdit());

        // 【关键修复】排序方式切换时自动刷新
        sortCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                postController.loadPosts();
            }
        });

        // 【额外优化】版块切换时也自动刷新
        sectionCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                postController.loadPosts();
            }
        });

        // 双击查看详情
        postTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    postController.viewPostDetail();
                }
            }
        });

        // 添加键盘快捷键
        setupKeyboardShortcuts();

        postController.initSections();
        sectionCombo.insertItemAt("=== 全部版块 ===", 0);
        sectionCombo.setSelectedIndex(0);

        // 初始加载帖子
        postController.loadPosts();

        setVisible(true);
    }

    // 设置键盘快捷键
    private void setupKeyboardShortcuts() {
        // F5刷新
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("F5"), "refresh");
        getRootPane().getActionMap().put("refresh", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                postController.loadPosts();
            }
        });

        // Ctrl+N发新帖
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("control N"), "newPost");
        getRootPane().getActionMap().put("newPost", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                postController.openNewPost();
            }
        });

        // Enter键搜索
        searchField.addActionListener(e -> postController.loadPosts());
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isShowAllSections() {
        Object selected = sectionCombo.getSelectedItem();
        return selected != null && "=== 全部版块 ===".equals(selected.toString());
    }

    public Section getSelectedSection() {
        Object selected = sectionCombo.getSelectedItem();
        return selected instanceof Section ? (Section) selected : null;
    }

    public String getSortType() {
        return (String) sortCombo.getSelectedItem();
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public int getSelectedPostId() {
        int row = postTable.getSelectedRow();
        if (row == -1) return -1;
        Object idObj = tableModel.getValueAt(row, 0);
        if (idObj instanceof Integer) {
            return (Integer) idObj;
        } else if (idObj instanceof String) {
            try {
                return Integer.parseInt((String) idObj);
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    public void setSections(java.util.List<Section> sections) {
        sectionCombo.removeAllItems();
        sectionCombo.addItem("=== 全部版块 ===");
        for (Section s : sections) {
            sectionCombo.addItem(s);
        }
        sectionCombo.setSelectedIndex(0);
    }

    // 加载帖子到表格（由PostController调用）
    public void loadPostsToTable(java.util.List<Post> posts) {
        tableModel.setRowCount(0);

        if (posts == null || posts.isEmpty()) {
            return;
        }

        for (Post post : posts) {
            // 获取评论数
            int commentCount = commentService.getCommentCount(post.getId());

            // 处理附件显示
            String attachmentInfo = "无";
            if (post.getAttachment() != null && !post.getAttachment().trim().isEmpty()) {
                if (post.getAttachment().toLowerCase().matches(".*\\.(jpg|jpeg|png|gif|bmp)$")) {
                    attachmentInfo = "[图片]";
                } else {
                    attachmentInfo = "[附件]";
                }
            }

            // 处理时间显示
            String timeStr = "";
            if (post.getCreateTime() != null) {
                timeStr = post.getCreateTime().toString().substring(0, 19).replace("T", " ");
            }

            tableModel.addRow(new Object[]{
                    post.getId(),
                    post.isTop() ? "[置顶] " + post.getTitle() : post.getTitle(),
                    post.getUsername() + " @ " + post.getSectionName(),
                    attachmentInfo,
                    timeStr,
                    post.getViews(),
                    post.getLikes(),
                    commentCount,
                    post.isTop() ? "是" : "否"
            });
        }

        // 如果有数据，选中第一行
        if (tableModel.getRowCount() > 0) {
            postTable.setRowSelectionInterval(0, 0);
        }
    }

    // 删除帖子
    private void deletePost() {
        int postId = getSelectedPostId();
        if (postId != -1) {
            int row = postTable.getSelectedRow();
            String postTitle = (String) tableModel.getValueAt(row, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要删除帖子《" + postTitle + "》吗？\n此操作不可恢复！",
                    "删除确认",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                postController.deletePost(postId);
            }
        } else {
            JOptionPane.showMessageDialog(this, "请先选择一个帖子", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    // 切换置顶状态
    private void toggleTop() {
        int postId = getSelectedPostId();
        if (postId != -1) {
            int row = postTable.getSelectedRow();
            boolean isTop = "是".equals(tableModel.getValueAt(row, 8));

            String action = isTop ? "取消置顶" : "置顶";
            String postTitle = (String) tableModel.getValueAt(row, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要" + action + "帖子《" + postTitle + "》吗？",
                    action + "确认",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                postController.toggleTopStatus(postId, !isTop);
            }
        } else {
            JOptionPane.showMessageDialog(this, "请先选择一个帖子", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    // 显示状态消息
    public void showStatusMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "系统提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 显示错误消息
    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

    // 获取选中的帖子信息
    public String getSelectedPostTitle() {
        int row = postTable.getSelectedRow();
        if (row == -1) return "";
        return (String) tableModel.getValueAt(row, 1);
    }

    // 更新单行数据（用于点赞、评论数更新等）
    public void updateRowData(int postId, int viewCount, int likeCount, int commentCount) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Object idObj = tableModel.getValueAt(i, 0);
            int currentId = -1;

            if (idObj instanceof Integer) {
                currentId = (Integer) idObj;
            } else if (idObj instanceof String) {
                try {
                    currentId = Integer.parseInt((String) idObj);
                } catch (NumberFormatException e) {
                    continue;
                }
            }

            if (currentId == postId) {
                tableModel.setValueAt(viewCount, i, 5);
                tableModel.setValueAt(likeCount, i, 6);
                tableModel.setValueAt(commentCount, i, 7);
                break;
            }
        }
    }
}