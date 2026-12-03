package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// encapsulates training program details and maintains encapsulation of curriculum skills
public class Program {
    private final int id;
    private final String name;
    private final String programType; // e.g. "3-Year Diploma (DAE)" vs "Short Technical Course"
    private final int durationMonths;
    private final String description;
    private final List<Skill> skills;

    public Program(int id, String name, String programType, int durationMonths, String description) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Program name cannot be null").trim();
        this.programType = (programType == null || programType.isBlank()) ? "3-Year Diploma (DAE)" : programType.trim();
        this.durationMonths = durationMonths > 0 ? durationMonths : 36;
        this.description = description != null ? description.trim() : "";
        this.skills = new ArrayList<>();
    }

    public Program(int id, String name, String programType, int durationMonths, String description, List<Skill> skills) {
        this(id, name, programType, durationMonths, description);
        if (skills != null) {
            this.skills.addAll(skills);
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getProgramType() {
        return programType;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public String getDescription() {
        return description;
    }

    // returns an unmodifiable view to protect internal state
    public List<Skill> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public void setSkills(List<Skill> newSkills) {
        this.skills.clear();
        if (newSkills != null) {
            this.skills.addAll(newSkills);
        }
    }

    public boolean isLongDuration() {
        return durationMonths >= 24 || programType.toLowerCase().contains("dae") || programType.toLowerCase().contains("diploma");
    }

    @Override
    public String toString() {
        return name + " (" + programType + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Program program)) return false;
        return id == program.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
