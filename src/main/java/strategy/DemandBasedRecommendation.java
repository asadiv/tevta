package strategy;

import model.Program;
import model.Recommendation;

import java.util.List;

// generates recommendations based directly on quantitative skill coverage proportions
public class DemandBasedRecommendation implements RecommendationStrategy {

    @Override
    public Recommendation recommend(Program program, List<String> demandedSkills, List<String> matchedSkills, List<String> missingSkills) {
        if (demandedSkills == null || demandedSkills.isEmpty()) {
            return new Recommendation(
                    Recommendation.Type.MAINTAIN_CURRICULUM,
                    "No Industry Demands Specified",
                    "No demanded skills were extracted from the job description.",
                    "Review job posting details or refine skill extraction criteria.",
                    getStrategyName()
            );
        }

        double coverage = ((double) matchedSkills.size() / demandedSkills.size()) * 100.0;
        String progName = program != null ? program.getName() : "Selected Program";

        if (coverage < 50.0) {
            // low coverage: urgent expansion recommended
            String rationale = String.format("Current curriculum covers only %.1f%% (%d of %d) of industry-demanded skills. " +
                            "Significant vocational skill gaps exist that may impair graduate employability.",
                    coverage, matchedSkills.size(), demandedSkills.size());

            String action = "Expand curriculum: Strongly recommend formally introducing the missing competencies into " + progName +
                    ": [" + String.join(", ", missingSkills) + "]. Prioritize these topics in next revision.";

            return new Recommendation(Recommendation.Type.EXPAND_CURRICULUM, "Curriculum Expansion Recommended", rationale, action, getStrategyName());

        } else if (coverage < 85.0) {
            // partial coverage: maintain core while bridging specific missing skills
            String rationale = String.format("Curriculum provides solid baseline coverage at %.1f%% (%d of %d skills). " +
                            "Graduates possess fundamental skills but lack specialized industry competencies.",
                    coverage, matchedSkills.size(), demandedSkills.size());

            String action = "Maintain core curriculum while introducing targeted enrichment modules or elective workshops for: [" +
                    String.join(", ", missingSkills) + "].";

            return new Recommendation(Recommendation.Type.MAINTAIN_CURRICULUM, "Targeted Module Enhancement Recommended", rationale, action, getStrategyName());

        } else {
            // high/complete coverage: maintain program
            String rationale = String.format("Curriculum aligns exceptionally well with industry requirements at %.1f%% coverage (%d of %d skills).",
                    coverage, matchedSkills.size(), demandedSkills.size());

            String action = "Maintain current curriculum profile. Continue routine industry alignment checks and consider advanced elective seminars.";

            return new Recommendation(Recommendation.Type.MAINTAIN_CURRICULUM, "Curriculum Fully Aligned with Industry", rationale, action, getStrategyName());
        }
    }

    @Override
    public String getStrategyName() {
        return "Demand-Based Recommendation";
    }

    @Override
    public String getDescription() {
        return "Evaluates quantitative coverage ratio: <50% triggers expansion, 50-84% targeted enhancement, >=85% maintain curriculum.";
    }
}
