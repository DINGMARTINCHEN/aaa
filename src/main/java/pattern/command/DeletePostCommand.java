package pattern.command;

import model.Post;

public class DeletePostCommand implements Command {
    private Post post;
    private int postId;

    public DeletePostCommand(Post post) {
        this.post = post;
        this.postId = post.getId();
    }

    @Override
    public void execute() {
        System.out.println("删除帖子: " + post.getTitle());
        // 实际执行删除数据库操作
    }

    @Override
    public void undo() {
        System.out.println("撤销删除帖子 ID: " + postId);
    }
}
