package dao;

import dto.LichSuKhoDTO;
import dto.SachDTO;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class SachDAO {
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    private String formatSqlError(SQLException e) {
        if (e == null || e.getMessage() == null) {
            return "Lỗi SQL không xác định";
        }
        String msg = e.getMessage();
        String lower = msg.toLowerCase();
        if (lower.contains("duplicate key") && lower.contains("<null>")) {
            return "Cột ISBN đang có ràng buộc UNIQUE không cho phép 2 sách để trống ISBN. Hãy chạy file database/migrate_sync_schema.sql trên SSMS!";
        }
        if (lower.contains("violation of unique key") || lower.contains("duplicate key")) {
            return "Dữ liệu bị trùng (có thể trùng mã ISBN đã tồn tại).";
        }
        if (lower.contains("truncated")) {
            return "Một trường dữ liệu vượt quá độ dài cho phép trong CSDL.";
        }
        return msg;
    }

    public List<SachDTO> getAll() {
        List<SachDTO> list = new ArrayList<>();
        String sql = "SELECT s.*, t.TenTheLoai FROM Sach s "
                   + "JOIN TheLoai t ON s.MaTheLoai = t.MaTheLoai "
                   + "ORDER BY s.MaSach DESC";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<SachDTO> search(String keyword, int maTheLoai) {
        List<SachDTO> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.*, t.TenTheLoai FROM Sach s "
              + "JOIN TheLoai t ON s.MaTheLoai = t.MaTheLoai WHERE 1=1 ");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (s.TenSach LIKE ? OR s.TacGia LIKE ? OR s.ISBN LIKE ?) ");
        }
        if (maTheLoai > 0) {
            sql.append("AND s.MaTheLoai = ? ");
        }
        sql.append("ORDER BY s.MaSach DESC");

        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (maTheLoai > 0) {
                ps.setInt(idx, maTheLoai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public SachDTO getById(int maSach) {
        String sql = "SELECT s.*, t.TenTheLoai FROM Sach s "
                   + "JOIN TheLoai t ON s.MaTheLoai = t.MaTheLoai "
                   + "WHERE s.MaSach = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSach);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isIsbnExists(String isbn, int excludeMaSach) {
        if (isbn == null || isbn.trim().isEmpty()) return false;
        String sql = "SELECT 1 FROM Sach WHERE ISBN = ? AND MaSach <> ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn.trim());
            ps.setInt(2, excludeMaSach);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean insert(SachDTO s) {
        return insert(s, 0);
    }

    public boolean insert(SachDTO s, int maNV) {
        lastError = "";
        String sqlWithCols = "INSERT INTO Sach (MaTheLoai, TenSach, TacGia, NhaXuatBan, NamXuatBan, ISBN, "
                           + "SoLuongTong, SoLuongConLai, SoLuongThanhLy, TinhTrangSach, ViTriKe, TrangThai) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String cleanIsbn = (s.getIsbn() == null || s.getIsbn().trim().isEmpty()) ? null : s.getIsbn().trim();
        Connection conn = null;
        try {
            conn = DBConnection.requireConnection();
            conn.setAutoCommit(false);

            int maSachMoi = -1;
            try (PreparedStatement ps = conn.prepareStatement(sqlWithCols, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, s.getMaTheLoai());
                ps.setString(2, s.getTenSach());
                ps.setString(3, s.getTacGia());
                ps.setString(4, s.getNhaXuatBan());
                ps.setInt(5, s.getNamXuatBan());
                ps.setString(6, cleanIsbn);
                ps.setInt(7, s.getSoLuongTong());
                ps.setInt(8, s.getSoLuongConLai());
                ps.setInt(9, s.getSoLuongThanhLy());
                ps.setString(10, s.getTinhTrangSach() != null ? s.getTinhTrangSach() : "Bình thường");
                ps.setString(11, s.getViTriKe());
                ps.setBoolean(12, s.isTrangThai());
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    lastError = "Không chèn được bản ghi mới vào bảng Sach.";
                    return false;
                }
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        maSachMoi = rs.getInt(1);
                    }
                }
            }

            if (maNV > 0 && maSachMoi > 0 && s.getSoLuongTong() > 0) {
                insertLichSuKho(conn, maSachMoi, maNV, "Khởi tạo", s.getSoLuongTong(), "Khởi tạo đầu sách mới");
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            String errLower = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            boolean missingSchema = errLower.contains("invalid column name") || errLower.contains("invalid object name");
            if (missingSchema) {
                String sqlFallback = "INSERT INTO Sach (MaTheLoai, TenSach, TacGia, NhaXuatBan, NamXuatBan, ISBN, "
                                   + "SoLuongTong, SoLuongConLai, ViTriKe, TrangThai) "
                                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (Connection fallbackConn = DBConnection.requireConnection();
                     PreparedStatement ps = fallbackConn.prepareStatement(sqlFallback)) {
                    ps.setInt(1, s.getMaTheLoai());
                    ps.setString(2, s.getTenSach());
                    ps.setString(3, s.getTacGia());
                    ps.setString(4, s.getNhaXuatBan());
                    ps.setInt(5, s.getNamXuatBan());
                    ps.setString(6, cleanIsbn);
                    ps.setInt(7, s.getSoLuongTong());
                    ps.setInt(8, s.getSoLuongConLai());
                    ps.setString(9, s.getViTriKe());
                    ps.setBoolean(10, s.isTrangThai());
                    return ps.executeUpdate() > 0;
                } catch (SQLException ex) {
                    lastError = formatSqlError(ex);
                    ex.printStackTrace();
                } catch (Exception ex) {
                    lastError = ex.getMessage();
                    ex.printStackTrace();
                }
            } else {
                lastError = formatSqlError(e);
                e.printStackTrace();
            }
        } catch (Exception e) {
            lastError = e.getMessage();
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
        return false;
    }

    public boolean update(SachDTO s) {
        lastError = "";
        String sqlWithCols = "UPDATE Sach SET MaTheLoai = ?, TenSach = ?, TacGia = ?, NhaXuatBan = ?, NamXuatBan = ?, "
                           + "ISBN = ?, SoLuongTong = ?, SoLuongConLai = ?, SoLuongThanhLy = ?, TinhTrangSach = ?, "
                           + "ViTriKe = ?, TrangThai = ? WHERE MaSach = ?";
        String cleanIsbn = (s.getIsbn() == null || s.getIsbn().trim().isEmpty()) ? null : s.getIsbn().trim();
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sqlWithCols)) {
            ps.setInt(1, s.getMaTheLoai());
            ps.setString(2, s.getTenSach());
            ps.setString(3, s.getTacGia());
            ps.setString(4, s.getNhaXuatBan());
            ps.setInt(5, s.getNamXuatBan());
            ps.setString(6, cleanIsbn);
            ps.setInt(7, s.getSoLuongTong());
            ps.setInt(8, s.getSoLuongConLai());
            ps.setInt(9, s.getSoLuongThanhLy());
            ps.setString(10, s.getTinhTrangSach() != null ? s.getTinhTrangSach() : "Bình thường");
            ps.setString(11, s.getViTriKe());
            ps.setBoolean(12, s.isTrangThai());
            ps.setInt(13, s.getMaSach());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            String errLower = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (errLower.contains("invalid column name")) {
                String sqlFallback = "UPDATE Sach SET MaTheLoai = ?, TenSach = ?, TacGia = ?, NhaXuatBan = ?, NamXuatBan = ?, "
                                   + "ISBN = ?, SoLuongTong = ?, SoLuongConLai = ?, ViTriKe = ?, TrangThai = ? WHERE MaSach = ?";
                try (Connection conn = DBConnection.requireConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlFallback)) {
                    ps.setInt(1, s.getMaTheLoai());
                    ps.setString(2, s.getTenSach());
                    ps.setString(3, s.getTacGia());
                    ps.setString(4, s.getNhaXuatBan());
                    ps.setInt(5, s.getNamXuatBan());
                    ps.setString(6, cleanIsbn);
                    ps.setInt(7, s.getSoLuongTong());
                    ps.setInt(8, s.getSoLuongConLai());
                    ps.setString(9, s.getViTriKe());
                    ps.setBoolean(10, s.isTrangThai());
                    ps.setInt(11, s.getMaSach());
                    return ps.executeUpdate() > 0;
                } catch (SQLException ex) {
                    lastError = formatSqlError(ex);
                    ex.printStackTrace();
                } catch (Exception ex) {
                    lastError = ex.getMessage();
                    ex.printStackTrace();
                }
            } else {
                lastError = formatSqlError(e);
                e.printStackTrace();
            }
        } catch (Exception e) {
            lastError = e.getMessage();
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateTrangThai(int maSach, boolean trangThai) {
        String sql = "UPDATE Sach SET TrangThai = ? WHERE MaSach = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, trangThai);
            ps.setInt(2, maSach);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean nhapThemSachTransaction(int maSach, int soLuongThem, int maNV, String ghiChu) {
        if (maSach <= 0 || soLuongThem <= 0 || maNV <= 0) {
            return false;
        }
        String sqlUpdate = "UPDATE Sach SET "
                         + "SoLuongTong = SoLuongTong + ?, "
                         + "SoLuongConLai = SoLuongConLai + ?, "
                         + "TinhTrangSach = N'Bình thường', "
                         + "TrangThai = 1 "
                         + "WHERE MaSach = ?";
        Connection conn = null;
        try {
            conn = DBConnection.requireConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, soLuongThem);
                ps.setInt(2, soLuongThem);
                ps.setInt(3, maSach);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            insertLichSuKho(conn, maSach, maNV, "Nhập thêm", soLuongThem, ghiChu);
            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }

    public boolean thanhLySach(int maSach, int soLuongThanhLy, String tinhTrangMoi) {
        return thanhLySach(maSach, soLuongThanhLy, tinhTrangMoi, 0, "Thanh lý sách từ kho");
    }

    public boolean thanhLySach(int maSach, int soLuongThanhLy, String tinhTrangMoi, int maNV, String ghiChu) {
        String sql = "UPDATE Sach SET "
                   + "SoLuongConLai = SoLuongConLai - ?, "
                   + "SoLuongThanhLy = ISNULL(SoLuongThanhLy, 0) + ?, "
                   + "TinhTrangSach = ?, "
                   + "TrangThai = CASE WHEN SoLuongConLai - ? <= 0 THEN 0 ELSE TrangThai END "
                   + "WHERE MaSach = ? AND SoLuongConLai >= ?";
        Connection conn = null;
        try {
            conn = DBConnection.requireConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, soLuongThanhLy);
                ps.setInt(2, soLuongThanhLy);
                ps.setString(3, tinhTrangMoi);
                ps.setInt(4, soLuongThanhLy);
                ps.setInt(5, maSach);
                ps.setInt(6, soLuongThanhLy);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
            }

            if (maNV > 0) {
                insertLichSuKho(conn, maSach, maNV, "Thanh lý", soLuongThanhLy, ghiChu);
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }

    public static void insertLichSuKho(Connection conn, int maSach, int maNV, String loaiBienDong,
                                       int soLuong, String ghiChu) throws SQLException {
        String sql = "INSERT INTO LichSuKhoSach (MaSach, MaNV, LoaiBienDong, SoLuong, GhiChu) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSach);
            ps.setInt(2, maNV);
            ps.setString(3, loaiBienDong);
            ps.setInt(4, soLuong);
            ps.setString(5, ghiChu != null && !ghiChu.trim().isEmpty() ? ghiChu.trim() : null);
            ps.executeUpdate();
        }
    }

    public List<LichSuKhoDTO> getLichSuKho(int maSachFilter, String loaiFilter) {
        List<LichSuKhoDTO> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT ls.*, s.TenSach, nv.HoTen AS TenNV "
              + "FROM LichSuKhoSach ls "
              + "JOIN Sach s ON ls.MaSach = s.MaSach "
              + "JOIN NhanVien nv ON ls.MaNV = nv.MaNV "
              + "WHERE 1=1 ");
        if (maSachFilter > 0) {
            sql.append("AND ls.MaSach = ? ");
        }
        String cleanLoai = loaiFilter != null ? loaiFilter.trim() : "";
        if (!cleanLoai.isEmpty() && !"Tất cả".equalsIgnoreCase(cleanLoai)) {
            sql.append("AND ls.LoaiBienDong = ? ");
        }
        sql.append("ORDER BY ls.MaLichSu DESC");

        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (maSachFilter > 0) {
                ps.setInt(idx++, maSachFilter);
            }
            if (!cleanLoai.isEmpty() && !"Tất cả".equalsIgnoreCase(cleanLoai)) {
                ps.setString(idx, cleanLoai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("NgayThucHien");
                    list.add(new LichSuKhoDTO(
                            rs.getInt("MaLichSu"),
                            rs.getInt("MaSach"),
                            rs.getString("TenSach"),
                            rs.getInt("MaNV"),
                            rs.getString("TenNV"),
                            rs.getString("LoaiBienDong"),
                            rs.getInt("SoLuong"),
                            rs.getString("GhiChu"),
                            ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private SachDTO mapRow(ResultSet rs) throws Exception {
        String tinhTrang = "Bình thường";
        int soLuongThanhLy = 0;
        try {
            int idxTinhTrang = rs.findColumn("TinhTrangSach");
            if (idxTinhTrang > 0 && rs.getString(idxTinhTrang) != null) {
                tinhTrang = rs.getString(idxTinhTrang);
            }
        } catch (SQLException ignored) {
        }
        try {
            int idxThanhLy = rs.findColumn("SoLuongThanhLy");
            if (idxThanhLy > 0) {
                soLuongThanhLy = rs.getInt(idxThanhLy);
            }
        } catch (SQLException ignored) {
        }

        return new SachDTO(
                rs.getInt("MaSach"),
                rs.getInt("MaTheLoai"),
                rs.getString("TenTheLoai"),
                rs.getString("TenSach"),
                rs.getString("TacGia"),
                rs.getString("NhaXuatBan"),
                rs.getInt("NamXuatBan"),
                rs.getString("ISBN"),
                rs.getInt("SoLuongTong"),
                rs.getInt("SoLuongConLai"),
                rs.getString("ViTriKe"),
                rs.getBoolean("TrangThai"),
                tinhTrang,
                soLuongThanhLy
        );
    }
}