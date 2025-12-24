// pattern/strategy/SortStrategy.java
package pattern.strategy;

import model.Post;

import java.util.List;

public interface SortStrategy {
    void sort(List<Post> posts);
}


