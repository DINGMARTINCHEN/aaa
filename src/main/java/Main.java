import view.LoginFrame;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }

    public static class HtmlGuiDemo {
        public static void main(String[] args) {
            JFrame frame = new JFrame("富文本测试");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);

            // 1. 创建支持 HTML 的组件
            JEditorPane editorPane = new JEditorPane();
            editorPane.setContentType("text/html");
            // 2. 填入你的富文本内容（简化版，可替换成截图里的字符串）
            String htmlContent = "<html>" +
                    "<body>" +
                    "<b>wq</b><br/>" +
                    "<<i>asd</</i><br/>" +
                    "<u>s</u><br/>" +
                    "<span style='background-color:#ff0099;color:#ff0000;'>s</span><br/>" +
                    "<span style='background-color:#cc00cc;'>s</span><br/>" +
                    "<span style='color:#999999;'>wewew</span>" +
                    "</body>" +
                    "</html>";
            editorPane.setText(htmlContent);

            // 3. 加入滚动条（内容多时长条）
            JScrollPane scrollPane = new JScrollPane(editorPane);
            frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

            frame.setVisible(true);
        }
    }
}