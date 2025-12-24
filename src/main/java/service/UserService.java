package service;

import dao.UserDAO;
import model.User;

public class UserService {
    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public boolean register(User user) {
        // 检查用户名是否存在
        if (userDAO.isUsernameExists(user.getUsername())) {
            return false;
        }
        return userDAO.register(user);
    }

    public User login(String username, String password, String role) {
        return userDAO.login(username, password, role);
    }

    public boolean updateUser(User user) {
        return userDAO.updateUser(user);
    }

    public User getUserById(int id) {
        return userDAO.getUserById(id);
    }
}