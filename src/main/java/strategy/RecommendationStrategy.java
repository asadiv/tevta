package strategy;

import model.Program;
import model.Recommendation;

import java.util.List;

// defines common strategy interface for generating actionable curriculum recommendations
public interface RecommendationStrategy {
    // computes recommendations based on curriculum profile and industry gaps
    Recommendation recommend(Program program, List<String> demandedSkills, List<String> matchedSkills, List<String> missingSkills);
    String getStrategyName();
    String getDescription();
}
