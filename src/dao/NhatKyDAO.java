package dao;

import dto.NhatKyDTO;
import utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NhatKyDAO {

    public boolean insert(NhatKyDTO log) {
        String sql = "INSERT INTO NhatKyHeThong "
                   + "(MaTaiKhoan, VaiTro, TenDangNhap, HanhDong, DoiTuong, MaDoiTuong, ChiTietCu, ChiTietMoi) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (log.getMaTaiKhoan() != null && log.getMaTaiKhoan() > 0) {
                ps.setInt(1, log.getMaTaiKhoan());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, truncate(log.getVaiTro(), 20));
            ps.setString(3, truncate(log.getTenDangNhap(), 100));
            ps.setString(4, truncate(log.getHanhDong(), 80));
            ps.setString(5, truncate(log.getDoiTuong(), 50));
            ps.setString(6, truncateNullable(log.getMaDoiTuong(), 50));
            ps.setString(7, truncateNullable(log.getChiTietCu(), 500));
            ps.setString(8, truncateNullable(log.getChiTietMoi(), 500));
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<NhatKyDTO> search(String hanhDong, String doiTuong, String nguoiThucHien,
                                  LocalDate tuNgay, LocalDate denNgay) {
        List<NhatKyDTO> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT TOP 500 * FROM NhatKyHeThong WHERE 1=1 ");

        String hd = hanhDong != null ? hanhDong.trim() : "";
        String dt = doiTuong != null ? doiTuong.trim() : "";
        String actor = nguoiThucHien != null ? nguoiThucHien.trim() : "";

        if (!hd.isEmpty() && !"Tất cả".equalsIgnoreCase(hd)) {
            sql.append("AND HanhDong = ? ");
        }
        if (!dt.isEmpty() && !"Tất cả".equalsIgnoreCase(dt)) {
            sql.append("AND DoiTuong = ? ");
        }
        if (!actor.isEmpty()) {
            sql.append("AND (TenDangNhap LIKE ? OR VaiTro LIKE ? OR MaDoiTuong LIKE ? OR ChiTietMoi LIKE ?) ");
        }
        if (tuNgay != null) {
            sql.append("AND CAST(ThoiGian AS DATE) >= ? ");
        }
        if (denNgay != null) {
            sql.append("AND CAST(ThoiGian AS DATE) <= ? ");
        }
        sql.append("ORDER BY MaNhatKy DESC");

        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!hd.isEmpty() && !"Tất cả".equalsIgnoreCase(hd)) {
                ps.setString(idx++, hd);
            }
            if (!dt.isEmpty() && !"Tất cả".equalsIgnoreCase(dt)) {
                ps.setString(idx++, dt);
            }
            if (!actor.isEmpty()) {
                String pattern = "%" + actor + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (tuNgay != null) {
                ps.setDate(idx++, Date.valueOf(tuNgay));
            }
            if (denNgay != null) {
                ps.setDate(idx, Date.valueOf(denNgay));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("ThoiGian");
                    int maTK = rs.getInt("MaTaiKhoan");
                    Integer maTaiKhoan = rs.wasNull() ? null : maTK;
                    list.add(new NhatKyDTO(
                            rs.getInt("MaNhatKy"),
                            maTaiKhoan,
                            rs.getString("VaiTro"),
                            rs.getString("TenDangNhap"),
                            rs.getString("HanhDong"),
                            rs.getString("DoiTuong"),
                            rs.getString("MaDoiTuong"),
                            rs.getString("ChiTietCu"),
                            rs.getString("ChiTietMoi"),
                            ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String> getDistinctValues(String column) {
        List<String> values = new ArrayList<>();
        String col = "HanhDong".equals(column) ? "HanhDong" : "DoiTuong";
        String sql = "SELECT DISTINCT " + col + " FROM NhatKyHeThong ORDER BY " + col + " ASC";
        try (Connection conn = DBConnection.requireConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && !v.trim().isEmpty()) {
                    values.add(v);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return values;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        String t = s.trim();
        return t.length() <= maxLen ? t : t.substring(0, maxLen);
    }

    private String truncateNullable(String s, int maxLen) {
        if (s == null || s.trim().isEmpty()) return null;
        String t = s.trim();
        return t.length() <= maxLen ? t : t.substring(0, maxLen);
    }
}
