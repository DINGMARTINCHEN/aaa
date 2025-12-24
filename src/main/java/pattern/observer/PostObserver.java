package pattern.observer;

public class PostObserver {
    private String username;

    public PostObserver(String username) {
        this.username = username;
    }

    public void update(String message) {
        System.out.println(username + " 收到通知: " + message);
        // 在实际系统中可弹出窗口
    }
}
