package controller;

import model.User;
import service.UserService;
import view.LoginFrame;
import view.MainFrame;
import view.RegisterFrame;

import javax.swing.*;

public class LoginController {
    private LoginFrame view;
    private UserService userService;

    public LoginController(LoginFrame view) {
        this.view = view;
        this.userService = new UserService();
    }

    public void login() {
        String username = view.getUsername();
        String password = view.getPassword();
        String selectedRole = view.getSelectedRole();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(view, "请填写完整信息");
            return;
        }

        User user = userService.login(username, password, selectedRole);
        if (user != null) {
            view.dispose();
            new MainFrame(user);
        } else {
            JOptionPane.showMessageDialog(view, "用户名、密码或角色错误");
        }
    }

    public void toRegister() {
        new RegisterFrame();
    }
}