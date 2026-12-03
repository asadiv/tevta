package repository.sqlite;

import database.DatabaseManager;
import model.Skill;
import repository.SkillRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// implements curriculum skill persistence using SQLite database
public class SqliteSkillRepository implements SkillRepository {
    private final DatabaseManager databaseManager;

    public SqliteSkillRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<Skill> findByProgramId(int programId) {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT id, program_id, name, category, description FROM skills WHERE program_id = ? ORDER BY name ASC";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding skills for program: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<Skill> findById(int id) {
        String sql = "SELECT id, program_id, name, category, description FROM skills WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding skill by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Skill save(Skill skill) {
        String sql = "INSERT INTO skills (program_id, name, category, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, skill.getProgramId());
            ps.setString(2, skill.getName());
            ps.setString(3, skill.getCategory());
            ps.setString(4, skill.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int newId = rs.getInt(1);
                    return new Skill(newId, skill.getProgramId(), skill.getName(), skill.getCategory(), skill.getDescription());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving skill: " + e.getMessage());
        }
        return skill;
    }

    @Override
    public boolean update(Skill skill) {
        String sql = "UPDATE skills SET name = ?, category = ?, description = ? WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skill.getName());
            ps.setString(2, skill.getCategory());
            ps.setString(3, skill.getDescription());
            ps.setInt(4, skill.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating skill: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM skills WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting skill: " + e.getMessage());
            return false;
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM skills";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting skills: " + e.getMessage());
        }
        return 0;
    }

    private Skill mapRow(ResultSet rs) throws SQLException {
        return new Skill(
                rs.getInt("id"),
                rs.getInt("program_id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("description")
        );
    }
}
