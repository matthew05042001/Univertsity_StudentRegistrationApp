// CourseDAO.java
package app.dao;

import app.models.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    // Get all courses
    public static List<Course> getAllCourses() throws SQLException {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                list.add(new Course(
                    rs.getInt("course_id"),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getInt("lec_units"),
                    rs.getInt("lab_units"),
                    rs.getInt("total_units"),
                    rs.getString("prerequisites"),
                    rs.getString("semester")
                ));
            }
        }
        return list;
    }

    // Get course by its code
    public static Course getCourseByCode(String code) throws SQLException {
        String sql = "SELECT * FROM courses WHERE course_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Course(
                        rs.getInt("course_id"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getInt("lec_units"),
                        rs.getInt("lab_units"),
                        rs.getInt("total_units"),
                        rs.getString("prerequisites"),
                        rs.getString("semester")
                    );
                }
            }
        }
        return null; // not found
    }
}
