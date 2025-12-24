package pattern.command;

import model.Post;

public class EditPostCommand implements Command {
    private Post post;
    private String oldContent;
    private String newContent;

    public EditPostCommand(Post post, String newContent) {
        this.post = post;
        this.oldContent = post.getContent();
        this.newContent = newContent;
    }

    @Override
    public void execute() {
        post.setContent(newContent);
        System.out.println("编辑帖子: " + post.getTitle());
        // 更新数据库
    }

    @Override
    public void undo() {
        post.setContent(oldContent);
        System.out.println("撤销编辑");
    }
}