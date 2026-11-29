package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String DB_NAME = "LibraryManagementDB";
    private static final String HOST_PORT = "localhost:1433";
    private static final String USER = "sa";
    private static final String PASSWORD = "123456"; // Thay bằng mật khẩu sa trên máy Hào để test

    private static String buildUrl(String databaseName) {
        return "jdbc:sqlserver://" + HOST_PORT + ";"
                + "databaseName=" + databaseName + ";"
                + "encrypt=true;trustServerCertificate=true;";
    }

    public static String getDatabaseName() {
        return DB_NAME;
    }

    public static Connection requireConnection() throws SQLException {
        return requireConnectionForDb(DB_NAME);
    }

    public static Connection requireMasterConnection() throws SQLException {
        return requireConnectionForDb("master");
    }

    private static Connection requireConnectionForDb(String databaseName) throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(buildUrl(databaseName), USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy SQLServerDriver!", e);
        }
    }

    public static Connection getConnection() {
        try {
            return requireConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Hàm main để chạy test kết nối ngay trên Eclipse
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("Ket noi LibraryManagementDB thanh cong!");
            closeConnection(conn);
        } else {
            System.out.println("Ket noi that bai! Kiem tra lai TCP/IP, port 1433 hoac mat khau sa.");
        }
    }
}