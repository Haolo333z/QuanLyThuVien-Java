package dao;

import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BackupRestoreDAO {

    public String getDefaultBackupDir() {
        String sql = "SELECT CAST(SERVERPROPERTY('InstanceDefaultBackupPath') AS NVARCHAR(4000))";
        try (Connection conn = DBConnection.requireMasterConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String path = rs.getString(1);
                if (path != null && !path.trim().isEmpty()) {
                    return path.trim();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "C:\\Backup";
    }

    public String backupDatabase(String filePath) {
        String dbName = DBConnection.getDatabaseName();
        String sql = "BACKUP DATABASE [" + dbName + "] TO DISK = ? WITH INIT, FORMAT, NAME = ?";
        try (Connection conn = DBConnection.requireMasterConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(true);
            ps.setString(1, filePath);
            ps.setString(2, dbName + " Full Backup");
            ps.execute();
            return "OK";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Sao lưu thất bại: " + e.getMessage();
        }
    }

    public String restoreDatabase(String filePath) {
        String dbName = DBConnection.getDatabaseName();
        String setSingleUser = "ALTER DATABASE [" + dbName + "] SET SINGLE_USER WITH ROLLBACK IMMEDIATE";
        String restoreSql = "RESTORE DATABASE [" + dbName + "] FROM DISK = ? WITH REPLACE";
        String setMultiUser = "ALTER DATABASE [" + dbName + "] SET MULTI_USER";

        try (Connection conn = DBConnection.requireMasterConnection()) {
            conn.setAutoCommit(true);
            try {
                try (Statement st = conn.createStatement()) {
                    st.execute(setSingleUser);
                }
                try (PreparedStatement ps = conn.prepareStatement(restoreSql)) {
                    ps.setString(1, filePath);
                    ps.execute();
                }
                return "OK";
            } finally {
                try (Statement st = conn.createStatement()) {
                    st.execute(setMultiUser);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Phục hồi CSDL thất bại: " + e.getMessage();
        }
    }
}
