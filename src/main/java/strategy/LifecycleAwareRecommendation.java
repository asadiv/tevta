package strategy;

import model.Program;
import model.Recommendation;

import java.util.List;

// considers program duration and regulatory lifecycle when formulating curriculum advice
public class LifecycleAwareRecommendation implements RecommendationStrategy {

    @Override
    public Recommendation recommend(Program program, List<String> demandedSkills, List<String> matchedSkills, List<String> missingSkills) {
        if (demandedSkills == null || demandedSkills.isEmpty()) {
            return new Recommendation(
                    Recommendation.Type.MAINTAIN_CURRICULUM,
                    "No Industry Demands Specified",
                    "No demanded skills were detected in the industry description.",
                    "Verify job description text and extraction settings.",
                    getStrategyName()
            );
        }

        double coverage = ((double) matchedSkills.size() / demandedSkills.size()) * 100.0;
        boolean isLongDuration = (program != null && program.isLongDuration());
        String progName = (program != null) ? program.getName() : "Program";
        String progType = (program != null) ? program.getProgramType() : "Standard";

        if (missingSkills.isEmpty()) {
            return new Recommendation(
                    Recommendation.Type.MAINTAIN_CURRICULUM,
                    "Curriculum Fully Aligned with Market",
                    String.format("%s meets 100%% of demanded market skills. No modifications needed for this cycle.", progName),
                    "Maintain current training framework and instructional syllabus.",
                    getStrategyName()
            );
        }

        if (isLongDuration) {
            // 3-year DAE diploma: long regulatory and accreditation lifecycle
            String rationale = String.format("%s is a multi-year diploma program (%s, duration %d months) under board accreditation (PBTE/TEVTA). " +
                            "Major curriculum overhauls require statutory board approvals and affect multiple student cohorts over years. " +
                            "Market coverage is currently %.1f%% with missing competencies: [%s].",
                    progName, progType, program.getDurationMonths(), coverage, String.join(", ", missingSkills));

            String action = "Cautious review recommended: Avoid immediate structural changes to accredited core subjects. " +
                    "Instead, implement transitional solutions: 1) Short extracurricular weekend bootcamps; " +
                    "2) Final-year capstone project integration; 3) Guest lectures from industry practitioners for [" +
                    String.join(", ", missingSkills) + "]. Schedule formal syllabus revision with the board during the regular 3-year curriculum review cycle.";

            return new Recommendation(Recommendation.Type.CAUTIOUS_REVIEW, "Cautious Review (Long-Cycle Diploma Program)", rationale, action, getStrategyName());

        } else {
            // short technical certificate course (e.g. 3-6 months): rapid, agile curriculum adaptation
            String duration = (program != null) ? program.getDurationMonths() + " months" : "Short duration";
            String rationale = String.format("%s is an agile short technical course (%s, %s). " +
                            "Short courses are designed for swift adaptation to labor market shifts. " +
                            "Current coverage is %.1f%% with missing competencies: [%s].",
                    progName, progType, duration, coverage, String.join(", ", missingSkills));

            String action = "Rapid curriculum update recommended: Immediately integrate practical lab exercises and module units for [" +
                    String.join(", ", missingSkills) + "] into the next training intake batch starting next month.";

            return new Recommendation(Recommendation.Type.EXPAND_CURRICULUM, "Rapid Curriculum Update (Short-Course Agile Adaptation)", rationale, action, getStrategyName());
        }
    }

    @Override
    public String getStrategyName() {
        return "Lifecycle-Aware Recommendation";
    }

    @Override
    public String getDescription() {
        return "Adapts recommendation based on program lifecycle: multi-year diplomas (DAE) receive cautious governance-friendly suggestions, while short courses trigger agile immediate updates.";
    }
}
