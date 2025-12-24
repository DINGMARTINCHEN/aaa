// file name: PostService.java (完整修改版)
package service;

import dao.PostDAO;
import dao.SectionDAO;
import dao.UserDAO;
import model.Post;
import model.User;
import pattern.factory.PostFactoryMethod;
import pattern.strategy.HotSortStrategy;
import pattern.strategy.SortStrategy;
import pattern.strategy.TimeSortStrategy;
import util.PermissionManager;

import java.util.ArrayList;
import java.util.List;

public class PostService {
    private PostDAO postDAO;
    private SectionDAO sectionDAO;
    private UserDAO userDAO;

    public PostService() {
        this.postDAO = new PostDAO();
        this.sectionDAO = new SectionDAO();
        this.userDAO = new UserDAO();
    }

    // 创建帖子 - 所有登录用户都可以发帖
    public int createPost(Post post, User user) {
        // 检查发帖权限
        if (!PermissionManager.canCreatePost(user)) {
            throw new SecurityException("您没有发帖权限，请先登录");
        }

        // 所有登录用户都可以在任意版块发帖，不需要额外检查
        return postDAO.createPost(post);
    }

    // 使用工厂模式创建帖子
    public int createPostWithFactory(String title, String content, String postType, int userId, int sectionId, String attachment, User user) {
        // 检查发帖权限
        if (!PermissionManager.canCreatePost(user)) {
            throw new SecurityException("您没有发帖权限，请先登录");
        }

        // 使用工厂模式创建帖子
        Post post = PostFactoryMethod.createPost(postType);
        post.setTitle(title);
        post.setContent(content);
        post.setUserId(userId);
        post.setSectionId(sectionId);
        post.setAttachment(attachment);

        return postDAO.createPost(post);
    }

    // 获取帖子列表 - 所有登录用户都可以查看所有帖子
    public List<Post> getPosts(String searchKeyword, Integer sectionId, String sortType, User currentUser) {
        // 检查搜索权限
        if (!PermissionManager.canSearchPost(currentUser)) {
            throw new SecurityException("您没有搜索帖子的权限，请先登录");
        }

        // 构建WHERE子句
        StringBuilder whereClause = new StringBuilder("WHERE 1=1 ");

        if (sectionId != null && sectionId > 0) {
            whereClause.append("AND p.section_id = ").append(sectionId).append(" ");
        }

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            whereClause.append("AND (p.title LIKE '%").append(searchKeyword).append("%' ")
                    .append("OR p.content LIKE '%").append(searchKeyword).append("%') ");
        }

        // 所有登录用户都可以看到所有帖子
        List<Post> posts = postDAO.getAllPosts(whereClause.toString());

        // 应用排序策略
        SortStrategy strategy;
        if ("按时间排序（最新在前）".equals(sortType)) {
            strategy = new TimeSortStrategy();
        } else {
            strategy = new HotSortStrategy();
        }
        strategy.sort(posts);

        return posts;
    }

    // 根据ID获取帖子 - 所有登录用户都可以查看
    public Post getPostById(int postId, User user) {
        // 检查查看权限
        if (!PermissionManager.canViewPost(user)) {
            throw new SecurityException("您没有查看帖子的权限，请先登录");
        }

        Post post = postDAO.getPostById(postId);
        if (post == null) {
            throw new SecurityException("未找到该帖子");
        }

        // 增加浏览量
        postDAO.incrementViews(postId);
        post.setViews(post.getViews() + 1);
        return post;
    }

    // 更新帖子 - 只有版主和管理员可以编辑
    public boolean updatePost(Post post, User user) {
        // 检查编辑权限
        if (!PermissionManager.canEditPost(user, post.getUserId(), post.getSectionId())) {
            throw new SecurityException("您没有编辑该帖子的权限");
        }

        return postDAO.updatePost(post);
    }

    // 直接更新帖子 - 用于命令模式，绕过权限检查（调用方需要自己处理权限）
    public boolean updatePostDirectly(Post post) {
        return postDAO.updatePost(post);
    }

    // 删除帖子 - 只有版主和管理员可以删除
    public boolean deletePost(int postId, User user) {
        Post post = postDAO.getPostById(postId);
        if (post == null) return false;

        // 检查删除权限
        if (!PermissionManager.canDeletePost(user, post.getUserId(), post.getSectionId())) {
            throw new SecurityException("您没有删除该帖子的权限");
        }

        return postDAO.deletePost(postId);
    }

    // 直接删除帖子 - 用于命令模式，绕过权限检查（调用方需要自己处理权限）
    public boolean deletePostDirectly(int postId) {
        return postDAO.deletePost(postId);
    }

    // 点赞帖子 - 所有登录用户都可以点赞
    public boolean likePost(int postId, User user) {
        // 检查点赞权限
        if (!PermissionManager.canLikePost(user)) {
            throw new SecurityException("您没有点赞帖子的权限，请先登录");
        }

        Post post = postDAO.getPostById(postId);
        if (post == null) return false;

        // 检查是否可以查看该帖子
        if (!PermissionManager.canViewPost(user)) {
            throw new SecurityException("您没有查看该帖子的权限");
        }

        return postDAO.incrementLikes(postId);
    }

    // 切换置顶状态 - 只有版主和管理员可以置顶
    public boolean toggleTopStatus(int postId, boolean isTop, User user) {
        Post post = postDAO.getPostById(postId);
        if (post == null) return false;

        // 检查置顶权限
        if (!PermissionManager.canTopPost(user, post.getSectionId())) {
            throw new SecurityException("您没有置顶该帖子的权限");
        }

        return postDAO.toggleTopStatus(postId, isTop);
    }
}