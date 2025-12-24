package dao;

import model.Section;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SectionDAO extends BaseDAO {

    // 获取所有版块
    public List<Section> getAllSections() {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT * FROM sections ORDER BY id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                sections.add(extractSectionFromResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sections;
    }

    // 根据用户权限获取版块
    public List<Section> getSectionsByUserAccess(int userId, String userRole) {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT * FROM sections";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Section section = extractSectionFromResultSet(rs);

                // 权限检查
                if ("admin".equals(userRole) ||
                        ("moderator".equals(userRole) && userId == section.getModeratorId()) ||
                        "public".equals(section.getAccessLevel())) {
                    sections.add(section);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sections;
    }

    // 获取版块的版主ID
    public int getSectionModeratorId(int sectionId) {
        String sql = "SELECT moderator_id FROM sections WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("moderator_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // 根据ID获取版块
    public Section getSectionById(int id) {
        String sql = "SELECT * FROM sections WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractSectionFromResultSet(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 从ResultSet提取Section对象
    private Section extractSectionFromResultSet(ResultSet rs) throws SQLException {
        Section section = new Section();
        section.setId(rs.getInt("id"));
        section.setName(rs.getString("name"));
        section.setDescription(rs.getString("description"));
        section.setModeratorId(rs.getInt("moderator_id"));
        section.setAccessLevel(rs.getString("access_level"));
        return section;
    }
}