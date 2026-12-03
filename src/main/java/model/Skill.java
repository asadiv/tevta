package model;

import java.util.Objects;

// represents an individual skill taught in a training program curriculum
public class Skill {
    private final int id;
    private final int programId;
    private final String name;
    private final String category;
    private final String description;

    public Skill(int id, int programId, String name, String category, String description) {
        this.id = id;
        this.programId = programId;
        this.name = Objects.requireNonNull(name, "Skill name cannot be null").trim();
        this.category = (category == null || category.isBlank()) ? "Core Technical" : category.trim();
        this.description = description != null ? description.trim() : "";
    }

    public int getId() {
        return id;
    }

    public int getProgramId() {
        return programId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill skill)) return false;
        return id == skill.id || (programId == skill.programId && name.equalsIgnoreCase(skill.name));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, programId, name.toLowerCase());
    }
}
