package pattern.factory;

import model.Post;

public class PostFactoryMethod {
    public static PostFactory getFactory(String postType) {
        switch (postType.toLowerCase()) {
            case "text":
                return new TextPostFactory();
            case "image":
                return new ImagePostFactory();
            default:
                throw new IllegalArgumentException("不支持的帖子类型: " + postType);
        }
    }
    
    public static Post createPost(String postType) {
        PostFactory factory = getFactory(postType);
        return factory.createPost();
    }
}