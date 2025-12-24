package pattern.observer;

import java.util.ArrayList;
import java.util.List;

public class PostLikeSubject {
    private List<LikeObserver> observers = new ArrayList<>();
    private int likes;

    public void attach(LikeObserver observer) {
        observers.add(observer);
    }

    public void detach(LikeObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String message) {
        for (LikeObserver observer : observers) {
            observer.update(message);
        }
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public void incrementLikes() {
        this.likes++;
        notifyObservers("帖子点赞数增加到: " + likes);
    }
}