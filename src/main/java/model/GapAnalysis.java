package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// immutable domain object representing complete outcome of a skill gap comparison
public class GapAnalysis {
    private final Program program;
    private final String jobTitle;
    private final String jobDescription;
    private final List<String> demandedSkills;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;
    private final Recommendation recommendation;
    private final double coveragePercentage;
    private final String timestamp;

    public GapAnalysis(Program program,
                       String jobTitle,
                       String jobDescription,
                       List<String> demandedSkills,
                       List<String> matchedSkills,
                       List<String> missingSkills,
                       Recommendation recommendation) {
        this.program = program;
        this.jobTitle = (jobTitle != null && !jobTitle.isBlank()) ? jobTitle : "General Job Opening";
        this.jobDescription = jobDescription != null ? jobDescription : "";
        this.demandedSkills = demandedSkills != null ? new ArrayList<>(demandedSkills) : new ArrayList<>();
        this.matchedSkills = matchedSkills != null ? new ArrayList<>(matchedSkills) : new ArrayList<>();
        this.missingSkills = missingSkills != null ? new ArrayList<>(missingSkills) : new ArrayList<>();
        this.recommendation = recommendation;

        if (this.demandedSkills.isEmpty()) {
            this.coveragePercentage = 100.0;
        } else {
            this.coveragePercentage = ((double) this.matchedSkills.size() / this.demandedSkills.size()) * 100.0;
        }

        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public Program getProgram() {
        return program;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    // exposes unmodifiable collections to protect state integrity
    public List<String> getDemandedSkills() {
        return Collections.unmodifiableList(demandedSkills);
    }

    public List<String> getMatchedSkills() {
        return Collections.unmodifiableList(matchedSkills);
    }

    public List<String> getMissingSkills() {
        return Collections.unmodifiableList(missingSkills);
    }

    public Recommendation getRecommendation() {
        return recommendation;
    }

    public double getCoveragePercentage() {
        return coveragePercentage;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
