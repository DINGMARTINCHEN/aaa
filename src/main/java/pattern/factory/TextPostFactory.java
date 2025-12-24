package pattern.factory;

import model.Post;

public class TextPostFactory implements PostFactory {
    @Override
    public Post createPost() {
        Post post = new Post();
        post.setPostType("text");
        return post;
    }
}
