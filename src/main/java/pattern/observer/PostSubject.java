package pattern.observer;

import java.util.ArrayList;
import java.util.List;

public class PostSubject {
    private List<PostObserver> observers = new ArrayList<>();

    public void registerObserver(PostObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(PostObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String message) {
        for (PostObserver observer : observers) {
            observer.update(message);
        }
    }
}


