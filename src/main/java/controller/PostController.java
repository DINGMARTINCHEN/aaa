package controller;

import model.Post;
import model.Section;
import model.User;
import pattern.command.DeletePostCommand;
import pattern.command.EditPostCommand;
import pattern.command.PostInvoker;
import pattern.decorator.BasicPost;
import pattern.decorator.PostComponent;
import pattern.decorator.TopPostDecorator;
import pattern.observer.PostLikeSubject;
import service.CommentService;
import service.PostService;
import service.SectionService;
import service.UserService;
import util.PermissionManager;
import view.MainFrame;
import view.NewPostFrame;
import view.PostDetailFrame;
import view.ProfileEditFrame;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class PostController {
    private MainFrame mainFrame;
    private PostService postService;
    private SectionService sectionService;
    private UserService userService;
    private CommentService commentService;
    private User currentUser;
    private List<Post> currentPostList;
    private final PostLikeSubject postLikeSubject = new PostLikeSubject();
    private PostInvoker postInvoker;

    public PostController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.postService = new PostService();
        this.sectionService = new SectionService();
        this.userService = new UserService();
        this.commentService = new CommentService();
        this.currentUser = mainFrame.getCurrentUser();
        this.currentPostList = new ArrayList<>();
        this.postInvoker = new PostInvoker();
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
    public boolean createPost(String title, String content, String postType, int sectionId, String attachment) {
        try {
            // 检查发帖权限
            if (!PermissionManager.canCreatePost(currentUser)) {
                throw new SecurityException("您没有发帖权限，请先登录");
            }

            Post post = new Post();
            post.setTitle(title);
            post.setContent(content);
            post.setPostType(postType);
            post.setUserId(currentUser.getId());
            post.setSectionId(sectionId);
            post.setAttachment(attachment);

            int postId = postService.createPost(post, currentUser);
            if (postId > 0) {
                JOptionPane.showMessageDialog(mainFrame, "帖子发布成功！");
                loadPosts(); // 刷新列表
                return true;
            } else {
                JOptionPane.showMessageDialog(mainFrame, "帖子发布失败");
                return false;
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "发布帖子失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 使用工厂模式创建帖子
    public boolean createPostWithFactory(String title, String content, String postType, int sectionId, String attachment) {
        try {
            // 检查发帖权限
            if (!PermissionManager.canCreatePost(currentUser)) {
                throw new SecurityException("您没有发帖权限，请先登录");
            }

            int postId = postService.createPostWithFactory(title, content, postType, currentUser.getId(), sectionId, attachment, currentUser);
            if (postId > 0) {
                JOptionPane.showMessageDialog(mainFrame, "帖子发布成功！");
                loadPosts(); // 刷新列表
                return true;
            } else {
                JOptionPane.showMessageDialog(mainFrame, "帖子发布失败");
                return false;
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "发布帖子失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 更新帖子
    public boolean updatePost(Post post) {
        try {
            boolean success = postService.updatePost(post, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "帖子更新成功！");
                loadPosts(); // 刷新列表
            } else {
                JOptionPane.showMessageDialog(mainFrame, "帖子更新失败");
            }
            return success;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "更新帖子失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 使用命令模式删除帖子
    public boolean deletePost(int postId) {
        try {
            Post post = postService.getPostById(postId, currentUser);
            if (post == null) {
                JOptionPane.showMessageDialog(mainFrame, "帖子不存在");
                return false;
            }

            // 检查删除权限
            if (!PermissionManager.canDeletePost(currentUser, post.getUserId(), post.getSectionId())) {
                JOptionPane.showMessageDialog(mainFrame, "您没有删除该帖子的权限");
                return false;
            }

            // 创建删除命令
            DeletePostCommand deleteCommand = new DeletePostCommand(post, postService);
            
            // 执行命令
            boolean success = postInvoker.executeCommand(deleteCommand);
            
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "删除成功");
                loadPosts(); // 刷新列表
                return true;
            } else {
                JOptionPane.showMessageDialog(mainFrame, "删除失败");
                return false;
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "删除失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 使用命令模式编辑帖子
    public boolean editPost(Post post, String newTitle, String newContent) {
        try {
            // 检查编辑权限
            if (!PermissionManager.canEditPost(currentUser, post.getUserId(), post.getSectionId())) {
                JOptionPane.showMessageDialog(mainFrame, "您没有编辑该帖子的权限");
                return false;
            }

            // 创建编辑命令
            EditPostCommand editCommand = new EditPostCommand(post, newTitle, newContent, postService);
            
            // 执行命令
            boolean success = postInvoker.executeCommand(editCommand);
            
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "编辑成功");
                loadPosts(); // 刷新列表
                return true;
            } else {
                JOptionPane.showMessageDialog(mainFrame, "编辑失败");
                return false;
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "编辑失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // 撤销上一个命令
    public void undoLastCommand() {
        boolean success = postInvoker.undoLastCommand();
        if (success) {
            JOptionPane.showMessageDialog(mainFrame, "已撤销上一个操作");
            loadPosts(); // 刷新列表
        } else {
            JOptionPane.showMessageDialog(mainFrame, "无法撤销操作");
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

    // 点赞帖子
    public boolean likePost(int postId) {
        try {
            boolean success = postService.likePost(postId, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "点赞成功！");
                loadPosts(); // 刷新列表
                
                // 使用观察者模式通知点赞事件
                postLikeSubject.incrementLikes();
                
                return true;
            } else {
                JOptionPane.showMessageDialog(mainFrame, "点赞失败");
                return false;
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(mainFrame, e.getMessage());
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "点赞失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String getPostTitleById(int postId) {
        for (Post post : currentPostList) {
            if (post.getId() == postId) {
                return post.getTitle();
            }
        }
        return "未知帖子";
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
    
    public PostInvoker getPostInvoker() {
        return postInvoker;
    }
}