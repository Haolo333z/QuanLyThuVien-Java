package bus;

import dao.NhanVienDAO;
import dto.NhanVienDTO;
import utils.PasswordUtil;
import utils.Session;
import utils.ValidationUtil;

import java.util.List;

public class NhanVienBUS {
    private static final int MIN_PASSWORD_LENGTH = 6;
    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private NhatKyBUS nhatKyBUS = new NhatKyBUS();

    public NhanVienDTO dangNhap(String tenDangNhap, String matKhau) {
        String username = ValidationUtil.safeTrim(tenDangNhap);
        if (username.isEmpty() || matKhau == null || matKhau.isEmpty()) {
            return null;
        }
        NhanVienDTO nv = nhanVienDAO.findActiveByUsername(username);
        if (nv == null || !PasswordUtil.verifyPassword(matKhau, nv.getMatKhauHash())) {
            return null;
        }
        // Tự động nâng cấp mật khẩu cũ dạng plaintext lên PBKDF2 ngay khi đăng nhập thành công
        if (PasswordUtil.needsRehash(nv.getMatKhauHash())) {
            String hashed = PasswordUtil.hashPassword(matKhau);
            if (nhanVienDAO.updateMatKhauHash(nv.getMaNV(), hashed)) {
                nv.setMatKhauHash(hashed);
            }
        }
        return nv;
    }

    public List<NhanVienDTO> getAll() {
        return nhanVienDAO.getAll();
    }

