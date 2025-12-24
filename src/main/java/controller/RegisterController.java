package controller;

import model.User;
import service.UserService;
import view.RegisterFrame;

import javax.swing.*;

public class RegisterController {
    private RegisterFrame view;
    private UserService userService;

    public RegisterController(RegisterFrame view) {
        this.view = view;
        this.userService = new UserService();
    }

    public void register() {
        String username = view.getUsername();
        String password = view.getPassword();
        String confirm = view.getConfirmPassword();
        String nickname = view.getNickname();

        if (username.isEmpty() || password.isEmpty() || nickname.isEmpty()) {
            JOptionPane.showMessageDialog(view, "请填写完整信息");
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(view, "两次密码不一致");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname(nickname);

        if (userService.register(user)) {
            JOptionPane.showMessageDialog(view, "注册成功，请登录");
            view.dispose();
        } else {
            JOptionPane.showMessageDialog(view, "用户名已存在");
        }
    }
}