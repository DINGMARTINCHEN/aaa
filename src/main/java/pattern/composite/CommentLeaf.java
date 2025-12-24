package pattern.composite;

import model.Comment;

public class CommentLeaf implements CommentComponent {
    private Comment comment;

    public CommentLeaf(Comment comment) {
        this.comment = comment;
    }

    @Override
    public void add(CommentComponent component) {
        // 叶子节点不支持添加子节点
    }

    @Override
    public void remove(CommentComponent component) {
        // 叶子节点不支持移除子节点
    }

    @Override
    public CommentComponent getChild(int index) {
        return null;
    }

    @Override
    public Comment getComment() {
        return comment;
    }

    @Override
    public void display(int depth) {
        for (int i = 0; i < depth; i++) {
            System.out.print("  ");
        }
        System.out.println(comment.getContent() + " (@" + comment.getNickname() + ")");
    }
}