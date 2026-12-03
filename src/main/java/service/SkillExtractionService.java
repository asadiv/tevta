package service;

import factory.ExtractionStrategyFactory;
import strategy.SkillExtractionStrategy;

import java.util.List;

// coordinates skill extraction from raw text using interchangeable extraction strategies (Strategy Pattern & DIP)
public class SkillExtractionService {
    private SkillExtractionStrategy strategy;

    public SkillExtractionService(SkillExtractionStrategy initialStrategy) {
        this.strategy = initialStrategy != null ? initialStrategy : ExtractionStrategyFactory.createStrategy(ExtractionStrategyFactory.KEYWORD);
    }

    // allows dynamic strategy switching at runtime
    public void setStrategy(SkillExtractionStrategy strategy) {
        if (strategy != null) {
            this.strategy = strategy;
        }
    }

    // switches strategy cleanly using factory identifier
    public void setStrategyByType(String strategyType) {
        this.strategy = ExtractionStrategyFactory.createStrategy(strategyType);
    }

    public SkillExtractionStrategy getStrategy() {
        return strategy;
    }

    // extracts skills without knowing internal implementation of the active strategy
    public List<String> extractSkills(String jobDescription) {
        return strategy.extract(jobDescription);
    }
}
