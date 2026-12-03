package service;

import factory.RecommendationStrategyFactory;
import model.Program;
import model.Recommendation;
import strategy.RecommendationStrategy;

import java.util.List;

// coordinates recommendation generation through interchangeable recommendation strategies (Strategy Pattern & DIP)
public class RecommendationService {
    private RecommendationStrategy strategy;

    public RecommendationService(RecommendationStrategy initialStrategy) {
        this.strategy = initialStrategy != null ? initialStrategy : RecommendationStrategyFactory.createStrategy(RecommendationStrategyFactory.DEMAND_BASED);
    }

    // allows swapping recommendation algorithms at runtime
    public void setStrategy(RecommendationStrategy strategy) {
        if (strategy != null) {
            this.strategy = strategy;
        }
    }

    public void setStrategyByType(String strategyType) {
        this.strategy = RecommendationStrategyFactory.createStrategy(strategyType);
    }

    public RecommendationStrategy getStrategy() {
        return strategy;
    }

    // delegates recommendation generation to active strategy
    public Recommendation generateRecommendation(Program program, List<String> demandedSkills, List<String> matchedSkills, List<String> missingSkills) {
        return strategy.recommend(program, demandedSkills, matchedSkills, missingSkills);
    }
}
