// file name: PostController.java (完整修改版)
package controller;

import model.Comment;
import model.Post;
import model.Section;
import model.User;
import pattern.decorator.BasicPost;
import pattern.decorator.PostComponent;
import pattern.decorator.TopPostDecorator;
import pattern.observer.PostSubject;
import service.CommentService;
import service.PostService;
import service.SectionService;
import util.PermissionManager;
import view.MainFrame;
import view.NewPostFrame;
import view.PostDetailFrame;
import view.ProfileEditFrame;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class PostController {
    private final MainFrame mainFrame;
    private final User currentUser;
    private final PostService postService;
    private final SectionService sectionService;
    private final List<Post> currentPostList = new ArrayList<>();
    private final PostSubject postSubject = new PostSubject();

    private CommentService commentService;

    public PostController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.currentUser = mainFrame.getCurrentUser();
        this.postService = new PostService();
        this.sectionService = new SectionService();
        this.commentService = new CommentService(); // 添加这行
    }

    public boolean addComment(int postId, String content, int parentId) {
        try {
            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setContent(content);
            comment.setParentId(parentId);

            int result = commentService.addComment(comment, currentUser);
            return result > 0;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "评论失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 获取评论
    public List<Comment> getComments(int postId) {
        return commentService.getCommentsByPostId(postId);
    }

    // 删除评论
    public boolean deleteComment(int commentId) {
        try {
            return commentService.deleteComment(commentId, currentUser);
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "删除评论失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public void initSections() {
        // 所有用户都可以看到所有版块
        List<Section> sections = sectionService.getAllSections();
        mainFrame.setSections(sections);
    }

    public void loadPosts() {
        mainFrame.getTableModel().setRowCount(0);
        currentPostList.clear();

        try {
            // 获取查询条件
            String search = mainFrame.getSearchField().getText().trim();
            Integer sectionId = null;
            if (!mainFrame.isShowAllSections()) {
                Section selected = mainFrame.getSelectedSection();
                if (selected != null) {
                    sectionId = selected.getId();
                }
            }
            String sortType = mainFrame.getSortType();

            // 获取帖子列表 - 所有登录用户都可以查看所有帖子
            List<Post> posts = postService.getPosts(search, sectionId, sortType, currentUser);
            currentPostList.addAll(posts);

            // 显示帖子
            for (Post post : posts) {
                PostComponent component = new BasicPost(post);
                if (post.isTop()) {
                    component = new TopPostDecorator(component);
                }

                mainFrame.getTableModel().addRow(new Object[]{
                        post.getId(),
                        component.getDisplayTitle(),
                        post.getUsername() + " @ " + post.getSectionName(),
                        post.getAttachment() == null ? "无" : post.getAttachment(),
                        post.getCreateTime().toString().substring(0, Math.min(post.getCreateTime().toString().length(), 19)).replace("T", " "),
                        post.getViews(),
                        post.getLikes(),
                        post.isTop() ? "是" : "否",
                        commentService.getCommentCount(post.getId())
                });

            }

            // 如果没有帖子，显示提示
            if (posts.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "没有找到符合条件的帖子");
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "加载帖子失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void openNewPost() {
        // 检查发帖权限
        if (!PermissionManager.canCreatePost(currentUser)) {
            JOptionPane.showMessageDialog(mainFrame, "您没有发帖权限，请先登录");
            return;
        }
        new NewPostFrame(this);
    }

    public void openProfileEdit() {
        new ProfileEditFrame(currentUser, this);
    }

    public void viewPostDetail() {
        int postId = mainFrame.getSelectedPostId();
        if (postId == -1) {
            JOptionPane.showMessageDialog(mainFrame, "请先选择一个帖子");
            return;
        }

        try {
            Post selectedPost = postService.getPostById(postId, currentUser);
            if (selectedPost == null) {
                JOptionPane.showMessageDialog(mainFrame, "无法找到该帖子详情");
                return;
            }

            new PostDetailFrame(selectedPost, this);
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "查看帖子详情失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 发布新帖子
    public boolean createPost(String title, String content, String postType,
                              int sectionId, String attachmentName) {
        try {
            Post post = new Post();
            post.setTitle(title);
            post.setContent(content);
            post.setPostType(postType);
            post.setUserId(currentUser.getId());
            post.setSectionId(sectionId);
            post.setAttachment(attachmentName);

            int postId = postService.createPost(post, currentUser);
            if (postId > 0) {
                JOptionPane.showMessageDialog(mainFrame, "发帖成功！");
                loadPosts();
                return true;
            } else {
                JOptionPane.showMessageDialog(mainFrame, "发帖失败");
                return false;
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "发帖失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 更新帖子
    public boolean updatePost(Post post) {
        try {
            boolean success = postService.updatePost(post, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "修改成功！");
                loadPosts();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "修改失败：未找到对应的帖子");
            }
            return success;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "修改失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 点赞帖子
    public boolean likePost(int postId) {
        try {
            boolean success = postService.likePost(postId, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "点赞成功！");
                loadPosts();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "点赞失败");
            }
            return success;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "点赞失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 删除帖子
    public boolean deletePost(int postId) {
        try {
            boolean success = postService.deletePost(postId, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "删除成功");
                loadPosts();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "删除失败");
            }
            return success;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "删除失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 切换置顶状态
    public boolean toggleTopStatus(int postId, boolean isTop) {
        try {
            boolean success = postService.toggleTopStatus(postId, isTop, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame,
                        isTop ? "置顶成功" : "取消置顶成功");
                loadPosts();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "操作失败");
            }
            return success;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "操作失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 权限检查方法
    public boolean canEditPost(int postUserId, int sectionId) {
        return PermissionManager.canEditPost(currentUser, postUserId, sectionId);
    }

    public boolean canDeletePost(int postUserId, int sectionId) {
        return PermissionManager.canDeletePost(currentUser, postUserId, sectionId);
    }

    public boolean canTopPost(int sectionId) {
        return PermissionManager.canTopPost(currentUser, sectionId);
    }

    public boolean canLikePost() {
        return PermissionManager.canLikePost(currentUser);
    }

    public boolean canSearchPost() {
        return PermissionManager.canSearchPost(currentUser);
    }

    public boolean canCreatePost() {
        return PermissionManager.canCreatePost(currentUser);
    }

    public boolean canCommentPost() {
        return PermissionManager.canCommentPost(currentUser);
    }

    // Getters
    public MainFrame getMainFrame() {
        return mainFrame;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean canManageSection(int sectionId) {
        return PermissionManager.canManageSection(currentUser, sectionId);
    }
}