// file name: CommentDAO.java
package dao;

import model.Comment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO extends BaseDAO {

    // 添加评论
    public int addComment(Comment comment) {
        String sql = "INSERT INTO comments (post_id, user_id, content, parent_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, comment.getPostId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());
            ps.setInt(4, comment.getParentId());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // 获取帖子的所有评论（按时间排序）
    public List<Comment> getCommentsByPostId(int postId) {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT c.*, u.username, u.nickname " +
                "FROM comments c " +
                "JOIN users u ON c.user_id = u.id " +
                "WHERE c.post_id = ? AND c.is_deleted = 0 " +
                "ORDER BY c.create_time ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                comments.add(extractCommentFromResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return comments;
    }

    // 获取评论数量
    public int getCommentCount(int postId) {
        String sql = "SELECT COUNT(*) FROM comments WHERE post_id = ? AND is_deleted = 0";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 删除评论（软删除）
    public boolean deleteComment(int commentId) {
        String sql = "UPDATE comments SET is_deleted = 1 WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据ID获取评论
    public Comment getCommentById(int commentId) {
        String sql = "SELECT c.*, u.username, u.nickname " +
                "FROM comments c " +
                "JOIN users u ON c.user_id = u.id " +
                "WHERE c.id = ? AND c.is_deleted = 0";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractCommentFromResultSet(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 从ResultSet提取Comment对象
    private Comment extractCommentFromResultSet(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setId(rs.getInt("id"));
        comment.setPostId(rs.getInt("post_id"));
        comment.setUserId(rs.getInt("user_id"));
        comment.setContent(rs.getString("content"));
        comment.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        comment.setParentId(rs.getInt("parent_id"));
        comment.setDeleted(rs.getBoolean("is_deleted"));
        comment.setUsername(rs.getString("username"));
        comment.setNickname(rs.getString("nickname"));
        return comment;
    }
}