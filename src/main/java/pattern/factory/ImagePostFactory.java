package pattern.factory;

import model.Post;

public class ImagePostFactory implements PostFactory {
    @Override
    public Post createPost() {
        Post post = new Post();
        post.setPostType("image");
        return post;
    }
}
