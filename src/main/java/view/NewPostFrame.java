// NewPostFrame.java - 已修复StringWriter导入问题
package view;

import controller.PostController;
import model.Section;
import model.User;
import pattern.factory.PostFactoryMethod;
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

        // 工具栏
        JToolBar toolBar = createToolBar();

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.add(new JLabel("标题:"));
        titleField = new JTextField(40);
        titlePanel.add(titleField);

        // 组合工具栏和标题
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(toolBar, BorderLayout.NORTH);
        topPanel.add(titlePanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 内容编辑区
        contentArea = new JEditorPane();
        contentArea.setContentType("text/html");
        HTMLEditorKit kit = new HTMLEditorKit();
        contentArea.setEditorKit(kit);
        contentArea.setText("<html><body><p>在此输入帖子内容...</p></body></html>");
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(750, 300));
        mainPanel.add(contentScroll, BorderLayout.CENTER);

        // 底部面板
        JPanel bottomPanel = createBottomPanel();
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

        toolBar.addSeparator();

        addToolBarButton(toolBar, "项目符号", "•", e -> insertHTML("<ul><li>", "</li></ul>"));
        addToolBarButton(toolBar, "编号列表", "1.", e -> insertHTML("<ol><li>", "</li></ol>"));

        toolBar.addSeparator();

        addToolBarButton(toolBar, "链接", "🔗", e -> insertLink());

        return toolBar;
    }

    private void addToolBarButton(JToolBar toolBar, String tooltip, String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.addActionListener(listener);
        button.setPreferredSize(new Dimension(40, 30));
        toolBar.add(button);
    }

    private void insertHTML(String openTag, String closeTag) {
        try {
            int start = contentArea.getSelectionStart();
            int end = contentArea.getSelectionEnd();

            if (start != end) {
                String selectedText = contentArea.getSelectedText();
                String newText = openTag + selectedText + closeTag;
                contentArea.replaceSelection(newText);
            } else {
                contentArea.replaceSelection(openTag + closeTag);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "格式化操作失败: " + ex.getMessage());
        }
    }

    private void insertLink() {
        String url = JOptionPane.showInputDialog(this, "请输入链接地址:", "http://");
        if (url != null && !url.trim().isEmpty()) {
            String linkText = JOptionPane.showInputDialog(this, "请输入链接文字:", "链接文字");
            if (linkText != null && !linkText.trim().isEmpty()) {
                insertHTML("<a href='" + url + "' target='_blank' rel='noopener noreferrer'>" + linkText + "</a>", "");
            }
        }
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new GridLayout(4, 2, 15, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // 帖子类型选择
        bottomPanel.add(new JLabel("帖子类型:"));
        typeCombo = new JComboBox<>(new String[]{"纯文本", "带图片"});
        typeCombo.setSelectedIndex(0);
        bottomPanel.add(typeCombo);

        // 版块选择
        bottomPanel.add(new JLabel("选择版块:"));
        sectionCombo = new JComboBox<>();
        loadSections();
        bottomPanel.add(sectionCombo);

        // 附件选择
        bottomPanel.add(new JLabel("附件图片:"));
        attachmentLabel = new JLabel("无");
        bottomPanel.add(attachmentLabel);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton selectFileBtn = new JButton("选择图片");
        selectFileBtn.setBackground(new Color(0, 128, 0));
        selectFileBtn.setForeground(new Color(0, 128, 0));
        selectFileBtn.addActionListener(e -> selectAttachment());
        buttonPanel.add(selectFileBtn);

        JButton postBtn = new JButton("发布帖子");
        postBtn.setBackground(new Color(0, 128, 0));
        postBtn.setForeground(new Color(0, 128, 0));
        postBtn.addActionListener(e -> savePost());
        buttonPanel.add(postBtn);

        JButton previewBtn = new JButton("预览");
        previewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        previewBtn.setPreferredSize(new Dimension(100, 35));
        previewBtn.addActionListener(e -> previewPost());
        buttonPanel.add(previewBtn);

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        cancelBtn.addActionListener(e -> dispose());
        buttonPanel.add(cancelBtn);

        bottomPanel.add(buttonPanel);
        bottomPanel.add(new JPanel()); // 空面板用于布局

        return bottomPanel;
    }

    private void loadSections() {
        try {
            java.util.List<Section> sections = sectionService.getAllSections();
            for (Section section : sections) {
                sectionCombo.addItem(section);
            }
            if (sectionCombo.getItemCount() > 0) {
                sectionCombo.setSelectedIndex(0);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载版块失败: " + e.getMessage());
        }
    }

    private void selectAttachment() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "图片文件", "jpg", "jpeg", "png", "gif", "bmp"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            attachmentLabel.setText(selectedFile.getName());
        }
    }

    private void previewPost() {
        String title = titleField.getText().trim();
        String content = getInnerHTML();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写完整标题和内容");
            return;
        }

        JDialog previewDialog = new JDialog(this, "预览帖子", true);
        previewDialog.setSize(600, 500);
        previewDialog.setLocationRelativeTo(this);

        JEditorPane previewPane = new JEditorPane();
        previewPane.setContentType("text/html");
        previewPane.setText("<html><body><h2>" + title + "</h2>" + content + "</body></html>");
        previewPane.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(previewPane);
        previewDialog.add(scrollPane);

        previewDialog.setVisible(true);
    }

    private void savePost() {
        String title = titleField.getText().trim();
        String content = getInnerHTML();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写完整标题和内容");
            return;
        }

        content = HtmlSanitizer.sanitize(content);

        // 使用工厂模式创建帖子
        String postType = (typeCombo.getSelectedIndex() == 0) ? "text" : "image";
        model.Post post = PostFactoryMethod.createPost(postType);
        post.setTitle(title);
        post.setContent(content);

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
                post.getTitle(),
                post.getContent(),
                post.getPostType(),
                sectionId,
                attachmentName
        );

        if (success) {
            dispose();
        }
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
}