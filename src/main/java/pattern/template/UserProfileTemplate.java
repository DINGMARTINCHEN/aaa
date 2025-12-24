package pattern.template;

import model.User;

public abstract class UserProfileTemplate {
    // 模板方法，定义了更新用户资料的算法骨架
    public final boolean updateUserProfile(User user) {
        // 验证输入
        if (!validateInput(user)) {
            return false;
        }

        // 记录更新前的信息
        String oldNickname = user.getNickname();
        String oldPassword = user.getPassword();

        // 执行更新前的处理
        beforeUpdate(user);

        // 执行实际更新
        boolean success = doUpdate(user);

        // 更新后的处理
        afterUpdate(user, success, oldNickname, oldPassword);

        return success;
    }

    // 抽象方法，子类必须实现具体的更新逻辑
    protected abstract boolean doUpdate(User user);

    // 钩子方法，子类可以重写以提供更新前的处理
    protected void beforeUpdate(User user) {
        System.out.println("开始更新用户资料: " + user.getUsername());
    }

    // 钩子方法，子类可以重写以提供更新后的处理
    protected void afterUpdate(User user, boolean success, String oldNickname, String oldPassword) {
        if (success) {
            System.out.println("用户资料更新成功: " + user.getUsername());
        } else {
            System.out.println("用户资料更新失败: " + user.getUsername());
        }
    }

    // 具体方法，验证输入
    private boolean validateInput(User user) {
        return user != null && user.getUsername() != null && !user.getUsername().trim().isEmpty();
    }
}