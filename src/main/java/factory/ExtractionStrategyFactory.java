package factory;

import strategy.AliasExtractionStrategy;
import strategy.KeywordExtractionStrategy;
import strategy.SkillExtractionStrategy;

import java.util.Arrays;
import java.util.List;

// factory method to instantiate skill extraction strategies without coupling callers to concrete classes
public class ExtractionStrategyFactory {

    public static final String KEYWORD = "Keyword-Based Extraction";
    public static final String ALIAS = "Alias-Based Extraction";

    public static List<String> getAvailableStrategies() {
        return Arrays.asList(KEYWORD, ALIAS);
    }

    // selects an extraction strategy without coupling the service to its implementation
    public static SkillExtractionStrategy createStrategy(String strategyType) {
        if (strategyType == null || strategyType.isBlank()) {
            return new KeywordExtractionStrategy();
        }

        return switch (strategyType.trim()) {
            case ALIAS -> new AliasExtractionStrategy();
            case KEYWORD -> new KeywordExtractionStrategy();
            default -> {
                if (strategyType.toLowerCase().contains("alias")) {
                    yield new AliasExtractionStrategy();
                }
                yield new KeywordExtractionStrategy();
            }
        };
    }
}
