package observer;

import java.util.ArrayList;
import java.util.List;

// subject publisher that manages observer subscriptions and broadcasts analysis events
public class AnalysisEventPublisher {
    private final List<AnalysisObserver> observers = new ArrayList<>();

    public synchronized void registerObserver(AnalysisObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public synchronized void removeObserver(AnalysisObserver observer) {
        observers.remove(observer);
    }

    // notifies registered observers when gap analysis is complete without coupling to their specific implementations
    public void publishAnalysisCompleted(AnalysisEvent event) {
        List<AnalysisObserver> snapshot;
        synchronized (this) {
            snapshot = new ArrayList<>(observers);
        }
        for (AnalysisObserver observer : snapshot) {
            try {
                observer.onAnalysisCompleted(event);
            } catch (Exception e) {
                System.err.println("Error notifying observer [" + observer.getObserverName() + "]: " + e.getMessage());
            }
        }
    }

    public synchronized List<AnalysisObserver> getObservers() {
        return new ArrayList<>(observers);
    }
}
