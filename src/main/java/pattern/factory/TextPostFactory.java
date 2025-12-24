package pattern.factory;

import model.Post;

public class TextPostFactory implements PostFactory {
    @Override
    public Post createPost() {
        Post post = new Post();
        post.setPostType("text");
        post.setTitle("新文本帖子");
        post.setContent("这是新创建的文本帖子内容");
        return post;
    }
}