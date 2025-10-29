package app.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import app.models.Course;

public class StudentCourseDAO {

    // --- Add courses for a student (default approved = 0) ---
    public static void addCourses(int studentId, List<Course> courses) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM student_courses WHERE student_id = ? AND course_id = ?";
        String insertSql = "INSERT INTO student_courses (student_id, course_id, approved) VALUES (?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql);
             PreparedStatement insertPs = conn.prepareStatement(insertSql)) {

            for (Course c : courses) {
                // Check if already added
                checkPs.setInt(1, studentId);
                checkPs.setInt(2, c.getId());
                try (ResultSet rs = checkPs.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) continue; // skip duplicate
                }

                // Insert new
                insertPs.setInt(1, studentId);
                insertPs.setInt(2, c.getId());
                insertPs.addBatch();
            }

            insertPs.executeBatch();
        }
    }

    // --- Get all courses for a student by student_id ---
    public static List<Course> getCoursesByStudent(int studentId) throws SQLException {
        List<Course> courses = new ArrayList<>();

        String sql = "SELECT c.course_id, c.course_code, c.course_name, "
                   + "c.lec_units, c.lab_units, (c.lec_units + c.lab_units) AS total_units, "
                   + "c.prerequisites, c.semester, sc.approved "
                   + "FROM student_courses sc "
                   + "JOIN courses c ON sc.course_id = c.course_id "
                   + "WHERE sc.student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = new Course();
                    c.setId(rs.getInt("course_id"));
                    c.setCode(rs.getString("course_code"));
                    c.setName(rs.getString("course_name"));
                    c.setLecUnits(rs.getInt("lec_units"));
                    c.setLabUnits(rs.getInt("lab_units"));
                    c.setTotalUnits(rs.getInt("total_units"));
                    c.setPrerequisites(rs.getString("prerequisites"));
                    c.setSemester(rs.getString("semester"));
                    c.setApproved(rs.getInt("approved") == 1);
                    courses.add(c);
                }
            }
        }

        return courses;
    }

    // --- NEW: Get all courses for a student by external_id (used in AdminWindow) ---
    public static List<Course> getCoursesByStudent(String externalId) throws SQLException {
        String sql = "SELECT s.student_id FROM students s WHERE s.external_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, externalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int studentId = rs.getInt("student_id");
                    return getCoursesByStudent(studentId); // reuse existing method
                }
            }
        }
        return new ArrayList<>();
    }

    // --- Delete all courses of a student ---
    public static void deleteCoursesByStudent(String externalId) throws SQLException {
        String sql = "DELETE sc FROM student_courses sc "
                   + "JOIN students s ON sc.student_id = s.student_id "
                   + "WHERE s.external_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            ps.executeUpdate();
        }
    }

    // --- Check if course is approved ---
    public static boolean isCourseApproved(String externalId, String courseCode) throws SQLException {
        String sql = "SELECT sc.approved FROM student_courses sc "
                   + "JOIN students s ON sc.student_id = s.student_id "
                   + "JOIN courses c ON sc.course_id = c.course_id "
                   + "WHERE s.external_id = ? AND c.course_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, externalId);
            ps.setString(2, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("approved") == 1;
            }
        }
    }

    // --- Update approval for single course ---
    public static void setCourseApproval(String externalId, String courseCode, int approved) throws SQLException {
        String sql = "UPDATE student_courses sc "
                   + "JOIN students s ON sc.student_id = s.student_id "
                   + "JOIN courses c ON sc.course_id = c.course_id "
                   + "SET sc.approved = ? "
                   + "WHERE s.external_id = ? AND c.course_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, approved);
            ps.setString(2, externalId);
            ps.setString(3, courseCode);
            ps.executeUpdate();
        }
    }

    // --- Approve all courses for a student ---
    public static void approveAllCourses(String externalId) throws SQLException {
        String sql = "UPDATE student_courses sc "
                   + "JOIN students s ON sc.student_id = s.student_id "
                   + "SET sc.approved = 1 "
                   + "WHERE s.external_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalId);
            ps.executeUpdate();
        }
    }
}