package factory;

import strategy.DemandBasedRecommendation;
import strategy.LifecycleAwareRecommendation;
import strategy.RecommendationStrategy;

import java.util.Arrays;
import java.util.List;

// factory method to instantiate recommendation strategies without coupling callers to concrete classes
public class RecommendationStrategyFactory {

    public static final String DEMAND_BASED = "Demand-Based Recommendation";
    public static final String LIFECYCLE_AWARE = "Lifecycle-Aware Recommendation";

    public static List<String> getAvailableStrategies() {
        return Arrays.asList(DEMAND_BASED, LIFECYCLE_AWARE);
    }

    // creates the requested recommendation algorithm instance cleanly
    public static RecommendationStrategy createStrategy(String strategyType) {
        if (strategyType == null || strategyType.isBlank()) {
            return new DemandBasedRecommendation();
        }

        return switch (strategyType.trim()) {
            case LIFECYCLE_AWARE -> new LifecycleAwareRecommendation();
            case DEMAND_BASED -> new DemandBasedRecommendation();
            default -> {
                if (strategyType.toLowerCase().contains("lifecycle")) {
                    yield new LifecycleAwareRecommendation();
                }
                yield new DemandBasedRecommendation();
            }
        };
    }
}
