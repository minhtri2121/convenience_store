package convenience_store.dao;

import java.sql.*;

public class DatabaseConnection {
    // Thông tin kết nối
    private static final String URL = "jdbc:mysql://localhost:3306/convenience_store";
    private static final String USERNAME = "root";  // Username mặc định của XAMPP
    private static final String PASSWORD = "";      // Password mặc định của XAMPP (để trống)
    
    private static Connection connection = null;
    
    // Phương thức lấy kết nối (Singleton pattern)
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Tạo kết nối
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("Kết nối database thành công!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy MySQL JDBC Driver!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối database!");
            e.printStackTrace();
        }
        return connection;
    }
    
    // Đóng kết nối
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Đã đóng kết nối database!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Test kết nối
    public static void main(String[] args) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn != null) {
            System.out.println("Test kết nối thành công!");
            
            // Thử query đơn giản
            try {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM products");
                if (rs.next()) {
                    System.out.println("Số lượng sản phẩm trong database: " + rs.getInt("total"));
                }
                rs.close();
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            DatabaseConnection.closeConnection();
        }
    }
}