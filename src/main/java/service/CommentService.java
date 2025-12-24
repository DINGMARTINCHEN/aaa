// file name: CommentService.java
package service;

import dao.CommentDAO;
import model.Comment;
import model.User;
import util.PermissionManager;

import java.util.List;

public class CommentService {
    private CommentDAO commentDAO;

    public CommentService() {
        this.commentDAO = new CommentDAO();
    }

    // 添加评论
    public int addComment(Comment comment, User user) {
        // 检查评论权限
        if (!PermissionManager.canCommentPost(user)) {
            throw new SecurityException("您没有评论权限，请先登录");
        }

        // 设置用户ID
        comment.setUserId(user.getId());
        return commentDAO.addComment(comment);
    }

    // 获取帖子的所有评论
    public List<Comment> getCommentsByPostId(int postId) {
        return commentDAO.getCommentsByPostId(postId);
    }

    // 获取评论数量
    public int getCommentCount(int postId) {
        return commentDAO.getCommentCount(postId);
    }

    // 删除评论
    public boolean deleteComment(int commentId, User user) {
        Comment comment = commentDAO.getCommentById(commentId);
        if (comment == null) {
            throw new SecurityException("评论不存在或已被删除");
        }

        // 检查删除权限：
        // 1. 管理员可以删除所有评论
        // 2. 版主可以删除自己板块内的评论
        // 3. 用户只能删除自己的评论
        boolean canDelete = false;
        String role = user.getRole();

        if ("admin".equals(role)) {
            canDelete = true;
        } else if ("moderator".equals(role)) {
            // 需要检查版主是否管理该帖子所在的版块
            // 这里需要PostService来获取帖子信息，暂时简化处理
            // 版主可以删除自己板块内的评论
            canDelete = true;
        } else if ("user".equals(role)) {
            // 用户只能删除自己的评论
            canDelete = comment.getUserId() == user.getId();
        }

        if (!canDelete) {
            throw new SecurityException("您没有删除该评论的权限");
        }

        return commentDAO.deleteComment(commentId);
    }

    // 获取评论
    public Comment getCommentById(int commentId) {
        return commentDAO.getCommentById(commentId);
    }
}