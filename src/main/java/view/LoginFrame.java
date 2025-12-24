// LoginFrame.java (已支持角色选择)
package view;

import controller.LoginController;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JButton loginButton;
    private JButton registerButton;

    public LoginFrame() {
        setTitle("校园论坛系统 - 登录");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(215, 215, 225)); // 浅蓝背景
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel userLabel = new JLabel("用户名:");
        userLabel.setFont(new Font("微软雅黑", Font.BOLD, 16)); // 加粗
        userLabel.setForeground(Color.BLACK); // 明确黑色
        panel.add(userLabel, gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel pwdLabel = new JLabel("密码:");
        pwdLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        pwdLabel.setForeground(Color.BLACK);
        panel.add(pwdLabel, gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        panel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel roleLabel = new JLabel("角色:");
        roleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        roleLabel.setForeground(Color.BLACK);
        panel.add(roleLabel, gbc);
        gbc.gridx = 1;
        roleCombo = new JComboBox<>(new String[]{"admin", "moderator", "user"});
        roleCombo.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        panel.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        loginButton = new JButton("登录");
        loginButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        loginButton.setBackground(new Color(30, 144, 255));
        loginButton.setForeground(new Color(30, 144, 255));
        panel.add(loginButton, gbc);

        gbc.gridy = 4;
        registerButton = new JButton("注册");
        registerButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        registerButton.setBackground(new Color(30, 144, 255));
        registerButton.setForeground(new Color(30, 144, 255));
        panel.add(registerButton, gbc);

        add(panel);

        LoginController controller = new LoginController(this);

        loginButton.addActionListener(e -> controller.login());
        registerButton.addActionListener(e -> controller.toRegister());

        setVisible(true);
    }

    public String getUsername() { return usernameField.getText().trim(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public String getSelectedRole() { return (String) roleCombo.getSelectedItem(); }
}