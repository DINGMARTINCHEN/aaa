package view;

import controller.RegisterController;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextField nicknameField;
    private JButton registerButton;

    public RegisterFrame() {
        setTitle("校园论坛系统 - 注册");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("用户名:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("密码:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        panel.add(new JLabel("确认密码:"));
        confirmField = new JPasswordField();
        panel.add(confirmField);

        panel.add(new JLabel("昵称:"));
        nicknameField = new JTextField();
        panel.add(nicknameField);

        registerButton = new JButton("注册");
        registerButton.setBackground(new Color(30, 144, 255));
        registerButton.setForeground(Color.WHITE);
        panel.add(new JPanel());
        panel.add(registerButton);

        add(panel);

        RegisterController controller = new RegisterController(this);

        registerButton.addActionListener(e -> controller.register());

        setVisible(true);
    }

    public String getUsername() { return usernameField.getText().trim(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public String getConfirmPassword() { return new String(confirmField.getPassword()); }
    public String getNickname() { return nicknameField.getText().trim(); }
}