// NewPostFrame.java - 已修复StringWriter导入问题
package view;

import controller.PostController;
import model.Section;
import model.User;
import service.SectionService;
import util.HtmlSanitizer;

import javax.swing.*;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import java.awt.*;
import java.io.File;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class NewPostFrame extends JFrame {
    private final PostController controller;
    private final SectionService sectionService;
    private JTextField titleField;
    private JEditorPane contentArea;
    private JComboBox<String> typeCombo;
    private JLabel attachmentLabel;
    private File selectedFile;
    private JComboBox<Section> sectionCombo;

    public NewPostFrame(PostController controller) {
        this.controller = controller;
        this.sectionService = new SectionService();
        setTitle("发布新帖");
        setSize(800, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 顶部工具栏
        JToolBar toolBar = createToolBar();
        mainPanel.add(toolBar, BorderLayout.NORTH);

        // 中间区域：输入面板
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // 顶部信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题行
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("标题:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        titleField = new JTextField();
        titleField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoPanel.add(titleField, gbc);

        // 版块选择行
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("版块:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        sectionCombo = new JComboBox<>();
        loadSections();
        infoPanel.add(sectionCombo, gbc);

        // 类型行
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("类型:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1.0;
        String[] types = {"text", "image"};
        typeCombo = new JComboBox<>(types);
        typeCombo.setSelectedIndex(0);
        infoPanel.add(typeCombo, gbc);

        centerPanel.add(infoPanel, BorderLayout.NORTH);

        // 内容编辑区
        contentArea = new JEditorPane();
        contentArea.setContentType("text/html");
        contentArea.setEditorKit(new HTMLEditorKit());
        contentArea.setText("<html><body><p></p></body></html>");
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(contentArea);
        scrollPane.setPreferredSize(new Dimension(750, 400));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // 附件面板
        JPanel attachmentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        attachmentPanel.setBackground(new Color(245, 245, 245));

        JButton attachBtn = new JButton("添加附件");
        attachBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedFile = fileChooser.getSelectedFile();
                attachmentLabel.setText("附件: " + selectedFile.getName());

                // 自动将类型改为image
                if (selectedFile.getName().toLowerCase().matches(".*\\.(jpg|jpeg|png|gif|bmp)$")) {
                    typeCombo.setSelectedItem("image");
                }
            }
        });
        attachmentPanel.add(attachBtn);

        attachmentLabel = new JLabel("未选择附件");
        attachmentPanel.add(attachmentLabel);

        centerPanel.add(attachmentPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(245, 245, 245));

        JButton postBtn = new JButton("发布");
        postBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        postBtn.setBackground(new Color(76, 175, 80));
        postBtn.setForeground(Color.WHITE);
        postBtn.setPreferredSize(new Dimension(100, 35));
        postBtn.addActionListener(e -> savePost());
        bottomPanel.add(postBtn);

        JButton previewBtn = new JButton("预览");
        previewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        previewBtn.setPreferredSize(new Dimension(100, 35));
        previewBtn.addActionListener(e -> previewPost());
        bottomPanel.add(previewBtn);

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        cancelBtn.addActionListener(e -> dispose());
        bottomPanel.add(cancelBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(new Color(240, 240, 240));

        // 基础格式化按钮
        addToolBarButton(toolBar, "粗体", "B", e -> insertHTML("<b>", "</b>"));
        addToolBarButton(toolBar, "斜体", "I", e -> insertHTML("<i>", "</i>"));
        addToolBarButton(toolBar, "下划线", "U", e -> insertHTML("<u>", "</u>"));

        toolBar.addSeparator();

        addToolBarButton(toolBar, "标题1", "H1", e -> insertHTML("<h1>", "</h1>"));
        addToolBarButton(toolBar, "标题2", "H2", e -> insertHTML("<h2>", "</h2>"));
        addToolBarButton(toolBar, "标题3", "H3", e -> insertHTML("<h3>", "</h3>"));

        toolBar.addSeparator();

        JButton colorBtn = new JButton("A");
        colorBtn.setToolTipText("文字颜色");
        colorBtn.setForeground(Color.RED);
        colorBtn.addActionListener(e -> {
            Color color = JColorChooser.showDialog(this, "选择文字颜色", Color.BLACK);
            if (color != null) {
                String hex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
                insertHTML("<span style='color:" + hex + "'>", "</span>");
            }
        });
        toolBar.add(colorBtn);

        return toolBar;
    }

    private void addToolBarButton(JToolBar toolBar, String tooltip, String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.addActionListener(action);
        toolBar.add(button);
    }

    private void loadSections() {
        try {
            // 从服务层加载所有版块
            var sections = sectionService.getAllSections();
            DefaultComboBoxModel<Section> model = new DefaultComboBoxModel<>();

            // 所有登录用户都可以在所有版块发帖
            for (Section section : sections) {
                model.addElement(section);
            }

            sectionCombo.setModel(model);

            if (model.getSize() > 0) {
                sectionCombo.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(this, "暂无版块可供选择");
                dispose();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            DefaultComboBoxModel<Section> model = new DefaultComboBoxModel<>();
            Section defaultSection = new Section();
            defaultSection.setId(1);
            defaultSection.setName("默认版块");
            model.addElement(defaultSection);
            sectionCombo.setModel(model);
        }
    }

    // 检查用户是否在某个版块有发帖权限
    private boolean hasPostPermissionInSection(User user, Section section) {
        if (user == null || section == null) return false;

        switch (user.getRole()) {
            case "admin":
                return true; // 管理员可以在所有版块发帖
            case "moderator":
                // 版主只能在自己管理的版块发帖
                return section.getModeratorId() == user.getId();
            case "user":
                // 普通用户只能在公开版块发帖
                return "public".equals(section.getAccessLevel());
            default:
                return false;
        }
    }

    private void insertHTML(String startTag, String endTag) {
        try {
            int start = contentArea.getSelectionStart();
            int end = contentArea.getSelectionEnd();

            if (start != end) {
                String selectedText = contentArea.getSelectedText();
                String newText = startTag + selectedText + endTag;
                contentArea.replaceSelection(newText);
            } else {
                contentArea.replaceSelection(startTag + endTag);
                contentArea.setCaretPosition(contentArea.getCaretPosition() - endTag.length());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "格式化操作失败: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void previewPost() {
        String title = titleField.getText().trim();
        String content = getInnerHTML();

        if (title.isEmpty() && content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先输入标题和内容");
            return;
        }

        JDialog previewDialog = new JDialog(this, "帖子预览", true);
        previewDialog.setSize(600, 500);
        previewDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        if (!title.isEmpty()) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
            panel.add(titleLabel, BorderLayout.NORTH);
        }

        if (!content.isEmpty()) {
            JEditorPane previewPane = new JEditorPane();
            previewPane.setContentType("text/html");
            previewPane.setText("<html><body>" + content + "</body></html>");
            previewPane.setEditable(false);
            panel.add(new JScrollPane(previewPane), BorderLayout.CENTER);
        }

        previewDialog.add(panel);
        previewDialog.setVisible(true);
    }

    private String getInnerHTML() {
        try {
            HTMLEditorKit kit = (HTMLEditorKit) contentArea.getEditorKit();
            HTMLDocument doc = (HTMLDocument) contentArea.getDocument();
            StringWriter writer = new StringWriter();
            kit.write(writer, doc, 0, doc.getLength());
            String full = writer.toString();

            int bodyStart = full.toLowerCase().indexOf("<body");
            if (bodyStart >= 0) {
                bodyStart = full.indexOf('>', bodyStart) + 1;
                int bodyEnd = full.toLowerCase().lastIndexOf("</body>");
                if (bodyEnd > bodyStart) {
                    return full.substring(bodyStart, bodyEnd).trim();
                }
            }
            return full.trim();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "";
        }
    }

    private void savePost() {
        String title = titleField.getText().trim();
        String rawContent = getInnerHTML();
        String content = HtmlSanitizer.sanitize(rawContent);

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "标题和内容不能为空");
            return;
        }

        // 如果有附件，保存到服务器
        String attachmentName = null;
        if (selectedFile != null) {
            try {
                Path uploadDir = Paths.get("src/main/resources/upload");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                String originalName = selectedFile.getName();
                String timestamp = String.valueOf(System.currentTimeMillis());
                String newFileName = timestamp + "_" + originalName;
                Path destPath = uploadDir.resolve(newFileName);

                Files.copy(selectedFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
                attachmentName = newFileName;

                System.out.println("附件已保存到: " + destPath.toString());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "附件上传失败: " + ex.getMessage());
                ex.printStackTrace();
                return;
            }
        }

        // 获取选中的版块
        Section selectedSection = (Section) sectionCombo.getSelectedItem();
        int sectionId = selectedSection != null ? selectedSection.getId() : 1;

        // 使用控制器创建帖子
        boolean success = controller.createPost(
                title,
                content,
                (String) typeCombo.getSelectedItem(),
                sectionId,
                attachmentName
        );

        if (success) {
            dispose();
        }
    }
}