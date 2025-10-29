// AdminDAO.java
package app.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public static List<String[]> getAllRegistrations(String studentType) throws SQLException {
        List<String[]> list = new ArrayList<>();

        String sql = "SELECT s.student_id, s.name, s.external_id, s.program, s.status, c.course_code, c.course_name, c.total_units " +
                     "FROM students s " +
                     "JOIN student_courses sc ON s.student_id = sc.student_id " +
                     "JOIN courses c ON sc.course_id = c.course_id ";

        if(studentType != null && !studentType.isEmpty()) {
            sql += "WHERE s.status = ? ";
        }

        sql += "ORDER BY s.student_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if(studentType != null && !studentType.isEmpty()) {
                ps.setString(1, studentType);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("external_id"),
                    rs.getString("program"),
                    rs.getString("status"),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("total_units")
                });
            }
        }

        return list;
    }
}
