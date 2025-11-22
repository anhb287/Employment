    package JdbcHelper;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class JdbcHelper {
    private static final String JDBC_URL= "jdbc:mysql://localhost:3306/quanlynhansu";
    private static final String USER = "root";
    private static final String PASSWORD = "buianh287";

   static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Load MySQL Driver
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("Không tìm thấy MySQL JDBC Driver!");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }
    public static int executeUpdate(String sql, Object... args) {
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        for (int i = 0; i < args.length; i++) {
            stmt.setObject(i + 1, args[i]);
        }

        return stmt.executeUpdate(); // Trả về số dòng bị ảnh hưởng
    } catch (SQLException e) {
        e.printStackTrace();
        throw new RuntimeException("Lỗi thực thi SQL: " + e.getMessage());
    }
}
     public static ResultSet executeQuery(String sql, Object... args) throws SQLException {
        Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        
        // Gán giá trị vào câu lệnh SQL nếu có tham số
        for (int i = 0; i < args.length; i++) {
            stmt.setObject(i + 1, args[i]);
        }

        return stmt.executeQuery(); // Trả về ResultSet
    }
     public static PreparedStatement prepareStatement(String sql) throws SQLException {
    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/quanlynhansu?useUnicode=true&characterEncoding=UTF-8", "root", "buianh287");
    return conn.prepareStatement(sql);
}
}