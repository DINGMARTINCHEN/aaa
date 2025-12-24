package pattern.factory;

import model.Post;

public class ImagePostFactory implements PostFactory {
    @Override
    public Post createPost() {
        Post post = new Post();
        post.setPostType("image");
        post.setTitle("新图片帖子");
        post.setContent("这是新创建的图片帖子内容");
        return post;
    }
}