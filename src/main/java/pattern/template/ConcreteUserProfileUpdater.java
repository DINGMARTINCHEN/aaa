package pattern.template;

import model.User;
import service.UserService;

public class ConcreteUserProfileUpdater extends UserProfileTemplate {
    private UserService userService;

    public ConcreteUserProfileUpdater() {
        this.userService = new UserService();
    }

    @Override
    protected boolean doUpdate(User user) {
        // 执行实际的数据库更新操作
        return userService.updateUser(user);
    }

    @Override
    protected void afterUpdate(User user, boolean success, String oldNickname, String oldPassword) {
        super.afterUpdate(user, success, oldNickname, oldPassword);
        if (success) {
            System.out.println("用户 " + user.getUsername() + " 的资料已成功更新");
        } else {
            System.out.println("用户 " + user.getUsername() + " 的资料更新失败");
        }
    }
}