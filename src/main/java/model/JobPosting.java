package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// represents an industry job posting with its extracted skills
public class JobPosting {
    private final int id;
    private final String title;
    private final String description;
    private final List<String> extractedSkills;
    private final String createdAt;

    public JobPosting(int id, String title, String description, List<String> extractedSkills, String createdAt) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "Job title cannot be null").trim();
        this.description = Objects.requireNonNull(description, "Job description cannot be null").trim();
        this.extractedSkills = new ArrayList<>();
        if (extractedSkills != null) {
            this.extractedSkills.addAll(extractedSkills);
        }
        this.createdAt = (createdAt == null || createdAt.isBlank())
                ? LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                : createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    // unmodifiable list encapsulates extracted skills collection
    public List<String> getExtractedSkills() {
        return Collections.unmodifiableList(extractedSkills);
    }

    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return title;
    }
}
