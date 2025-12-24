package pattern.composite;

import model.Comment;

import java.util.ArrayList;
import java.util.List;

public class CommentComposite implements CommentComponent {
    private Comment comment;
    private List<CommentComponent> children;

    public CommentComposite(Comment comment) {
        this.comment = comment;
        this.children = new ArrayList<>();
    }

    @Override
    public void add(CommentComponent component) {
        children.add(component);
    }

    @Override
    public void remove(CommentComponent component) {
        children.remove(component);
    }

    @Override
    public CommentComponent getChild(int index) {
        if (index >= 0 && index < children.size()) {
            return children.get(index);
        }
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

        for (CommentComponent child : children) {
            child.display(depth + 1);
        }
    }
    
    // 提供获取子节点数量的方法
    public int getChildrenCount() {
        return children.size();
    }
    
    // 提供获取所有子节点的方法
    public List<CommentComponent> getChildren() {
        return new ArrayList<>(children);
    }
}