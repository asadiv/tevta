package repository.sqlite;

import database.DatabaseManager;
import model.Program;
import repository.ProgramRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// implements program persistence using SQLite database through JDBC
public class SqliteProgramRepository implements ProgramRepository {
    private final DatabaseManager databaseManager;

    // receives database connection manager via constructor injection
    public SqliteProgramRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<Program> findAll() {
        List<Program> list = new ArrayList<>();
        String sql = "SELECT id, name, program_type, duration_months, description FROM programs ORDER BY name ASC";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching programs: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<Program> findById(int id) {
        String sql = "SELECT id, name, program_type, duration_months, description FROM programs WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding program by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Program> findByName(String name) {
        String sql = "SELECT id, name, program_type, duration_months, description FROM programs WHERE LOWER(name) = LOWER(?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding program by name: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Program save(Program program) {
        String sql = "INSERT INTO programs (name, program_type, duration_months, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, program.getName());
            ps.setString(2, program.getProgramType());
            ps.setInt(3, program.getDurationMonths());
            ps.setString(4, program.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int newId = rs.getInt(1);
                    return new Program(newId, program.getName(), program.getProgramType(),
                            program.getDurationMonths(), program.getDescription());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving program: " + e.getMessage());
        }
        return program;
    }

    @Override
    public boolean update(Program program) {
        String sql = "UPDATE programs SET name = ?, program_type = ?, duration_months = ?, description = ? WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, program.getName());
            ps.setString(2, program.getProgramType());
            ps.setInt(3, program.getDurationMonths());
            ps.setString(4, program.getDescription());
            ps.setInt(5, program.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating program: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM programs WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting program: " + e.getMessage());
            return false;
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM programs";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting programs: " + e.getMessage());
        }
        return 0;
    }

    private Program mapRow(ResultSet rs) throws SQLException {
        return new Program(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("program_type"),
                rs.getInt("duration_months"),
                rs.getString("description")
        );
    }
}
