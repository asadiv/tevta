package observer;

import model.GapAnalysis;

// encapsulates analysis completion data broadcast to all registered observers
public class AnalysisEvent {
    private final GapAnalysis gapAnalysis;
    private final long timestampMillis;

    public AnalysisEvent(GapAnalysis gapAnalysis) {
        this.gapAnalysis = gapAnalysis;
        this.timestampMillis = System.currentTimeMillis();
    }

    public GapAnalysis getGapAnalysis() {
        return gapAnalysis;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }
}
