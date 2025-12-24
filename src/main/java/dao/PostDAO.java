package dao;

import model.Post;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostDAO extends BaseDAO {

    // 创建帖子
    public int createPost(Post post) {
        String sql = "INSERT INTO posts (title, content, post_type, user_id, section_id, create_time, is_top, views, likes, attachment) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), 0, 0, 0, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getPostType());
            ps.setInt(4, post.getUserId());
            ps.setInt(5, post.getSectionId());
            ps.setString(6, post.getAttachment());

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

    // 获取所有帖子
    public List<Post> getAllPosts(String whereClause) {
        List<Post> posts = new ArrayList<>();
        String sql = "SELECT p.*, u.nickname AS username, s.name AS section_name " +
                "FROM posts p " +
                "JOIN users u ON p.user_id = u.id " +
                "JOIN sections s ON p.section_id = s.id " +
                whereClause;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                posts.add(extractPostFromResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return posts;
    }

    // 根据ID获取帖子
    public Post getPostById(int postId) {
        String sql = "SELECT p.*, u.nickname AS username, s.name AS section_name " +
                "FROM posts p " +
                "JOIN users u ON p.user_id = u.id " +
                "JOIN sections s ON p.section_id = s.id " +
                "WHERE p.id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractPostFromResultSet(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 更新帖子
    public boolean updatePost(Post post) {
        String sql = "UPDATE posts SET title = ?, content = ?, post_type = ?, attachment = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getPostType());
            ps.setString(4, post.getAttachment());
            ps.setInt(5, post.getId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 删除帖子
    public boolean deletePost(int postId) {
        String sql = "DELETE FROM posts WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 更新点赞数
    public boolean incrementLikes(int postId) {
        String sql = "UPDATE posts SET likes = likes + 1 WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 更新浏览量
    public boolean incrementViews(int postId) {
        String sql = "UPDATE posts SET views = views + 1 WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 切换置顶状态
    public boolean toggleTopStatus(int postId, boolean isTop) {
        String sql = "UPDATE posts SET is_top = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isTop);
            ps.setInt(2, postId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 从ResultSet提取Post对象
    private Post extractPostFromResultSet(ResultSet rs) throws SQLException {
        Post post = new Post();
        post.setId(rs.getInt("id"));
        post.setTitle(rs.getString("title"));
        post.setContent(rs.getString("content"));
        post.setPostType(rs.getString("post_type"));
        post.setAttachment(rs.getString("attachment"));
        post.setUserId(rs.getInt("user_id"));
        post.setUsername(rs.getString("username"));
        post.setSectionId(rs.getInt("section_id"));
        post.setSectionName(rs.getString("section_name"));
        post.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        post.setTop(rs.getBoolean("is_top"));
        post.setViews(rs.getInt("views"));
        post.setLikes(rs.getInt("likes"));
        return post;
    }
}