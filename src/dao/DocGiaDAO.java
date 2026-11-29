package dao;

import dto.DocGiaDTO;
import utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DocGiaDAO {

    public List<DocGiaDTO> getAll() {
        List<DocGiaDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM DocGia ORDER BY MaDocGia DESC";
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

    public List<DocGiaDTO> getDocGiaHopLeMuon() {
        List<DocGiaDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM DocGia "
                   + "WHERE TrangThai = 1 AND NgayHetHan >= CAST(GETDATE() AS DATE) "
                   + "ORDER BY MaDocGia DESC";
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

    public DocGiaDTO findActiveForLogin(String identifier) {
        String clean = identifier != null ? identifier.trim() : "";
        if (clean.isEmpty()) {
            return null;
        }
        String sql = "SELECT TOP 1 * FROM DocGia "
                   + "WHERE TrangThai = 1 "
                   + "  AND (TenDangNhap = ? "
                   + "       OR (Email IS NOT NULL AND Email <> '' AND LOWER(Email) = LOWER(?)) "
                   + "       OR (TRY_CAST(? AS INT) IS NOT NULL AND MaDocGia = TRY_CAST(? AS INT)))";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clean);
            ps.setString(2, clean);
            ps.setString(3, clean);
            ps.setString(4, clean);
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

    public List<DocGiaDTO> search(String keyword) {
        List<DocGiaDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM DocGia WHERE HoTen LIKE ? OR SoDienThoai LIKE ? OR Email LIKE ? ORDER BY MaDocGia DESC";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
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

    public DocGiaDTO getById(int maDocGia) {
        String sql = "SELECT * FROM DocGia WHERE MaDocGia = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDocGia);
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

    public DocGiaDTO findByPhoneOrEmail(String sdt, String email) {
        return findByPhoneOrEmail(sdt, email, 0);
    }

    public DocGiaDTO findByPhoneOrEmail(String sdt, String email, int excludeMaDocGia) {
        String cleanPhone = sdt != null ? sdt.trim() : "";
        String cleanEmail = email != null ? email.trim() : "";

        boolean hasPhone = !cleanPhone.isEmpty();
        boolean hasEmail = !cleanEmail.isEmpty();

        if (!hasPhone && !hasEmail) {
            return null;
        }

        StringBuilder sql = new StringBuilder("SELECT TOP 1 * FROM DocGia WHERE ");
        if (hasPhone && hasEmail) {
            sql.append("(SoDienThoai = ? OR LOWER(Email) = LOWER(?))");
        } else if (hasPhone) {
            sql.append("SoDienThoai = ?");
        } else {
            sql.append("LOWER(Email) = LOWER(?)");
        }
        if (excludeMaDocGia > 0) {
            sql.append(" AND MaDocGia <> ?");
        }
        sql.append(" ORDER BY TrangThai DESC, MaDocGia DESC");

        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasPhone && hasEmail) {
                ps.setString(idx++, cleanPhone);
                ps.setString(idx++, cleanEmail);
            } else if (hasPhone) {
                ps.setString(idx++, cleanPhone);
            } else {
                ps.setString(idx++, cleanEmail);
            }
            if (excludeMaDocGia > 0) {
                ps.setInt(idx, excludeMaDocGia);
            }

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

    public boolean insert(DocGiaDTO dg) {
        String sqlWithAuth = "INSERT INTO DocGia (HoTen, NgaySinh, GioiTinh, SoDienThoai, Email, DiaChi, NgayLapThe, NgayHetHan, TrangThai, TenDangNhap, MatKhauHash) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlSetUsername = "UPDATE DocGia SET TenDangNhap = ? WHERE MaDocGia = ?";
        try (Connection conn = DBConnection.requireConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId = -1;
                String providedUsername = dg.getTenDangNhap() != null && !dg.getTenDangNhap().trim().isEmpty()
                        ? dg.getTenDangNhap().trim()
                        : null;
                try (PreparedStatement ps = conn.prepareStatement(sqlWithAuth, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, dg.getHoTen());
                    if (dg.getNgaySinh() != null) ps.setDate(2, Date.valueOf(dg.getNgaySinh()));
                    else ps.setNull(2, Types.DATE);
                    ps.setString(3, dg.getGioiTinh());
                    ps.setString(4, dg.getSoDienThoai());
                    ps.setString(5, dg.getEmail());
                    ps.setString(6, dg.getDiaChi());
                    ps.setDate(7, Date.valueOf(dg.getNgayLapThe()));
                    ps.setDate(8, Date.valueOf(dg.getNgayHetHan()));
                    ps.setBoolean(9, dg.isTrangThai());
                    if (providedUsername != null) ps.setString(10, providedUsername);
                    else ps.setNull(10, Types.VARCHAR);
                    ps.setString(11, dg.getMatKhauHash() != null ? dg.getMatKhauHash() : "123456");

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            newId = rs.getInt(1);
                            dg.setMaDocGia(newId);
                        }
                    }
                }

                if (providedUsername == null && newId > 0) {
                    String generated = "dg" + newId;
                    try (PreparedStatement psUpd = conn.prepareStatement(sqlSetUsername)) {
                        psUpd.setString(1, generated);
                        psUpd.setInt(2, newId);
                        psUpd.executeUpdate();
                    }
                    dg.setTenDangNhap(generated);
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            // Fallback nếu DB chưa chạy ALTER thêm cột TenDangNhap/MatKhauHash
            String sqlLegacy = "INSERT INTO DocGia (HoTen, NgaySinh, GioiTinh, SoDienThoai, Email, DiaChi, NgayLapThe, NgayHetHan, TrangThai) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.requireConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlLegacy)) {
                ps.setString(1, dg.getHoTen());
                if (dg.getNgaySinh() != null) ps.setDate(2, Date.valueOf(dg.getNgaySinh()));
                else ps.setNull(2, Types.DATE);
                ps.setString(3, dg.getGioiTinh());
                ps.setString(4, dg.getSoDienThoai());
                ps.setString(5, dg.getEmail());
                ps.setString(6, dg.getDiaChi());
                ps.setDate(7, Date.valueOf(dg.getNgayLapThe()));
                ps.setDate(8, Date.valueOf(dg.getNgayHetHan()));
                ps.setBoolean(9, dg.isTrangThai());
                return ps.executeUpdate() > 0;
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateMatKhauHash(int maDocGia, String matKhauHash) {
        String sql = "UPDATE DocGia SET MatKhauHash = ? WHERE MaDocGia = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matKhauHash);
            ps.setInt(2, maDocGia);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(DocGiaDTO dg) {
        String sql = "UPDATE DocGia SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, SoDienThoai = ?, Email = ?, DiaChi = ?, TrangThai = ? "
                   + "WHERE MaDocGia = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dg.getHoTen());
            if (dg.getNgaySinh() != null) ps.setDate(2, Date.valueOf(dg.getNgaySinh()));
            else ps.setNull(2, Types.DATE);
            ps.setString(3, dg.getGioiTinh());
            ps.setString(4, dg.getSoDienThoai());
            ps.setString(5, dg.getEmail());
            ps.setString(6, dg.getDiaChi());
            ps.setBoolean(7, dg.isTrangThai());
            ps.setInt(8, dg.getMaDocGia());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean giaHanThe(int maDocGia, LocalDate ngayHetHanMoi) {
        String sql = "UPDATE DocGia SET NgayHetHan = ? WHERE MaDocGia = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngayHetHanMoi));
            ps.setInt(2, maDocGia);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateTrangThai(int maDocGia, boolean trangThai) {
        String sql = "UPDATE DocGia SET TrangThai = ? WHERE MaDocGia = ?";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, trangThai);
            ps.setInt(2, maDocGia);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private DocGiaDTO mapRow(ResultSet rs) throws Exception {
        Date ns = rs.getDate("NgaySinh");
        String tenDangNhap = null;
        String matKhauHash = null;
        try {
            int idxUser = rs.findColumn("TenDangNhap");
            if (idxUser > 0) tenDangNhap = rs.getString(idxUser);
        } catch (SQLException ignored) {
        }
        try {
            int idxPass = rs.findColumn("MatKhauHash");
            if (idxPass > 0) matKhauHash = rs.getString(idxPass);
        } catch (SQLException ignored) {
        }
        return new DocGiaDTO(
                rs.getInt("MaDocGia"),
                rs.getString("HoTen"),
                ns != null ? ns.toLocalDate() : null,
                rs.getString("GioiTinh"),
                rs.getString("SoDienThoai"),
                rs.getString("Email"),
                rs.getString("DiaChi"),
                rs.getDate("NgayLapThe").toLocalDate(),
                rs.getDate("NgayHetHan").toLocalDate(),
                rs.getBoolean("TrangThai"),
                tenDangNhap,
                matKhauHash
        );
    }
}