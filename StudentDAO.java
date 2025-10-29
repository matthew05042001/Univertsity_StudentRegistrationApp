package app.dao;

import app.models.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // --- Add a student (now includes password) ---
    public static int addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (external_id, name, program, status, password) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getExternalId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getProgram());
            ps.setString(4, s.getStatus());
            ps.setString(5, s.getPassword()); // ✅ includes password
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return 0;
        }
    }

    // --- Get all students (with password but not exposed) ---
    public static List<Student> getAllStudents(String statusFilter) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";
        if (statusFilter != null && !statusFilter.isEmpty()) {
            sql += " WHERE status = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (statusFilter != null && !statusFilter.isEmpty()) {
                ps.setString(1, statusFilter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("student_id"));
                    s.setExternalId(rs.getString("external_id"));
                    s.setName(rs.getString("name"));
                    s.setProgram(rs.getString("program"));
                    s.setStatus(rs.getString("status"));
                    s.setPassword(rs.getString("password"));
                    students.add(s);
                }
            }
        }
        return students;
    }

    // --- Get student by external_id (for display or login) ---
    public static Student getStudentByExternalId(String externalId) throws SQLException {
        String sql = "SELECT * FROM students WHERE external_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("student_id"));
                    s.setExternalId(rs.getString("external_id"));
                    s.setName(rs.getString("name"));
                    s.setProgram(rs.getString("program"));
                    s.setStatus(rs.getString("status"));
                    s.setPassword(rs.getString("password"));
                    return s;
                }
            }
        }
        return null;
    }

    // --- Delete student ---
    public static void deleteStudent(String externalId) throws SQLException {
        String sql = "DELETE FROM students WHERE external_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            ps.executeUpdate();
        }
    }

    // --- Check if external_id already exists ---
    public static boolean isExternalIdTaken(String externalId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE external_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // --- Validate login (external_id + password) ---
    public static boolean validateLogin(String externalId, String password) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE external_id = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // --- Login and return full student record ---
    public static Student login(String externalId, String password) throws SQLException {
        String sql = "SELECT * FROM students WHERE external_id = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection(); // ✅ fixed to use DBConnection, not Database
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("student_id"));
                    s.setExternalId(rs.getString("external_id"));
                    s.setName(rs.getString("name"));
                    s.setProgram(rs.getString("program"));
                    s.setStatus(rs.getString("status")); // ✅ fixed wrong method name
                    s.setPassword(rs.getString("password"));
                    return s;
                }
            }
        }
        return null;
    }
}
