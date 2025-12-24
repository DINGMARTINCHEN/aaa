// file name: PermissionManager.java (完整实现)
package util;

import model.User;
import service.SectionService;

public class PermissionManager {
    private static final SectionService sectionService = new SectionService();

    // ================ 所有用户都有的权限 ================

    /**
     * 检查用户是否有发布帖子的权限
     * 所有登录用户都可以在任意版块发帖
     */
    public static boolean canCreatePost(User user) {
        return user != null && user.getId() > 0;
    }

    /**
     * 检查用户是否有查看帖子的权限
     * 所有登录用户都可以查看所有帖子
     */
    public static boolean canViewPost(User user) {
        return user != null && user.getId() > 0;
    }

    /**
     * 检查用户是否可以查看某个版块的帖子
     * 所有登录用户都可以查看所有版块的帖子
     */
    public static boolean canViewSection(User user, int sectionId) {
        return user != null && user.getId() > 0;
    }

    /**
     * 检查用户是否有发帖权限（在特定版块）
     * 所有登录用户都可以在任意版块发帖
     */
    public static boolean canPostInSection(User user, int sectionId) {
        return user != null && user.getId() > 0;
    }

    /**
     * 检查用户是否有点赞帖子的权限
     * 所有登录用户都可以点赞
     */
    public static boolean canLikePost(User user) {
        return user != null && user.getId() > 0;
    }

    /**
     * 检查用户是否有搜索帖子的权限
     * 所有登录用户都可以搜索
     */
    public static boolean canSearchPost(User user) {
        return user != null && user.getId() > 0;
    }

    /**
     * 检查用户是否有评论帖子的权限
     * 所有登录用户都可以评论
     */
    public static boolean canCommentPost(User user) {
        return user != null && user.getId() > 0;
    }

    // ================ 版主和管理员额外的权限 ================

    /**
     * 检查用户是否有编辑帖子的权限
     * 版主：可以编辑自己板块内的所有帖子
     * 管理员：可以编辑所有帖子
     * 用户：不能编辑
     */
    public static boolean canEditPost(User user, int postUserId, int sectionId) {
        if (user == null) return false;

        switch (user.getRole()) {
            case "admin":
                return true; // 管理员可以编辑所有帖子
            case "moderator":
                // 版主可以编辑自己管理的版块内的所有帖子
                int moderatorId = sectionService.getSectionModeratorId(sectionId);
                return moderatorId == user.getId();
            case "user":
                return false; // 用户不能编辑
            default:
                return false;
        }
    }

    /**
     * 检查用户是否有删除帖子的权限
     * 版主：可以删除自己板块内的所有帖子
     * 管理员：可以删除所有帖子
     * 用户：不能删除
     */
    public static boolean canDeletePost(User user, int postUserId, int sectionId) {
        // 删除权限与编辑权限相同
        return canEditPost(user, postUserId, sectionId);
    }

    /**
     * 检查用户是否有置顶帖子的权限
     * 版主：可以置顶自己板块内的帖子
     * 管理员：可以置顶所有帖子
     * 用户：不能置顶
     */
    public static boolean canTopPost(User user, int sectionId) {
        if (user == null) return false;

        switch (user.getRole()) {
            case "admin":
                return true; // 管理员可以置顶所有帖子
            case "moderator":
                // 版主可以置顶自己管理的版块内的帖子
                int moderatorId = sectionService.getSectionModeratorId(sectionId);
                return moderatorId == user.getId();
            case "user":
                return false; // 用户不能置顶
            default:
                return false;
        }
    }

    /**
     * 检查用户是否可以管理某个版块
     */
    public static boolean canManageSection(User user, int sectionId) {
        if (user == null) return false;

        switch (user.getRole()) {
            case "admin":
                return true; // 管理员可以管理所有版块
            case "moderator":
                // 版主只能管理自己负责的版块
                int moderatorId = sectionService.getSectionModeratorId(sectionId);
                return moderatorId == user.getId();
            default:
                return false;
        }
    }
}