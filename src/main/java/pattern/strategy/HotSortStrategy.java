package pattern.strategy;

import model.Post;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HotSortStrategy implements SortStrategy {
    @Override
    public void sort(List<Post> posts) {
        // 分离置顶和非置顶
        List<Post> topped = new ArrayList<>();
        List<Post> normal = new ArrayList<>();
        for (Post p : posts) {
            if (p.isTop()) topped.add(p);
            else normal.add(p);
        }

        // 置顶内部按时间降序
        topped.sort(Comparator.comparing(Post::getCreateTime).reversed());

        // 非置顶按点赞降序（从高到低），然后时间降序
        normal.sort(Comparator.comparingInt(Post::getLikes).reversed()
                .thenComparing(Post::getCreateTime).reversed());

        // 合并：置顶在前
        posts.clear();
        posts.addAll(topped);
        posts.addAll(normal);
    }
}