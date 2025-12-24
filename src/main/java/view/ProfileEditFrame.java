// ProfileEditFrame.java - 已移除SQL代码
package view;

import controller.PostController;
import model.User;
import pattern.template.ConcreteUserProfileUpdater;
import pattern.template.UserProfileTemplate;
import service.UserService;

import javax.swing.*;
import java.awt.*;

public class ProfileEditFrame extends JFrame {
    private final User user;
    private final PostController controller;
    private final UserService userService;
    private final UserProfileTemplate profileUpdater;
    private JTextField nicknameField;
    private JPasswordField oldPwdField;
    private JPasswordField newPwdField;

    public ProfileEditFrame(User user, PostController controller) {
        this.user = user;
        this.controller = controller;
        this.userService = new UserService();
        this.profileUpdater = new ConcreteUserProfileUpdater();
        setTitle("个人信息维护");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 20));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("用户名:"));
        panel.add(new JLabel(user.getUsername()));

        panel.add(new JLabel("昵称:"));
        nicknameField = new JTextField(user.getNickname());
        panel.add(nicknameField);

        panel.add(new JLabel("旧密码（修改密码时填写）:"));
        oldPwdField = new JPasswordField();
        panel.add(oldPwdField);

        panel.add(new JLabel("新密码:"));
        newPwdField = new JPasswordField();
        panel.add(newPwdField);

        JButton saveBtn = new JButton("保存修改");
        saveBtn.setBackground(new Color(0, 128, 0));
        saveBtn.setForeground(Color.WHITE);
        panel.add(new JPanel());
        panel.add(saveBtn);

        saveBtn.addActionListener(e -> saveProfile());

        add(panel);
        setVisible(true);
    }

    private void saveProfile() {
        String nickname = nicknameField.getText().trim();
        String oldPwd = new String(oldPwdField.getPassword());
        String newPwd = new String(newPwdField.getPassword());

        // 验证旧密码（如果要修改密码）
        if (!newPwd.isEmpty() && !oldPwd.equals(user.getPassword())) {
            JOptionPane.showMessageDialog(this, "旧密码错误");
            return;
        }

        // 更新用户信息
        User updatedUser = new User();
        updatedUser.setId(user.getId());
        updatedUser.setUsername(user.getUsername());
        updatedUser.setPassword(user.getPassword());
        updatedUser.setRole(user.getRole());
        updatedUser.setNickname(nickname);
        
        // 如果新密码不为空，则更新密码
        if (!newPwd.isEmpty()) {
            updatedUser.setPassword(newPwd);
        }

        // 使用模板方法模式更新用户资料
        boolean success = profileUpdater.updateUserProfile(updatedUser);
        if (success) {
            // 更新原始用户对象
            user.setNickname(nickname);
            if (!newPwd.isEmpty()) {
                user.setPassword(newPwd);
            }
            
            JOptionPane.showMessageDialog(this, "修改成功！");
            dispose();
            controller.loadPosts(); // 刷新界面显示新昵称
        } else {
            JOptionPane.showMessageDialog(this, "修改失败");
        }
    }
}