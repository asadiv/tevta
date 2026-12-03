package observer;

// defines observer contract for listening to gap analysis completion events
public interface AnalysisObserver {
    // notified automatically when a gap analysis completes
    void onAnalysisCompleted(AnalysisEvent event);
    String getObserverName();
}
