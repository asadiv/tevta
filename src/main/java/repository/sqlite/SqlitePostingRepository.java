package repository.sqlite;

import database.DatabaseManager;
import model.JobPosting;
import repository.PostingRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// implements job posting persistence using SQLite
public class SqlitePostingRepository implements PostingRepository {
    private final DatabaseManager databaseManager;

    public SqlitePostingRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<JobPosting> findAll() {
        List<JobPosting> list = new ArrayList<>();
        String sql = "SELECT id, title, description, extracted_skills, created_at FROM job_postings ORDER BY id DESC";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching job postings: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<JobPosting> findById(int id) {
        String sql = "SELECT id, title, description, extracted_skills, created_at FROM job_postings WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding job posting: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public JobPosting save(JobPosting posting) {
        String sql = "INSERT INTO job_postings (title, description, extracted_skills) VALUES (?, ?, ?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, posting.getTitle());
            ps.setString(2, posting.getDescription());
            ps.setString(3, String.join(", ", posting.getExtractedSkills()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int newId = rs.getInt(1);
                    return new JobPosting(newId, posting.getTitle(), posting.getDescription(),
                            posting.getExtractedSkills(), posting.getCreatedAt());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving job posting: " + e.getMessage());
        }
        return posting;
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM job_postings WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting job posting: " + e.getMessage());
            return false;
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM job_postings";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting job postings: " + e.getMessage());
        }
        return 0;
    }

    private JobPosting mapRow(ResultSet rs) throws SQLException {
        String skillsRaw = rs.getString("extracted_skills");
        List<String> skills = new ArrayList<>();
        if (skillsRaw != null && !skillsRaw.isBlank()) {
            for (String s : skillsRaw.split(",")) {
                if (!s.trim().isEmpty()) {
                    skills.add(s.trim());
                }
            }
        }
        return new JobPosting(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                skills,
                rs.getString("created_at")
        );
    }
}
