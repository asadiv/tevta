package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// manages SQLite database connection, table initialization, and initial sample data seeding
public class DatabaseManager {
    private static final String DEFAULT_DB_URL = "jdbc:sqlite:tevta_matching.db";
    private final String dbUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_URL);
    }

    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
        initializeDatabase();
    }

    // establishes a single connection to SQLite
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    // creates tables if they do not exist
    private void initializeDatabase() {
        String createProgramsTable = """
                CREATE TABLE IF NOT EXISTS programs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    program_type TEXT NOT NULL,
                    duration_months INTEGER DEFAULT 36,
                    description TEXT
                );
                """;

        String createSkillsTable = """
                CREATE TABLE IF NOT EXISTS skills (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    program_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    category TEXT,
                    description TEXT,
                    FOREIGN KEY(program_id) REFERENCES programs(id) ON DELETE CASCADE,
                    UNIQUE(program_id, name)
                );
                """;

        String createJobPostingsTable = """
                CREATE TABLE IF NOT EXISTS job_postings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    extracted_skills TEXT,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createProgramsTable);
            stmt.execute(createSkillsTable);
            stmt.execute(createJobPostingsTable);
            seedInitialData(conn);
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // seeds sample programs and initial curriculum skills for quick demonstration
    private void seedInitialData(Connection conn) throws SQLException {
        try (Statement checkStmt = conn.createStatement();
             ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM programs")) {
            if (rs.next() && rs.getInt(1) > 0) {
                // already seeded
                return;
            }
        }

        System.out.println("Seeding initial TEVTA sample programs and curriculum skills...");

        insertProgramWithSkills(conn, "DAE Electrical", "3-Year Diploma (DAE)", 36,
                "Covers electrical wiring, circuit theory, electrical machines, and power systems.",
                new String[]{"Electrical Wiring", "Circuit Design", "Power Systems", "Electrical Safety", "Motor Control"});

        insertProgramWithSkills(conn, "DAE Mechanical", "3-Year Diploma (DAE)", 36,
                "Focuses on mechanical drafting, workshop technology, thermodynamics, and manufacturing processes.",
                new String[]{"CAD Drafting", "Lathe Operation", "Welding", "Thermodynamics", "Mechanical Maintenance", "CNC Programming"});

        insertProgramWithSkills(conn, "HVACR Technician", "Short Technical Course", 6,
                "Hands-on training in refrigeration cycles, air conditioning units, and heat pumps.",
                new String[]{"Refrigeration", "Air Conditioning", "Compressor Overhaul", "Gas Charging", "HVAC Troubleshooting"});

        insertProgramWithSkills(conn, "Mobile Repairing", "Short Technical Course", 3,
                "Practical diagnosis and repair of smartphone motherboards, screens, and firmware.",
                new String[]{"PCB Soldering", "Hardware Troubleshooting", "Screen Replacement", "Firmware Flashing", "Circuit Testing"});

        insertProgramWithSkills(conn, "Electrician", "Short Technical Course", 6,
                "Domestic and commercial wiring, breaker sizing, and electrical safety standards.",
                new String[]{"Domestic Wiring", "Earthing", "Circuit Breaker Installation", "Multimeter Testing", "Electrical Safety"});

        // seed sample job postings
        insertJobPosting(conn, "Electrical Technician",
                "We are looking for an electrical technician with experience in electrical wiring, circuit maintenance, motor control, troubleshooting and power distribution.",
                "Electrical Wiring, Motor Control, Troubleshooting, Power Systems, Circuit Design");

        insertJobPosting(conn, "HVAC Maintenance Technician",
                "Seeking an HVAC technician skilled in air conditioning, refrigeration maintenance, compressor overhaul, fault finding, and wire installation.",
                "Air Conditioning, Refrigeration, Compressor Overhaul, Troubleshooting, Electrical Wiring");
    }

    private void insertProgramWithSkills(Connection conn, String name, String type, int duration, String desc, String[] skills) throws SQLException {
        String insertProg = "INSERT INTO programs (name, program_type, duration_months, description) VALUES (?, ?, ?, ?)";
        int progId = -1;
        try (PreparedStatement ps = conn.prepareStatement(insertProg, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setInt(3, duration);
            ps.setString(4, desc);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    progId = rs.getInt(1);
                }
            }
        }

        if (progId != -1 && skills != null) {
            String insertSkill = "INSERT INTO skills (program_id, name, category, description) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSkill)) {
                for (String skillName : skills) {
                    ps.setInt(1, progId);
                    ps.setString(2, skillName);
                    ps.setString(3, "Core Technical");
                    ps.setString(4, "Standard curriculum topic");
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    private void insertJobPosting(Connection conn, String title, String desc, String extracted) throws SQLException {
        String sql = "INSERT INTO job_postings (title, description, extracted_skills) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, desc);
            ps.setString(3, extracted);
            ps.executeUpdate();
        }
    }
}
