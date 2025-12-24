// file name: SectionService.java (简化版)
package service;

import dao.SectionDAO;
import model.Section;

import java.util.List;

public class SectionService {
    private SectionDAO sectionDAO;

    public SectionService() {
        this.sectionDAO = new SectionDAO();
    }

    // 获取所有版块 - 所有登录用户都可以看到所有版块
    public List<Section> getAllSections() {
        return sectionDAO.getAllSections();
    }

    // 根据用户权限获取版块 - 所有登录用户都可以看到所有版块
    public List<Section> getSectionsByUserAccess(int userId, String userRole) {
        // 所有登录用户都可以看到所有版块
        return sectionDAO.getAllSections();
    }

    // 根据ID获取版块
    public Section getSectionById(int id) {
        return sectionDAO.getSectionById(id);
    }

    // 获取版块的版主ID
    public int getSectionModeratorId(int sectionId) {
        return sectionDAO.getSectionModeratorId(sectionId);
    }

    // 检查用户是否在某个版块有发帖权限 - 所有登录用户都可以在任意版块发帖
    public boolean hasPostPermission(int userId, String userRole, int sectionId) {
        return userId > 0; // 只要登录就可以发帖
    }

    // 检查用户是否是版主
    public boolean isUserModerator(int userId, int sectionId) {
        int moderatorId = getSectionModeratorId(sectionId);
        return moderatorId == userId;
    }
}