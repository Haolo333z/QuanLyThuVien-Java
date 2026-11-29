package dto;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class NhanVienDTO {
    public static final String PERM_THONG_KE = "THONG_KE";
    public static final String PERM_QUAN_LY_SACH = "QUAN_LY_SACH";
    public static final String PERM_QUAN_LY_DOC_GIA = "QUAN_LY_DOC_GIA";
    public static final String PERM_MUON_TRA = "MUON_TRA";
    public static final String ALL_THUTHU_PERMS =
            PERM_THONG_KE + "," + PERM_QUAN_LY_SACH + "," + PERM_QUAN_LY_DOC_GIA + "," + PERM_MUON_TRA;

    private int maNV;
    private String hoTen;
    private String tenDangNhap;
    private String matKhauHash;
    private String vaiTro;
    private String soDienThoai;
    private String email;
    private boolean trangThai;
    private String quyenHan;

    public NhanVienDTO() {
    }

    public NhanVienDTO(int maNV, String hoTen, String tenDangNhap, String matKhauHash,
                       String vaiTro, String soDienThoai, String email, boolean trangThai) {
        this(maNV, hoTen, tenDangNhap, matKhauHash, vaiTro, soDienThoai, email, trangThai,
                "Admin".equalsIgnoreCase(vaiTro) ? "ALL" : ALL_THUTHU_PERMS);
    }

    public NhanVienDTO(int maNV, String hoTen, String tenDangNhap, String matKhauHash,
                       String vaiTro, String soDienThoai, String email, boolean trangThai, String quyenHan) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.tenDangNhap = tenDangNhap;
        this.matKhauHash = matKhauHash;
        this.vaiTro = vaiTro;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.trangThai = trangThai;
        this.quyenHan = quyenHan;
    }

    public int getMaNV() { return maNV; }
    public void setMaNV(int maNV) { this.maNV = maNV; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    public String getQuyenHan() { return quyenHan; }
    public void setQuyenHan(String quyenHan) { this.quyenHan = quyenHan; }

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(vaiTro);
    }

    public String getEffectiveQuyenHan() {
        if (isAdmin()) {
            return ALL_THUTHU_PERMS;
        }
        // Tương thích ngược: tài khoản Thủ thư cũ chưa có QuyenHan (NULL) mặc định có đủ 4 nhiệm vụ
        if (quyenHan == null) {
            return ALL_THUTHU_PERMS;
        }
        if ("ALL".equalsIgnoreCase(quyenHan.trim())) {
            return ALL_THUTHU_PERMS;
        }
        return normalizePermissions(quyenHan);
    }

    public boolean hasPermission(String permCode) {
        if (isAdmin()) {
            return true;
        }
        if (permCode == null || permCode.trim().isEmpty()) {
            return false;
        }
        String target = permCode.trim();
        String eff = getEffectiveQuyenHan();
        if (eff.isEmpty()) {
            return false;
        }
        for (String token : eff.split(",")) {
            if (target.equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }

    public String getQuyenHanDisplay() {
        if (isAdmin()) {
            return "Toàn quyền (Admin)";
        }
        return formatPermissionsDisplay(getEffectiveQuyenHan(), vaiTro);
    }

    public static String normalizePermissions(String raw) {
        if (raw == null) {
            return null;
        }
        Set<String> selected = new LinkedHashSet<>();
        for (String token : raw.split(",")) {
            String t = token.trim().toUpperCase();
            if (PERM_THONG_KE.equals(t) || PERM_QUAN_LY_SACH.equals(t)
                    || PERM_QUAN_LY_DOC_GIA.equals(t) || PERM_MUON_TRA.equals(t)) {
                selected.add(t);
            }
        }
        List<String> ordered = new ArrayList<>();
        if (selected.contains(PERM_THONG_KE)) ordered.add(PERM_THONG_KE);
        if (selected.contains(PERM_QUAN_LY_SACH)) ordered.add(PERM_QUAN_LY_SACH);
        if (selected.contains(PERM_QUAN_LY_DOC_GIA)) ordered.add(PERM_QUAN_LY_DOC_GIA);
        if (selected.contains(PERM_MUON_TRA)) ordered.add(PERM_MUON_TRA);
        return String.join(",", ordered);
    }

    public static String formatPermissionsDisplay(String raw, String vaiTro) {
        if ("Admin".equalsIgnoreCase(vaiTro)) {
            return "Toàn quyền (Admin)";
        }
        String norm = raw == null ? ALL_THUTHU_PERMS : ("ALL".equalsIgnoreCase(raw.trim()) ? ALL_THUTHU_PERMS : normalizePermissions(raw));
        if (norm == null || norm.isEmpty()) {
            return "Chưa phân công";
        }
        List<String> labels = new ArrayList<>();
        for (String token : norm.split(",")) {
            switch (token.trim()) {
                case PERM_THONG_KE: labels.add("Thống kê"); break;
                case PERM_QUAN_LY_SACH: labels.add("Sách"); break;
                case PERM_QUAN_LY_DOC_GIA: labels.add("Độc giả"); break;
                case PERM_MUON_TRA: labels.add("Mượn/Trả"); break;
                default: break;
            }
        }
        if (labels.isEmpty()) {
            return "Chưa phân công";
        }
        if (labels.size() == 4) {
            return "Tất cả (4/4)";
        }
        return String.join(", ", labels);
    }
}