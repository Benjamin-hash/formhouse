package com.formhouse.db;

import com.formhouse.config.Settings;
import com.formhouse.util.PasswordUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SQLite register. Schema is Primary + JHS only (no SHS).
 * Point every office PC at the same db.path for a shared network database.
 */
public final class Database {

    private Database() {}

    public static Connection getConnection() throws SQLException {
        Path path = Settings.databasePath();
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception e) {
            throw new SQLException("Cannot create database folder: " + path, e);
        }
        String url = "jdbc:sqlite:" + path.toAbsolutePath();
        Connection conn = DriverManager.getConnection(url);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
            st.execute("PRAGMA journal_mode = WAL");
        }
        return conn;
    }

    public static void initialize() {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS school_settings (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    school_name TEXT NOT NULL,
                    current_academic_year TEXT NOT NULL,
                    current_term INTEGER NOT NULL CHECK (current_term IN (1, 2, 3)),
                    school_logo_path TEXT
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS teachers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    email TEXT,
                    phone TEXT
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL CHECK (role IN ('ADMIN', 'TEACHER')),
                    teacher_id INTEGER REFERENCES teachers(id)
                )
                """);

            // stage: PRIMARY | JHS   level_label: Primary 1 … Primary 6 | JHS 1 … JHS 3
            st.execute("""
                CREATE TABLE IF NOT EXISTS classes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT UNIQUE NOT NULL,
                    stage TEXT NOT NULL CHECK (stage IN ('PRIMARY', 'JHS')),
                    level_label TEXT NOT NULL,
                    section TEXT NOT NULL,
                    level_order INTEGER NOT NULL,
                    homeroom_teacher_id INTEGER REFERENCES teachers(id)
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS subjects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT UNIQUE NOT NULL
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS class_subjects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    class_id INTEGER NOT NULL REFERENCES classes(id),
                    subject_id INTEGER NOT NULL REFERENCES subjects(id),
                    teacher_id INTEGER NOT NULL REFERENCES teachers(id),
                    UNIQUE (class_id, subject_id)
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS students (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    admission_no TEXT UNIQUE NOT NULL,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    gender TEXT,
                    date_of_birth TEXT,
                    class_id INTEGER REFERENCES classes(id),
                    admission_date TEXT DEFAULT (date('now')),
                    status TEXT NOT NULL DEFAULT 'ACTIVE'
                        CHECK (status IN ('ACTIVE', 'WITHDRAWN', 'GRADUATED'))
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS attendance (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL REFERENCES students(id),
                    date TEXT NOT NULL,
                    status TEXT NOT NULL CHECK (status IN ('PRESENT', 'ABSENT', 'LATE')),
                    marked_by INTEGER REFERENCES users(id),
                    UNIQUE (student_id, date)
                )
                """);

            // class_score 0–30, exam_score 0–70, total = class + exam (0–100)
            st.execute("""
                CREATE TABLE IF NOT EXISTS grades (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL REFERENCES students(id),
                    subject_id INTEGER NOT NULL REFERENCES subjects(id),
                    term INTEGER NOT NULL CHECK (term IN (1, 2, 3)),
                    academic_year TEXT NOT NULL,
                    class_score REAL NOT NULL DEFAULT 0 CHECK (class_score BETWEEN 0 AND 30),
                    exam_score REAL NOT NULL DEFAULT 0 CHECK (exam_score BETWEEN 0 AND 70),
                    total_score REAL NOT NULL CHECK (total_score BETWEEN 0 AND 100),
                    entered_by INTEGER REFERENCES users(id),
                    UNIQUE (student_id, subject_id, term, academic_year)
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS fee_structures (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    level_label TEXT NOT NULL,
                    term INTEGER NOT NULL CHECK (term IN (1, 2, 3)),
                    amount REAL NOT NULL CHECK (amount >= 0),
                    UNIQUE (level_label, term)
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS fees (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL REFERENCES students(id),
                    term INTEGER NOT NULL CHECK (term IN (1, 2, 3)),
                    academic_year TEXT NOT NULL,
                    amount_due REAL NOT NULL,
                    amount_paid REAL NOT NULL DEFAULT 0,
                    status TEXT NOT NULL DEFAULT 'UNPAID'
                        CHECK (status IN ('UNPAID', 'PARTIAL', 'PAID')),
                    UNIQUE (student_id, term, academic_year)
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS fee_payments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    fee_id INTEGER NOT NULL REFERENCES fees(id),
                    amount REAL NOT NULL CHECK (amount > 0),
                    paid_date TEXT DEFAULT (date('now')),
                    received_by INTEGER REFERENCES users(id)
                )
                """);

            seed(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database at " + Settings.databasePath(), e);
        }
    }

    private static void seed(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO school_settings (id, school_name, current_academic_year, current_term) VALUES (1, ?, ?, ?)")) {
            ps.setString(1, Settings.schoolName());
            ps.setString(2, Settings.academicYear());
            ps.setInt(3, Settings.currentTerm());
            ps.executeUpdate();
        }

        insertClass(conn, "Primary 1A", "PRIMARY", "Primary 1", "A", 1);
        insertClass(conn, "Primary 2A", "PRIMARY", "Primary 2", "A", 2);
        insertClass(conn, "Primary 5B", "PRIMARY", "Primary 5", "B", 5);
        insertClass(conn, "Primary 6A", "PRIMARY", "Primary 6", "A", 6);
        insertClass(conn, "JHS 1A", "JHS", "JHS 1", "A", 7);
        insertClass(conn, "JHS 2B", "JHS", "JHS 2", "B", 8);
        insertClass(conn, "JHS 3A", "JHS", "JHS 3", "A", 9);

        insertSubject(conn, "Mathematics");
        insertSubject(conn, "English Language");
        insertSubject(conn, "Integrated Science");
        insertSubject(conn, "Social Studies");

        int teacherId = insertTeacher(conn, "Amina", "Bello", "bello@school.edu", "0244000000");
        insertUser(conn, "admin", "admin123", "ADMIN", null);
        insertUser(conn, "teacher", "teacher123", "TEACHER", teacherId);

        insertStudent(conn, "RF-0048", "Akua", "Mensima", "F", "2018-03-12", 1);
        insertStudent(conn, "RF-0091", "Kwame", "Asare", "M", "2015-07-21", 3);
        insertStudent(conn, "RF-0142", "Kofi", "Mensah", "M", "2013-04-12", 5);
        insertStudent(conn, "RF-0188", "Ama", "Serwaa", "F", "2012-08-03", 6);
        insertStudent(conn, "RF-0210", "Yaw", "Boateng", "M", "2011-11-25", 7);

        insertFeeStructure(conn, "Primary 1", 1, 280);
        insertFeeStructure(conn, "Primary 5", 1, 340);
        insertFeeStructure(conn, "JHS 1", 1, 420);
        insertFeeStructure(conn, "JHS 2", 1, 450);
        insertFeeStructure(conn, "JHS 3", 1, 480);

        System.out.println("Formhouse seed complete. Logins: admin/admin123 | teacher/teacher123");
        System.out.println("Database: " + Settings.databasePath());
    }

    private static void insertClass(Connection conn, String name, String stage, String level,
                                    String section, int order) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO classes (name, stage, level_label, section, level_order) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, name);
            ps.setString(2, stage);
            ps.setString(3, level);
            ps.setString(4, section);
            ps.setInt(5, order);
            ps.executeUpdate();
        }
    }

    private static void insertSubject(Connection conn, String name) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO subjects (name) VALUES (?)")) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }

    private static int insertTeacher(Connection conn, String fn, String ln, String email, String phone)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO teachers (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fn);
            ps.setString(2, ln);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    private static void insertUser(Connection conn, String username, String plain,
                                   String role, Integer teacherId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password_hash, role, teacher_id) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtils.hash(plain));
            ps.setString(3, role);
            if (teacherId == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, teacherId);
            }
            ps.executeUpdate();
        }
    }

    private static void insertStudent(Connection conn, String adm, String fn, String ln,
                                      String gender, String dob, int classId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO students (admission_no, first_name, last_name, gender, date_of_birth, class_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, adm);
            ps.setString(2, fn);
            ps.setString(3, ln);
            ps.setString(4, gender);
            ps.setString(5, dob);
            ps.setInt(6, classId);
            ps.executeUpdate();
        }
    }

    private static void insertFeeStructure(Connection conn, String level, int term, double amount)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO fee_structures (level_label, term, amount) VALUES (?, ?, ?)")) {
            ps.setString(1, level);
            ps.setInt(2, term);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        }
    }
}
