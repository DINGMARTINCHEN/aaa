package pattern.command;

import model.Post;
import service.PostService;

public class EditPostCommand implements Command {
    private Post post;
    private String oldContent;
    private String newContent;
    private String oldTitle;
    private String newTitle;
    private PostService postService;
    private boolean executed = false;

    public EditPostCommand(Post post, String newTitle, String newContent, PostService postService) {
        this.post = post;
        this.oldTitle = post.getTitle();
        this.oldContent = post.getContent();
        this.newTitle = newTitle;
        this.newContent = newContent;
        this.postService = postService;
    }

    @Override
    public boolean execute() {
        if (!executed) {
            // 临时更新帖子内容
            post.setTitle(newTitle);
            post.setContent(newContent);
            
            // 执行数据库更新
            boolean result = postService.updatePostDirectly(post);
            if (result) {
                executed = true;
            } else {
                // 如果数据库更新失败，回滚内容
                post.setTitle(oldTitle);
                post.setContent(oldContent);
            }
            return result;
        }
        return false;
    }

    @Override
    public boolean undo() {
        if (executed) {
            // 恢复原内容
            post.setTitle(oldTitle);
            post.setContent(oldContent);
            
            // 执行数据库更新
            boolean result = postService.updatePostDirectly(post);
            if (result) {
                executed = false;
            } else {
                // 如果数据库更新失败，恢复新内容
                post.setTitle(newTitle);
                post.setContent(newContent);
            }
            return result;
        }
        return false;
    }

    public boolean isExecuted() {
        return executed;
    }
}