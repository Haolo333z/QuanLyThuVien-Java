package bus;

import dao.BackupRestoreDAO;
import utils.DBConnection;
import utils.Session;

import java.io.File;

public class BackupRestoreBUS {
    private BackupRestoreDAO backupRestoreDAO = new BackupRestoreDAO();
    private NhatKyBUS nhatKyBUS = new NhatKyBUS();

    public String getDefaultBackupDir() {
        if (!Session.isAdmin()) {
            return "";
        }
        return backupRestoreDAO.getDefaultBackupDir();
    }

    public String backupDatabase(String rawPath) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền sao lưu cơ sở dữ liệu!";
        }
        String path = rawPath != null ? rawPath.trim() : "";
        if (path.isEmpty()) {
            return "Vui lòng chọn đường dẫn lưu file sao lưu (.bak)!";
        }
        if (!path.toLowerCase().endsWith(".bak")) {
            path = path + ".bak";
        }

        File file = new File(path);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        String res = backupRestoreDAO.backupDatabase(path);
        if ("OK".equals(res)) {
            nhatKyBUS.ghiLog("Sao lưu CSDL", "Database", DBConnection.getDatabaseName(),
                    null, "Sao lưu thành công tới: " + path);
            return "OK:" + path;
        }
        return res;
    }

    public String restoreDatabase(String rawPath) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền phục hồi cơ sở dữ liệu!";
        }
        String path = rawPath != null ? rawPath.trim() : "";
        if (path.isEmpty()) {
            return "Vui lòng chọn file sao lưu (.bak) để phục hồi!";
        }
        if (!path.toLowerCase().endsWith(".bak")) {
            return "File phục hồi phải có phần mở rộng .bak!";
        }
        File file = new File(path);
        if (!file.exists() || !file.isFile()) {
            return "Không tìm thấy file sao lưu tại đường dẫn: " + path;
        }

        // Ghi log trước khi restore (vì restore sẽ ghi đè dữ liệu về thời điểm bản backup)
        String actorRole = Session.getCurrentRole();
        String actorUser = Session.getCurrentUsername();
        int actorId = Session.getCurrentAccountId();

        String res = backupRestoreDAO.restoreDatabase(path);
        if ("OK".equals(res)) {
            nhatKyBUS.ghiLogWithActor(
                    actorId > 0 ? actorId : null,
                    actorRole,
                    actorUser,
                    "Phục hồi CSDL",
                    "Database",
                    DBConnection.getDatabaseName(),
                    null,
                    "Phục hồi từ file: " + path
            );
            return "OK";
        }
        return res;
    }
}
