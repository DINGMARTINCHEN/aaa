package pattern.command;

import model.Post;
import service.PostService;

public class DeletePostCommand implements Command {
    private Post post;
    private PostService postService;
    private boolean executed = false;

    public DeletePostCommand(Post post, PostService postService) {
        this.post = post;
        this.postService = postService;
    }

    @Override
    public boolean execute() {
        if (!executed) {
            boolean result = postService.deletePostDirectly(post.getId());
            if (result) {
                executed = true;
            }
            return result;
        }
        return false;
    }

    @Override
    public boolean undo() {
        // 暂时不支持删除操作的撤销，因为数据已从数据库中删除
        // 在实际应用中，可以实现为逻辑删除（设置is_deleted标志）
        return false;
    }

    public boolean isExecuted() {
        return executed;
    }
}