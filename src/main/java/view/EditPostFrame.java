// EditPostFrame.java - 已移除SQL代码
package view;

import controller.PostController;
import model.Post;
import pattern.decorator.*;
import pattern.decorator.TextComponent;
import pattern.factory.PostFactoryMethod;
import util.HtmlSanitizer;

import javax.swing.*;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import java.awt.*;
import java.io.File;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class EditPostFrame extends JFrame {
    private final Post post;
    private final PostController controller;
    private JTextField titleField;
    private JEditorPane contentArea;
    private JComboBox<String> typeCombo;
    private JLabel attachmentLabel;
    private File selectedFile;
    private JComboBox<Integer> fontSizeCombo;

    public EditPostFrame(Post post, PostController controller) {
        this.post = post;
        this.controller = controller;
        setTitle("编辑帖子 - " + post.getTitle());
        setSize(800, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 增强版富文本工具栏
        JToolBar toolBar = createEnhancedToolBar();

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.add(new JLabel("标题:"));
        titleField = new JTextField(post.getTitle(), 40);
        titlePanel.add(titleField);

        // 将工具栏和标题组合到顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(toolBar, BorderLayout.NORTH);
        topPanel.add(titlePanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 内容编辑区
        contentArea = new JEditorPane();
        contentArea.setContentType("text/html");
        HTMLEditorKit kit = new HTMLEditorKit();
        contentArea.setEditorKit(kit);

        String initialContent = post.getContent();
        if (initialContent == null) initialContent = "";
        String trimmed = initialContent.trim().toLowerCase();
        if (trimmed.startsWith("<html") || trimmed.startsWith("<!doctype") || trimmed.startsWith("<body")) {
            contentArea.setText(initialContent);
        } else {
            initialContent = initialContent.replace("&lt;", "<").replace("&gt;", ">");
            contentArea.setText("<html><body>" + initialContent + "</body></html>");
        }

        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(750, 400));
        mainPanel.add(contentScroll, BorderLayout.CENTER);

        // 底部控制面板
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JToolBar createEnhancedToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(new Color(240, 240, 240));

        // 基础格式化按钮
        JButton boldBtn = createToolBarButton("粗体", "B", new Color(51, 51, 51));
        boldBtn.addActionListener(e -> applyBoldFormat());
        toolBar.add(boldBtn);

        JButton italicBtn = createToolBarButton("斜体", "I", new Color(51, 51, 51));
        italicBtn.addActionListener(e -> applyItalicFormat());
        toolBar.add(italicBtn);

        JButton underlineBtn = createToolBarButton("下划线", "U", new Color(51, 51, 51));
        underlineBtn.addActionListener(e -> applyUnderlineFormat());
        toolBar.add(underlineBtn);

        toolBar.addSeparator();

        // 颜色选择
        JButton colorBtn = createToolBarButton("文字颜色", "A", Color.RED);
        colorBtn.addActionListener(e -> chooseTextColor());
        toolBar.add(colorBtn);

        JButton bgColorBtn = createToolBarButton("背景颜色", "H", Color.YELLOW);
        bgColorBtn.addActionListener(e -> chooseBackgroundColor());
        toolBar.add(bgColorBtn);

        toolBar.addSeparator();

        // 字体大小
        toolBar.add(new JLabel("字体大小:"));
        Integer[] sizes = {10, 12, 14, 16, 18, 20, 24, 28, 32};
        fontSizeCombo = new JComboBox<>(sizes);
        fontSizeCombo.setSelectedItem(14);
        fontSizeCombo.addActionListener(e -> changeFontSize());
        toolBar.add(fontSizeCombo);

        toolBar.addSeparator();

        // 列表和链接
        JButton ulBtn = createToolBarButton("无序列表", "•", new Color(51, 51, 51));
        ulBtn.addActionListener(e -> insertHTML("<ul><li>", "</li></ul>"));
        toolBar.add(ulBtn);

        JButton olBtn = createToolBarButton("有序列表", "1.", new Color(51, 51, 51));
        olBtn.addActionListener(e -> insertHTML("<ol><li>", "</li></ol>"));
        toolBar.add(olBtn);

        JButton linkBtn = createToolBarButton("插入链接", "link", new Color(0, 100, 200));
        linkBtn.addActionListener(e -> insertLink());
        toolBar.add(linkBtn);

        JButton imageBtn = createToolBarButton("插入图片", "image", new Color(0, 150, 0));
        imageBtn.addActionListener(e -> insertImage());
        toolBar.add(imageBtn);

        return toolBar;
    }

    private JButton createToolBarButton(String tooltip, String text, Color color) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setBackground(Color.WHITE);
        button.setForeground(color);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(35, 30));
        button.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return button;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new GridLayout(3, 2, 15, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // 帖子类型
        bottomPanel.add(new JLabel("帖子类型:"));
        typeCombo = new JComboBox<>(new String[]{"纯文本", "带图片"});
        typeCombo.setSelectedIndex("text".equals(post.getPostType()) ? 0 : 1);
        bottomPanel.add(typeCombo);

        // 附件图片
        bottomPanel.add(new JLabel("附件图片:"));
        attachmentLabel = new JLabel(post.getAttachment() != null ? post.getAttachment() : "无");
        bottomPanel.add(attachmentLabel);

        // 操作按钮
        JButton uploadBtn = new JButton("上传图片");
        uploadBtn.setBackground(new Color(0, 128, 0));
        uploadBtn.setForeground(new Color(0, 128, 0));
        uploadBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        uploadBtn.addActionListener(e -> uploadAttachment());
        bottomPanel.add(uploadBtn);

        JButton submitBtn = new JButton("保存修改");
        submitBtn.setBackground(new Color(0, 128, 0));
        submitBtn.setForeground(new Color(0, 128, 0));
        submitBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        submitBtn.addActionListener(e -> savePost());
        bottomPanel.add(submitBtn);

        return bottomPanel;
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
            ex.printStackTrace();
        }
    }

    private void chooseTextColor() {
        Color color = JColorChooser.showDialog(this, "选择文字颜色", Color.BLACK);
        if (color != null) {
            String colorHex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
            insertHTML("<span style='color:" + colorHex + "'>", "</span>");
        }
    }

    private void chooseBackgroundColor() {
        Color color = JColorChooser.showDialog(this, "选择背景颜色", Color.WHITE);
        if (color != null) {
            String colorHex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
            insertHTML("<span style='background-color:" + colorHex + "'>", "</span>");
        }
    }

    private void changeFontSize() {
        Integer size = (Integer) fontSizeCombo.getSelectedItem();
        if (size != null) {
            insertHTML("<span style='font-size:" + size + "px'>", "</span>");
        }
    }

    private void insertLink() {
        String url = JOptionPane.showInputDialog(this, "请输入链接地址:", "http://");
        if (url != null && !url.trim().isEmpty()) {
            String linkText = JOptionPane.showInputDialog(this, "请输入链接文字:", "链接文字");
            if (linkText != null && !linkText.trim().isEmpty()) {
                insertHTML("<a href='" + url + "'>" + linkText + "</a>", "");
            }
        }
    }

    private void insertImage() {
        String imageUrl = JOptionPane.showInputDialog(this, "请输入图片地址:", "http://");
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            insertHTML("<img src='" + imageUrl + "' width='300' style='max-width:100%;'>", "");
        }
    }

    private void uploadAttachment() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "图片文件", "jpg", "jpeg", "png", "gif", "bmp"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            attachmentLabel.setText(selectedFile.getName());
        }
    }

    private void savePost() {
        String title = titleField.getText().trim();
        String content = getInnerHTML();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写完整标题和内容");
            return;
        }

        content = HtmlSanitizer.sanitize(content);

        String attachmentName = post.getAttachment();
        if (selectedFile != null) {
            try {
                Files.createDirectories(Paths.get("src/main/resources/upload"));
                attachmentName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Files.copy(selectedFile.toPath(), Paths.get("src/main/resources/upload", attachmentName),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "附件上传失败: " + ex.getMessage());
                return;
            }
        }

        // 使用工厂模式创建帖子对象
        String postType = (typeCombo.getSelectedIndex() == 0) ? "text" : "image";
        model.Post newPost = PostFactoryMethod.createPost(postType);
        
        // 更新post对象的属性
        post.setTitle(title);
        post.setContent(content);
        post.setPostType(postType);
        post.setAttachment(attachmentName);

        // 通过命令模式更新帖子
        boolean success = controller.editPost(post, title, content);
        if (success) {
            dispose();
        } else {
            // 如果更新失败，恢复原始内容
            JOptionPane.showMessageDialog(this, "编辑失败");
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

    // 使用装饰器模式应用格式
    private void applyBoldFormat() {
        String selectedText = contentArea.getSelectedText();
        if (selectedText != null) {
            TextComponent text = new BasicText(selectedText);
            TextComponent boldText = new BoldTextDecorator(text);
            contentArea.replaceSelection(boldText.getContent());
        } else {
            insertHTML("<b>", "</b>");
        }
    }

    private void applyItalicFormat() {
        String selectedText = contentArea.getSelectedText();
        if (selectedText != null) {
            TextComponent text = new BasicText(selectedText);
            TextComponent italicText = new ItalicTextDecorator(text);
            contentArea.replaceSelection(italicText.getContent());
        } else {
            insertHTML("<i>", "</i>");
        }
    }

    private void applyUnderlineFormat() {
        String selectedText = contentArea.getSelectedText();
        if (selectedText != null) {
            TextComponent text = new BasicText(selectedText);
            TextComponent underlineText = new UnderlineTextDecorator(text);
            contentArea.replaceSelection(underlineText.getContent());
        } else {
            insertHTML("<u>", "</u>");
        }
    }
}