    public List<NhanVienDTO> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return nhanVienDAO.getAll();
        }
        return nhanVienDAO.search(keyword.trim());
    }

    private String validateCommon(NhanVienDTO nv) {
        if (nv == null) {
            return "Thông tin nhân viên không hợp lệ!";
        }
        String hoTen = ValidationUtil.safeTrim(nv.getHoTen());
        String vaiTro = ValidationUtil.safeTrim(nv.getVaiTro());
        String sdt = ValidationUtil.safeTrim(nv.getSoDienThoai());
        String email = ValidationUtil.safeTrim(nv.getEmail());

        if (hoTen.isEmpty()) {
            return "Họ tên nhân viên không được để trống!";
        }
        if (!"Admin".equalsIgnoreCase(vaiTro) && !"ThuThu".equalsIgnoreCase(vaiTro)) {
            return "Vai trò nhân viên không hợp lệ!";
        }
        if (!sdt.isEmpty() && !ValidationUtil.isValidPhone(sdt)) {
            return "Số điện thoại không hợp lệ (phải gồm 10-11 chữ số, bắt đầu bằng số 0)!";
        }
        if (!email.isEmpty() && !ValidationUtil.isValidEmail(email)) {
            return "Địa chỉ Email không đúng định dạng!";
        }

        nv.setHoTen(hoTen);
        nv.setVaiTro("Admin".equalsIgnoreCase(vaiTro) ? "Admin" : "ThuThu");
        nv.setSoDienThoai(sdt);
        nv.setEmail(email);
        return "OK";
    }

    public String addNhanVien(NhanVienDTO nv) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền thêm nhân viên!";
        }
        String check = validateCommon(nv);
        if (!"OK".equals(check)) {
            return check;
        }
        String username = ValidationUtil.safeTrim(nv.getTenDangNhap());
        String rawPass = nv.getMatKhauHash() != null ? nv.getMatKhauHash() : "";

        if (username.isEmpty() || username.contains(" ") || username.length() < 3) {
            return "Tên đăng nhập phải từ 3 ký tự trở lên và không chứa khoảng trắng!";
        }
        if (rawPass.trim().length() < MIN_PASSWORD_LENGTH) {
            return "Mật khẩu phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự!";
        }
        if (nhanVienDAO.isUsernameExists(username)) {
            return "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!";
        }

        nv.setTenDangNhap(username);
        nv.setMatKhauHash(PasswordUtil.hashPassword(rawPass));
        nv.setTrangThai(true);
        if ("Admin".equalsIgnoreCase(nv.getVaiTro())) {
            nv.setQuyenHan("ALL");
        } else {
            nv.setQuyenHan(nv.getQuyenHan() == null ? "" : NhanVienDTO.normalizePermissions(nv.getQuyenHan()));
        }
        boolean ok = nhanVienDAO.insert(nv);
        if (ok) {
            nhatKyBUS.ghiLog("Tạo nhân viên", "NhanVien", username,
                    null, "Họ tên: " + nv.getHoTen() + ", Vai trò: " + nv.getVaiTro()
                            + ", Nhiệm vụ: " + nv.getQuyenHanDisplay());
            return "OK";
        }
        String err = nhanVienDAO.getLastError();
        return "Thêm nhân viên thất bại!" + (err != null && !err.isEmpty() ? " (" + err + ")" : "");
    }

    public String updateNhanVien(NhanVienDTO nv) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền cập nhật nhân viên!";
        }
        if (nv == null || nv.getMaNV() <= 0) {
            return "Vui lòng chọn nhân viên cần cập nhật!";
        }
        String check = validateCommon(nv);
        if (!"OK".equals(check)) {
            return check;
        }

        NhanVienDTO existing = nhanVienDAO.getById(nv.getMaNV());
        if (existing == null) {
            return "Không tìm thấy nhân viên trong hệ thống!";
        }
        // Không cho phép đổi trạng thái qua nút Cập nhật; mọi khóa/mở khóa đi qua toggleTrangThai()
        nv.setTrangThai(existing.isTrangThai());

        boolean wasActiveAdmin = "Admin".equalsIgnoreCase(existing.getVaiTro()) && existing.isTrangThai();
        boolean willStayActiveAdmin = "Admin".equalsIgnoreCase(nv.getVaiTro()) && existing.isTrangThai();
        if (wasActiveAdmin && !willStayActiveAdmin && nhanVienDAO.countActiveAdmins() <= 1) {
            return "Không thể hạ quyền tài khoản Admin hoạt động cuối cùng!";
        }

        if ("Admin".equalsIgnoreCase(nv.getVaiTro())) {
            nv.setQuyenHan("ALL");
        } else if (nv.getQuyenHan() != null) {
            nv.setQuyenHan(NhanVienDTO.normalizePermissions(nv.getQuyenHan()));
        } else {
            nv.setQuyenHan(existing.getQuyenHan());
        }

        String oldSummary = "Họ tên: " + existing.getHoTen() + ", Vai trò: " + existing.getVaiTro()
                + ", Nhiệm vụ: " + existing.getQuyenHanDisplay();
        String newSummary = "Họ tên: " + nv.getHoTen() + ", Vai trò: " + nv.getVaiTro()
                + ", Nhiệm vụ: " + nv.getQuyenHanDisplay();

        String newPass = nv.getMatKhauHash() != null ? nv.getMatKhauHash() : "";
        boolean ok;
        if (!newPass.isEmpty()) {
            if (newPass.trim().length() < MIN_PASSWORD_LENGTH) {
                return "Mật khẩu mới phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự!";
            }
            nv.setMatKhauHash(PasswordUtil.hashPassword(newPass));
            ok = nhanVienDAO.update(nv);
            newSummary += " (Có đặt lại mật khẩu)";
        } else {
            ok = nhanVienDAO.updateWithoutPassword(nv);
        }
        if (ok) {
            if (Session.getCurrentMaNV() == nv.getMaNV() && Session.getCurrentUser() != null) {
                Session.getCurrentUser().setHoTen(nv.getHoTen());
                Session.getCurrentUser().setVaiTro(nv.getVaiTro());
                Session.getCurrentUser().setQuyenHan(nv.getQuyenHan());
            }
            nhatKyBUS.ghiLog("Cập nhật nhân viên", "NhanVien", String.valueOf(nv.getMaNV()),
                    oldSummary, newSummary);
            return "OK";
        }
        String err = nhanVienDAO.getLastError();
        return "Cập nhật nhân viên thất bại!" + (err != null && !err.isEmpty() ? " (" + err + ")" : "");
    }

    public String updateQuyenHan(int maNV, String quyenHanMoi) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền phân công nhiệm vụ nhân viên!";
        }
        if (maNV <= 0) {
            return "Vui lòng chọn nhân viên trong bảng để phân quyền!";
        }
        NhanVienDTO existing = nhanVienDAO.getById(maNV);
        if (existing == null) {
            return "Không tìm thấy nhân viên trong hệ thống!";
        }
        if ("Admin".equalsIgnoreCase(existing.getVaiTro())) {
            return "Tài khoản Admin luôn có toàn quyền hệ thống, không thể giới hạn nhiệm vụ!";
        }

        String normalized = NhanVienDTO.normalizePermissions(quyenHanMoi != null ? quyenHanMoi : "");
        if (nhanVienDAO.updateQuyenHan(maNV, normalized)) {
            if (Session.getCurrentMaNV() == maNV && Session.getCurrentUser() != null) {
                Session.getCurrentUser().setQuyenHan(normalized);
            }
            nhatKyBUS.ghiLog(
                    "Phân công nhiệm vụ",
                    "NhanVien",
                    String.valueOf(maNV),
                    existing.getTenDangNhap() + ": " + existing.getQuyenHanDisplay(),
                    existing.getTenDangNhap() + ": " + NhanVienDTO.formatPermissionsDisplay(normalized, existing.getVaiTro())
            );
            return "OK";
        }
        String err = nhanVienDAO.getLastError();
        return "Lưu phân quyền thất bại!" + (err != null && !err.isEmpty() ? " (" + err + ")" : "");
    }

    public String toggleTrangThai(int maNV, boolean trangThaiMoi) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền khóa/mở khóa nhân viên!";
        }
        if (maNV <= 0) {
            return "Vui lòng chọn nhân viên hợp lệ!";
        }
        if (Session.getCurrentMaNV() == maNV && !trangThaiMoi) {
            return "Không thể tự khóa tài khoản đang đăng nhập!";
        }
        NhanVienDTO existing = nhanVienDAO.getById(maNV);
        if (!trangThaiMoi && existing != null && "Admin".equalsIgnoreCase(existing.getVaiTro())
                && existing.isTrangThai() && nhanVienDAO.countActiveAdmins() <= 1) {
            return "Không thể khóa tài khoản Admin hoạt động cuối cùng!";
        }
        if (nhanVienDAO.updateTrangThai(maNV, trangThaiMoi)) {
            nhatKyBUS.ghiLog(
                    "Khóa / Mở khóa nhân viên",
                    "NhanVien",
                    String.valueOf(maNV),
                    "Trạng thái: " + (!trangThaiMoi ? "Hoạt động" : "Đã khóa"),
                    "Trạng thái: " + (trangThaiMoi ? "Hoạt động" : "Đã khóa")
            );
            return "OK";
        }
        return "Cập nhật trạng thái thất bại!";
    }

    public String doiMatKhau(int maNV, String matKhauCu, String matKhauMoi, String xacNhanMoi) {
        if (maNV <= 0) {
            return "Phiên đăng nhập không hợp lệ!";
        }
        if (matKhauCu == null || matKhauCu.isEmpty()
                || matKhauMoi == null || matKhauMoi.isEmpty()
                || xacNhanMoi == null || xacNhanMoi.isEmpty()) {
            return "Vui lòng nhập đầy đủ mật khẩu hiện tại, mật khẩu mới và xác nhận!";
        }
        if (matKhauMoi.trim().length() < MIN_PASSWORD_LENGTH) {
            return "Mật khẩu mới phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự!";
        }
        if (!matKhauMoi.equals(xacNhanMoi)) {
            return "Xác nhận mật khẩu mới không khớp!";
        }
        if (matKhauMoi.equals(matKhauCu)) {
            return "Mật khẩu mới phải khác mật khẩu hiện tại!";
        }

        NhanVienDTO nv = nhanVienDAO.getById(maNV);
        if (nv == null || !nv.isTrangThai()) {
            return "Tài khoản không tồn tại hoặc đã bị khóa!";
        }
        if (!PasswordUtil.verifyPassword(matKhauCu, nv.getMatKhauHash())) {
            return "Mật khẩu hiện tại không chính xác!";
        }

        String newHash = PasswordUtil.hashPassword(matKhauMoi);
        if (nhanVienDAO.updateMatKhauHash(maNV, newHash)) {
            if (Session.getCurrentMaNV() == maNV && Session.getCurrentUser() != null) {
                Session.getCurrentUser().setMatKhauHash(newHash);
            }
            return "OK";
        }
        return "Đổi mật khẩu thất bại!";
    }
}