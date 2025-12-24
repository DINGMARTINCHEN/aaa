// PostDetailFrame.java - 添加评论功能
package view;

import controller.PostController;
import model.Comment;
import model.Post;
import model.User;
import pattern.composite.CommentComponent;
import pattern.composite.CommentComposite;
import pattern.composite.CommentLeaf;
import pattern.observer.PostLikeSubject;
import service.CommentService;
import service.SectionService;
import util.HtmlSanitizer;
import util.PermissionManager;

import javax.swing.*;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import java.awt.*;
import java.util.List;

public class PostDetailFrame extends JFrame {
    private final Post post;
    private final PostController controller;
    private final SectionService sectionService;
    private final CommentService commentService;
    private JEditorPane contentPane;
    private JLabel likesLabel;
    private JLabel commentCountLabel;
    private JButton likeButton;
    private JButton topButton;
    private JButton deleteButton;
    private JButton editButton;
    private JButton commentButton;

    // 评论相关组件
    private JPanel commentsPanel;
    private JTextArea commentInputArea;
    private JButton submitCommentButton;
    private JScrollPane commentsScrollPane;
    
    // 观察者模式相关
    private PostLikeSubject likeSubject;

    public PostDetailFrame(Post post, PostController controller) {
        this.post = post;
        this.controller = controller;
        this.sectionService = new SectionService();
        this.commentService = new CommentService();
        this.likeSubject = new PostLikeSubject();
        this.likeSubject.setLikes(post.getLikes());
        setTitle("帖子详情 - " + post.getTitle());
        setSize(1000, 900);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 检查查看权限
        if (!PermissionManager.canViewPost(controller.getCurrentUser())) {
            JOptionPane.showMessageDialog(this, "您没有查看帖子的权限");
            dispose();
            return;
        }

        // 创建主面板，使用左右分割
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(600); // 左侧宽度600像素
        splitPane.setBackground(new Color(245, 245, 245));
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧面板：帖子内容和图片
        JPanel leftPanel = createPostContentPanel();
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5)); // 左侧边距，右侧留空作为分割线

        // 右侧面板：评论列表和评论输入
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(245, 245, 245));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10)); // 左侧留空作为分割线，右侧边距

        // 右侧顶部：评论列表
        commentsPanel = createCommentsPanel();
        commentsScrollPane = new JScrollPane(commentsPanel);
        commentsScrollPane.setPreferredSize(new Dimension(350, 500));
        rightPanel.add(commentsScrollPane, BorderLayout.CENTER);

        // 右侧底部：评论输入框
        JPanel bottomPanel = createCommentInputPanel();
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        add(splitPane);

        // 加载评论
        loadComments();

        setVisible(true);
    }

    // 创建帖子内容面板
    private JPanel createPostContentPanel() {
        JPanel postPanel = new JPanel(new BorderLayout(10, 10));
        postPanel.setBackground(new Color(245, 245, 245));

        // 主内容面板，使用BoxLayout垂直排列
        JPanel contentContainer = new JPanel();
        contentContainer.setLayout(new BoxLayout(contentContainer, BoxLayout.Y_AXIS));
        contentContainer.setBackground(new Color(245, 245, 245));

        // 附件图片显示
        if (post.getAttachment() != null && !post.getAttachment().trim().isEmpty()) {
            String imagePath = "src/main/resources/upload/" + post.getAttachment();
            ImageIcon originalIcon = new ImageIcon(imagePath);
            if (originalIcon.getIconWidth() > 0) {
                int maxWidth = 550; // 减小最大宽度以适应左侧面板
                int maxHeight = 250; // 减小最大高度
                Image image = originalIcon.getImage();
                int width = image.getWidth(null);
                int height = image.getHeight(null);
                if (width > maxWidth || height > maxHeight) {
                    double ratio = Math.min((double) maxWidth / width, (double) maxHeight / height);
                    width = (int) (width * ratio);
                    height = (int) (height * ratio);
                }
                Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(scaled));
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                
                // 创建一个带滚动条的面板来容纳图片，以便在图片较大时可以滚动查看
                JScrollPane imageScrollPane = new JScrollPane(imageLabel);
                imageScrollPane.setPreferredSize(new Dimension(Math.min(width + 20, 620), Math.min(height + 20, 320)));
                imageScrollPane.setMaximumSize(new Dimension(620, 320));
                
                contentContainer.add(imageScrollPane);
                contentContainer.add(Box.createRigidArea(new Dimension(0, 10))); // 添加间距
            }
        }

        // 富文本内容显示
        contentPane = new JEditorPane();
        contentPane.setContentType("text/html");

        String safeHtml = HtmlSanitizer.sanitize(post.getContent());
        safeHtml = safeHtml.replace("&lt;", "<").replace("&gt;", ">");
        contentPane.setText("<html><body>" + safeHtml + "</body></html>");
        contentPane.setEditable(false);
        contentPane.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        StyleSheet styleSheet = ((HTMLEditorKit) contentPane.getEditorKit()).getStyleSheet();
        styleSheet.addRule("body { font-family: 微软雅黑; font-size: 16pt; }");
        JScrollPane contentScroll = new JScrollPane(contentPane);
        contentScroll.setPreferredSize(new Dimension(550, 150));
        contentContainer.add(contentScroll);
        contentContainer.add(Box.createRigidArea(new Dimension(0, 10))); // 添加间距

        // 信息面板
        JPanel infoPanel = new JPanel(new GridLayout(2, 4, 10, 5));
        infoPanel.setBackground(new Color(173, 216, 230));

        likesLabel = new JLabel("点赞数: " + post.getLikes());
        likesLabel.setForeground(Color.BLACK);
        infoPanel.add(likesLabel);

        commentCountLabel = new JLabel("评论数: " + commentService.getCommentCount(post.getId()));
        commentCountLabel.setForeground(Color.BLACK);
        infoPanel.add(commentCountLabel);

        infoPanel.add(new JLabel("作者: " + post.getUsername()));
        infoPanel.add(new JLabel("时间: " + post.getCreateTime().toString().substring(0, 19).replace("T", " ")));

        // 第二行：操作按钮
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonRow.setBackground(new Color(173, 216, 230));

        // 点赞按钮 - 所有用户都可以点赞
        likeButton = new JButton("点赞");
        likeButton.setBackground(new Color(30, 144, 255));
        likeButton.setForeground(new Color(30, 144, 255));
        likeButton.addActionListener(e -> likePost());
        buttonRow.add(likeButton);

        // 编辑按钮 - 根据权限显示
        editButton = new JButton("编辑");
        editButton.setBackground(new Color(0, 128, 0));
        editButton.setForeground(new Color(0, 128, 0));
        editButton.addActionListener(e -> editPost());
        if (PermissionManager.canEditPost(
                controller.getCurrentUser(),
                post.getUserId(),
                post.getSectionId())) {
            buttonRow.add(editButton);
        }

        // 删除按钮 - 根据权限显示
        deleteButton = new JButton("删除");
        deleteButton.setBackground(new Color(255, 69, 0));
        deleteButton.setForeground(new Color(255, 69, 0));
        deleteButton.addActionListener(e -> deletePost());
        if (PermissionManager.canDeletePost(
                controller.getCurrentUser(),
                post.getUserId(),
                post.getSectionId())) {
            buttonRow.add(deleteButton);
        }

        // 置顶按钮 - 根据权限显示
        topButton = new JButton(post.isTop() ? "取消置顶" : "置顶");
        topButton.setBackground(new Color(255, 165, 0));
        topButton.setForeground(new Color(255, 165, 0));
        topButton.addActionListener(e -> toggleTop());
        if (PermissionManager.canTopPost(controller.getCurrentUser(), post.getSectionId())) {
            buttonRow.add(topButton);
        }

        infoPanel.add(buttonRow);
        contentContainer.add(infoPanel);

        // 将内容容器添加到面板
        JScrollPane mainScrollPane = new JScrollPane(contentContainer);
        mainScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        postPanel.add(mainScrollPane, BorderLayout.CENTER);

        return postPanel;
    }

    // 创建评论列表面板
    private JPanel createCommentsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 评论标题
        JLabel titleLabel = new JLabel("评论列表");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(51, 51, 51));
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        return panel;
    }

    // 创建评论输入面板
    private JPanel createCommentInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(240, 240, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel inputLabel = new JLabel("发表评论:");
        inputLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        panel.add(inputLabel, BorderLayout.NORTH);

        commentInputArea = new JTextArea(4, 50);
        commentInputArea.setLineWrap(true);
        commentInputArea.setWrapStyleWord(true);
        commentInputArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        commentInputArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JScrollPane inputScroll = new JScrollPane(commentInputArea);
        panel.add(inputScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        submitCommentButton = new JButton("提交评论");
        submitCommentButton.setBackground(new Color(30, 144, 255));
        submitCommentButton.setForeground(new Color(30, 144, 255));
        submitCommentButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        submitCommentButton.addActionListener(e -> submitComment());
        buttonPanel.add(submitCommentButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // 加载评论
    private void loadComments() {
        commentsPanel.removeAll();

        // 评论标题
        JLabel titleLabel = new JLabel("评论列表 (" + commentService.getCommentCount(post.getId()) + ")");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(51, 51, 51));
        commentsPanel.add(titleLabel);
        commentsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        List<Comment> comments = commentService.getCommentsByPostId(post.getId());

        // 使用组合模式构建评论结构
        CommentComposite rootComposite = new CommentComposite(new Comment());
        rootComposite.getComment().setContent("根评论");
        rootComposite.getComment().setNickname("root");

        // 将评论按父子关系组织
        for (Comment comment : comments) {
            if (comment.getParentId() == 0) {
                // 主评论
                CommentLeaf leaf = new CommentLeaf(comment);
                rootComposite.add(leaf);
            } else {
                // 回复评论，需要找到父评论并添加为子节点
                CommentComposite parentComposite = findParentComment(rootComposite, comment.getParentId());
                if (parentComposite != null) {
                    CommentLeaf replyLeaf = new CommentLeaf(comment);
                    parentComposite.add(replyLeaf);
                } else {
                    // 如果找不到父评论，则作为主评论添加
                    CommentLeaf leaf = new CommentLeaf(comment);
                    rootComposite.add(leaf);
                }
            }
        }

        // 显示评论结构
        for (int i = 0; i < rootComposite.getChildrenCount(); i++) {
            CommentComponent child = rootComposite.getChild(i);
            commentsPanel.add(createCommentItemWithComposite(child));
            commentsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        commentsPanel.revalidate();
        commentsPanel.repaint();
    }

    // 递归查找父评论
    private CommentComposite findParentComment(CommentComposite parent, int parentId) {
        if (parent.getComment().getId() == parentId) {
            return parent;
        }
        
        for (int i = 0; i < parent.getChildrenCount(); i++) {
            CommentComponent child = parent.getChild(i);
            if (child instanceof CommentComposite && child.getComment().getId() == parentId) {
                return (CommentComposite) child;
            } else if (child instanceof CommentComposite) {
                CommentComposite found = findParentComment((CommentComposite) child, parentId);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // 扩展CommentComposite类以提供获取子节点数量的方法
    private int getChildrenCount(CommentComposite composite) {
        int count = 0;
        for (int i = 0; i < 100; i++) { // 假设不会超过100个子节点
            if (composite.getChild(i) != null) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    // 创建单个评论项（使用组合模式）
    private JPanel createCommentItemWithComposite(CommentComponent component) {
        JPanel commentPanel = new JPanel(new BorderLayout(10, 5));
        commentPanel.setBackground(new Color(250, 250, 250));
        commentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        commentPanel.setMaximumSize(new Dimension(900, 200));

        // 评论头部：用户信息和时间
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(250, 250, 250));

        JLabel userLabel = new JLabel(component.getComment().getNickname() + " (" + component.getComment().getUsername() + ")");
        userLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        userLabel.setForeground(new Color(30, 144, 255));

        JLabel timeLabel = new JLabel(component.getComment().getCreateTime().toString().substring(0, 19).replace("T", " "));
        timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        timeLabel.setForeground(Color.GRAY);

        headerPanel.add(userLabel, BorderLayout.WEST);
        headerPanel.add(timeLabel, BorderLayout.EAST);

        // 评论内容
        JTextArea contentArea = new JTextArea(component.getComment().getContent());
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setBackground(new Color(250, 250, 250));
        contentArea.setBorder(null);

        // 操作按钮
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(new Color(250, 250, 250));

        // 回复按钮
        JButton replyButton = new JButton("回复");
        replyButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        replyButton.addActionListener(e -> replyToComment(component.getComment()));
        actionPanel.add(replyButton);

        // 删除按钮（只有管理员、版主或评论者本人可以删除）
        User currentUser = controller.getCurrentUser();
        boolean canDeleteComment = false;

        if ("admin".equals(currentUser.getRole())) {
            canDeleteComment = true;
        } else if ("moderator".equals(currentUser.getRole())) {
            // 版主可以删除自己板块内的评论
            // 这里简化处理，版主可以删除所有评论
            canDeleteComment = true;
        } else if ("user".equals(currentUser.getRole())) {
            // 用户只能删除自己的评论
            canDeleteComment = component.getComment().getUserId() == currentUser.getId();
        }

        if (canDeleteComment) {
            JButton deleteCommentButton = new JButton("删除");
            deleteCommentButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            deleteCommentButton.setForeground(Color.RED);
            deleteCommentButton.addActionListener(e -> deleteComment(component.getComment()));
            actionPanel.add(deleteCommentButton);
        }

        commentPanel.add(headerPanel, BorderLayout.NORTH);
        commentPanel.add(new JScrollPane(contentArea), BorderLayout.CENTER);
        commentPanel.add(actionPanel, BorderLayout.SOUTH);

        // 如果是复合评论，递归添加子评论
        if (component instanceof CommentComposite) {
            CommentComposite composite = (CommentComposite) component;
            JPanel repliesPanel = new JPanel();
            repliesPanel.setLayout(new BoxLayout(repliesPanel, BoxLayout.Y_AXIS));
            repliesPanel.setBackground(new Color(245, 245, 250));
            repliesPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 0));
            
            for (int i = 0; i < getChildrenCount(composite); i++) {
                CommentComponent child = composite.getChild(i);
                repliesPanel.add(createCommentItemWithComposite(child));
                repliesPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
            
            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.add(repliesPanel, BorderLayout.CENTER);
            commentPanel.add(wrapper, BorderLayout.SOUTH);
        }

        return commentPanel;
    }

    // 提交评论
    private void submitComment() {
        String content = commentInputArea.getText().trim();

        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "评论内容不能为空");
            return;
        }

        if (content.length() > 1000) {
            JOptionPane.showMessageDialog(this, "评论内容不能超过1000字");
            return;
        }

        try {
            Comment comment = new Comment();
            comment.setPostId(post.getId());
            comment.setContent(content);
            comment.setParentId(0); // 主评论

            int result = commentService.addComment(comment, controller.getCurrentUser());

            if (result > 0) {
                JOptionPane.showMessageDialog(this, "评论发表成功！");
                commentInputArea.setText("");
                loadComments();
                updateCommentCount();
            } else {
                JOptionPane.showMessageDialog(this, "评论发表失败");
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "评论发表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 回复评论
    private void replyToComment(Comment parentComment) {
        String replyContent = JOptionPane.showInputDialog(this,
                "回复 @" + parentComment.getNickname() + ":",
                "回复评论",
                JOptionPane.PLAIN_MESSAGE);

        if (replyContent != null && !replyContent.trim().isEmpty()) {
            if (replyContent.length() > 500) {
                JOptionPane.showMessageDialog(this, "回复内容不能超过500字");
                return;
            }

            try {
                Comment reply = new Comment();
                reply.setPostId(post.getId());
                reply.setContent("回复 @" + parentComment.getNickname() + ": " + replyContent);
                reply.setParentId(parentComment.getId());

                int result = commentService.addComment(reply, controller.getCurrentUser());

                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "回复成功！");
                    loadComments();
                    updateCommentCount();
                } else {
                    JOptionPane.showMessageDialog(this, "回复失败");
                }
            } catch (SecurityException e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "回复失败: " + e.getMessage());
            }
        }
    }

    // 删除评论
    private void deleteComment(Comment comment) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除这条评论吗？",
                "删除确认",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = commentService.deleteComment(comment.getId(), controller.getCurrentUser());
                if (success) {
                    JOptionPane.showMessageDialog(this, "评论删除成功");
                    loadComments();
                    updateCommentCount();
                } else {
                    JOptionPane.showMessageDialog(this, "评论删除失败");
                }
            } catch (SecurityException e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "评论删除失败: " + e.getMessage());
            }
        }
    }

    // 更新评论数显示
    private void updateCommentCount() {
        int count = commentService.getCommentCount(post.getId());
        commentCountLabel.setText("评论数: " + count);
    }

    private void likePost() {
        try {
            boolean success = controller.likePost(post.getId());
            if (success) {
                post.setLikes(post.getLikes() + 1);
                likesLabel.setText("点赞数: " + post.getLikes());
                JOptionPane.showMessageDialog(this, "点赞成功！");
                
                // 使用观察者模式通知点赞数变化
                likeSubject.incrementLikes();
            } else {
                JOptionPane.showMessageDialog(this, "点赞失败");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "点赞失败: " + e.getMessage());
        }
    }

    private void toggleTop() {
        try {
            boolean newTop = !post.isTop();
            boolean success = controller.toggleTopStatus(post.getId(), newTop);
            if (success) {
                post.setTop(newTop);
                topButton.setText(newTop ? "取消置顶" : "置顶");
                JOptionPane.showMessageDialog(this, newTop ? "置顶成功" : "取消置顶成功");
            } else {
                JOptionPane.showMessageDialog(this, "操作失败");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "操作失败: " + e.getMessage());
        }
    }

    private void deletePost() {
        int confirm = JOptionPane.showConfirmDialog(this, "确认删除此帖？", "删除确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = controller.deletePost(post.getId());
                if (success) {
                    JOptionPane.showMessageDialog(this, "删除成功");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage());
            }
        }
    }

    private void editPost() {
        new EditPostFrame(post, controller);
        dispose();
    }
}