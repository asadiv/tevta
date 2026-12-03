package observer;

import model.GapAnalysis;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

// observer that delivers gap analysis results to the graphical presentation layer
public class ScreenDisplayObserver implements AnalysisObserver {
    private final Consumer<GapAnalysis> displayConsumer;
    private GapAnalysis lastReceivedAnalysis;

    // accepts callback to deliver updates to UI components without tight coupling
    public ScreenDisplayObserver(Consumer<GapAnalysis> displayConsumer) {
        this.displayConsumer = displayConsumer;
    }

    @Override
    public void onAnalysisCompleted(AnalysisEvent event) {
        if (event == null || event.getGapAnalysis() == null) {
            return;
        }

        this.lastReceivedAnalysis = event.getGapAnalysis();

        // ensures UI updates occur safely on Swing Event Dispatch Thread (EDT)
        if (displayConsumer != null) {
            SwingUtilities.invokeLater(() -> displayConsumer.accept(lastReceivedAnalysis));
        }
    }

    public GapAnalysis getLastReceivedAnalysis() {
        return lastReceivedAnalysis;
    }

    @Override
    public String getObserverName() {
        return "Screen Display Observer";
    }
}
