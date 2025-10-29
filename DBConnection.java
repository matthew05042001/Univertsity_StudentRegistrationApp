package app.dao;
import java.sql.*;

public class DBConnection {
    // add common params to the URL for predictable behavior on localhost:
    // - useSSL=false: avoid cert issues on local dev
    // - allowPublicKeyRetrieval=true: useful for some connector configs
    // - serverTimezone=UTC: avoid timezone warnings
    private static final String URL = "jdbc:mysql://localhost:3306/student_enrollment?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root"; // change if needed
    private static final String PASSWORD = "";

    static {
        try {
            // explicit driver loading helps in some environments where auto-loading fails
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}