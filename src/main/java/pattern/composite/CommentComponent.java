package pattern.composite;

import model.Comment;

public interface CommentComponent {
    void add(CommentComponent component);
    void remove(CommentComponent component);
    CommentComponent getChild(int index);
    Comment getComment();
    void display(int depth);
}