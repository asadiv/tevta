package strategy;

import java.util.List;

// defines common strategy interface for extracting technical skills from job descriptions
public interface SkillExtractionStrategy {
    // extracts skills from raw job text without exposing extraction algorithm details
    List<String> extract(String jobDescription);
    String getStrategyName();
    String getDescription();
}
