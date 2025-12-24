package pattern.decorator;

import model.Post;

public class BasicPost implements PostComponent {
    private Post post;

    public BasicPost(Post post) {
        this.post = post;
    }

    @Override
    public String getDisplayTitle() {
        return post.getTitle();
    }
}
