package bus;

import dao.DocGiaDAO;
import dto.DocGiaDTO;
import dto.NhanVienDTO;
import utils.PasswordUtil;
import utils.Session;
import utils.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

public class DocGiaBUS {
    private static final int MIN_PASSWORD_LENGTH = 6;
    private DocGiaDAO docGiaDAO = new DocGiaDAO();
    private NhatKyBUS nhatKyBUS = new NhatKyBUS();

    public List<DocGiaDTO> getAll() {
        return docGiaDAO.getAll();
    }

    public List<DocGiaDTO> getDocGiaHopLe() {
        return docGiaDAO.getDocGiaHopLeMuon();
    }

    public DocGiaDTO getById(int maDocGia) {
        return docGiaDAO.getById(maDocGia);
    }

    public List<DocGiaDTO> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return docGiaDAO.getAll();
        }
        return docGiaDAO.search(keyword.trim());
    }

    public DocGiaDTO dangNhap(String taiKhoan, String matKhau) {
        String cleanUser = ValidationUtil.safeTrim(taiKhoan);
        if (cleanUser.isEmpty() || matKhau == null || matKhau.isEmpty()) {
            return null;
        }
        DocGiaDTO dg = docGiaDAO.findActiveForLogin(cleanUser);
        if (dg == null || !PasswordUtil.verifyPassword(matKhau, dg.getMatKhauHash())) {
            return null;
        }
        if (PasswordUtil.needsRehash(dg.getMatKhauHash())) {
            String hashed = PasswordUtil.hashPassword(matKhau);
            if (docGiaDAO.updateMatKhauHash(dg.getMaDocGia(), hashed)) {
                dg.setMatKhauHash(hashed);
            }
        }
        return dg;
    }

    private String validateAndPrepare(DocGiaDTO dg, boolean isUpdate) {
        if (dg == null) {
            return "Thông tin độc giả không hợp lệ!";
        }
        String hoTen = ValidationUtil.safeTrim(dg.getHoTen());
        String sdt = ValidationUtil.safeTrim(dg.getSoDienThoai());
        String email = ValidationUtil.safeTrim(dg.getEmail());
        String diaChi = ValidationUtil.safeTrim(dg.getDiaChi());

        if (hoTen.isEmpty() || sdt.isEmpty()) {
            return "Vui lòng nhập đầy đủ Họ tên và Số điện thoại!";
        }
        if (!ValidationUtil.isValidPhone(sdt)) {
            return "Số điện thoại không hợp lệ (phải gồm 10-11 chữ số, bắt đầu bằng số 0)!";
        }
        if (!email.isEmpty() && !ValidationUtil.isValidEmail(email)) {
            return "Địa chỉ Email không đúng định dạng!";
        }
        if (dg.getNgaySinh() != null && dg.getNgaySinh().isAfter(LocalDate.now())) {
            return "Ngày sinh không được lớn hơn ngày hiện tại!";
        }

        dg.setHoTen(hoTen);
        dg.setSoDienThoai(sdt);
        dg.setEmail(email);
        dg.setDiaChi(diaChi);

        int excludeId = isUpdate ? dg.getMaDocGia() : 0;
        DocGiaDTO existing = docGiaDAO.findByPhoneOrEmail(sdt, email, excludeId);
        if (existing != null) {
            if (isUpdate) {
                return "Số điện thoại hoặc email này đã thuộc về độc giả khác (Mã ĐG: "
                        + existing.getMaDocGia() + " - " + existing.getHoTen() + ")!";
            }
            if (existing.isTrangThai()) {
                return "Số điện thoại hoặc email này đã có thẻ đang hoạt động (Mã ĐG: "
                        + existing.getMaDocGia() + " - " + existing.getHoTen()
                        + "). Vui lòng dùng chức năng Gia hạn hoặc Cập nhật!";
            }
            return "Số điện thoại hoặc email này đã có thẻ đang bị KHÓA (Mã ĐG: "
                    + existing.getMaDocGia() + " - " + existing.getHoTen()
                    + "). Vui lòng mở khóa thẻ cũ thay vì lập thẻ mới!";
        }
        return "OK";
    }

    public String addDocGia(DocGiaDTO dg) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA)) {
            return "Bạn không có quyền thực hiện nghiệp vụ Quản lý Độc giả!";
        }
        String check = validateAndPrepare(dg, false);
        if (!"OK".equals(check)) {
            return check;
        }

        LocalDate today = LocalDate.now();
        dg.setNgayLapThe(today);
        dg.setNgayHetHan(today.plusYears(1)); // Tự động +1 năm
        dg.setTrangThai(true);
        if (dg.getMatKhauHash() == null || dg.getMatKhauHash().isEmpty()) {
            dg.setMatKhauHash(PasswordUtil.hashPassword("123456"));
        }

        boolean ok = docGiaDAO.insert(dg);
        if (ok) {
            nhatKyBUS.ghiLog("Tạo thẻ độc giả", "DocGia", String.valueOf(dg.getMaDocGia()),
                    null, "Họ tên: " + dg.getHoTen() + ", TK: " + dg.getTenDangNhap() + ", Hạn: " + dg.getNgayHetHan());
            return "OK";
        }
        return "Thêm độc giả thất bại!";
    }

    public String updateDocGia(DocGiaDTO dg) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA)) {
            return "Bạn không có quyền thực hiện nghiệp vụ Quản lý Độc giả!";
        }
        if (dg == null || dg.getMaDocGia() <= 0) {
            return "Vui lòng chọn độc giả cần cập nhật!";
        }
        DocGiaDTO oldDg = docGiaDAO.getById(dg.getMaDocGia());
        if (oldDg == null) {
            return "Không tìm thấy thông tin độc giả trong hệ thống!";
        }
        // Không cho phép đổi trạng thái qua nút Cập nhật; bắt buộc thao tác qua Khóa / Mở khóa
        dg.setTrangThai(oldDg.isTrangThai());

        String check = validateAndPrepare(dg, true);
        if (!"OK".equals(check)) {
            return check;
        }
        boolean ok = docGiaDAO.update(dg);
        if (ok) {
            nhatKyBUS.ghiLog(
                    "Cập nhật độc giả",
                    "DocGia",
                    String.valueOf(dg.getMaDocGia()),
                    "Tên: " + oldDg.getHoTen() + ", SĐT: " + oldDg.getSoDienThoai(),
                    "Tên: " + dg.getHoTen() + ", SĐT: " + dg.getSoDienThoai()
            );
            return "OK";
        }
        return "Cập nhật độc giả thất bại!";
    }

    public String giaHanThe(int maDocGia, LocalDate ngayHetHanHienTai) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA)) {
            return "Bạn không có quyền gia hạn thẻ độc giả!";
        }
        if (maDocGia <= 0) {
            return "Vui lòng chọn độc giả cần gia hạn!";
        }
        LocalDate today = LocalDate.now();
        LocalDate baseDate = (ngayHetHanHienTai == null || ngayHetHanHienTai.isBefore(today))
                ? today
                : ngayHetHanHienTai;
        LocalDate ngayMoi = baseDate.plusYears(1);
        if (docGiaDAO.giaHanThe(maDocGia, ngayMoi)) {
            nhatKyBUS.ghiLog("Gia hạn thẻ độc giả", "DocGia", String.valueOf(maDocGia),
                    "Hạn cũ: " + (ngayHetHanHienTai != null ? ngayHetHanHienTai : "-"),
                    "Hạn mới: " + ngayMoi);
            return "OK:" + ngayMoi;
        }
        return "Gia hạn thẻ thất bại!";
    }

    public boolean toggleTrangThai(int maDocGia, boolean trangThaiMoi) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA)) {
            return false;
        }
        boolean ok = docGiaDAO.updateTrangThai(maDocGia, trangThaiMoi);
        if (ok) {
            nhatKyBUS.ghiLog(
                    "Khóa / Mở khóa độc giả",
                    "DocGia",
                    String.valueOf(maDocGia),
                    "Trạng thái: " + (!trangThaiMoi ? "Hoạt động" : "Đã khóa"),
                    "Trạng thái: " + (trangThaiMoi ? "Hoạt động" : "Đã khóa")
            );
        }
        return ok;
    }

    public String resetMatKhauMacDinh(int maDocGia) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA)) {
            return "Bạn không có quyền đặt lại mật khẩu độc giả!";
        }
        if (maDocGia <= 0) {
            return "Vui lòng chọn độc giả!";
        }
        String newHash = PasswordUtil.hashPassword("123456");
        if (docGiaDAO.updateMatKhauHash(maDocGia, newHash)) {
            nhatKyBUS.ghiLog("Đặt lại mật khẩu độc giả", "DocGia", String.valueOf(maDocGia),
                    null, "Đặt lại mật khẩu về mặc định (123456)");
            return "OK";
        }
        return "Đặt lại mật khẩu thất bại!";
    }

    public String doiMatKhau(int maDocGia, String matKhauCu, String matKhauMoi, String xacNhanMoi) {
        if (maDocGia <= 0) {
            return "Phiên đăng nhập độc giả không hợp lệ!";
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

        DocGiaDTO dg = docGiaDAO.getById(maDocGia);
        if (dg == null || !dg.isTrangThai()) {
            return "Thẻ độc giả không tồn tại hoặc đã bị khóa!";
        }
        if (!PasswordUtil.verifyPassword(matKhauCu, dg.getMatKhauHash())) {
            return "Mật khẩu hiện tại không chính xác!";
        }

        String newHash = PasswordUtil.hashPassword(matKhauMoi);
        if (docGiaDAO.updateMatKhauHash(maDocGia, newHash)) {
            if (Session.getCurrentMaDocGia() == maDocGia && Session.getCurrentDocGia() != null) {
                Session.getCurrentDocGia().setMatKhauHash(newHash);
            }
            nhatKyBUS.ghiLog("Đổi mật khẩu độc giả", "DocGia", String.valueOf(maDocGia),
                    null, "Độc giả tự đổi mật khẩu cổng thư viện");
            return "OK";
        }
        return "Đổi mật khẩu thất bại!";
    }
}
