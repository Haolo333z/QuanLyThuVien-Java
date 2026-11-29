package bus;

import dao.SachDAO;
import dao.TheLoaiDAO;
import dto.LichSuKhoDTO;
import dto.NhanVienDTO;
import dto.SachDTO;
import dto.TheLoaiDTO;
import utils.Session;

import java.time.Year;
import java.util.List;

public class SachBUS {
    private SachDAO sachDAO = new SachDAO();
    private TheLoaiDAO theLoaiDAO = new TheLoaiDAO();
    private NhatKyBUS nhatKyBUS = new NhatKyBUS();

    public List<TheLoaiDTO> getAllTheLoai() {
        return theLoaiDAO.getAll();
    }

    public String addTheLoai(String tenTheLoai, String moTa) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH)) {
            return "Bạn không có quyền thực hiện nghiệp vụ Quản lý Sách!";
        }
        if (tenTheLoai == null || tenTheLoai.trim().isEmpty()) {
            return "Tên thể loại không được để trống!";
        }
        return theLoaiDAO.insert(new TheLoaiDTO(0, tenTheLoai.trim(), moTa != null ? moTa.trim() : ""))
                ? "OK" : "Thêm thể loại thất bại (có thể tên thể loại đã tồn tại)!";
    }

    public List<SachDTO> getAllSach() {
        return sachDAO.getAll();
    }

    public List<SachDTO> searchSach(String keyword, int maTheLoai) {
        return sachDAO.search(keyword, maTheLoai);
    }

    private String validateSach(SachDTO s) {
        String tenSach = s.getTenSach() != null ? s.getTenSach().trim() : "";
        String tacGia = s.getTacGia() != null ? s.getTacGia().trim() : "";
        String nxb = s.getNhaXuatBan() != null ? s.getNhaXuatBan().trim() : "";
        String isbn = s.getIsbn() != null ? s.getIsbn().trim() : "";
        String viTriKe = s.getViTriKe() != null ? s.getViTriKe().trim() : "";

        if (tenSach.isEmpty() || tacGia.isEmpty()) {
            return "Vui lòng nhập đầy đủ Tên sách và Tác giả!";
        }
        if (tenSach.length() > 200) {
            return "Tên sách không được vượt quá 200 ký tự!";
        }
        if (tacGia.length() > 100) {
            return "Tên tác giả không được vượt quá 100 ký tự!";
        }
        if (nxb.length() > 100) {
            return "Nhà xuất bản không được vượt quá 100 ký tự!";
        }
        if (isbn.length() > 20) {
            return "Mã ISBN không được vượt quá 20 ký tự!";
        }
        if (viTriKe.length() > 50) {
            return "Vị trí kệ không được vượt quá 50 ký tự!";
        }

        s.setTenSach(tenSach);
        s.setTacGia(tacGia);
        s.setNhaXuatBan(nxb);
        s.setIsbn(isbn);
        s.setViTriKe(viTriKe);

        int currentYear = Year.now().getValue();
        if (s.getNamXuatBan() < 1900 || s.getNamXuatBan() > currentYear) {
            return "Năm xuất bản phải từ 1900 đến " + currentYear + "!";
        }
        if (s.getSoLuongTong() < 0 || s.getSoLuongConLai() < 0 || s.getSoLuongThanhLy() < 0) {
            return "Số lượng tổng, số lượng còn lại và số lượng thanh lý không được âm!";
        }
        if (s.getSoLuongConLai() > s.getSoLuongTong()) {
            return "Số lượng còn lại không được lớn hơn số lượng tổng!";
        }
        if (s.getSoLuongConLai() + s.getSoLuongThanhLy() > s.getSoLuongTong()) {
            return "Tổng số lượng còn lại và đã thanh lý không được lớn hơn số lượng tổng!";
        }
        if (!isbn.isEmpty() && sachDAO.isIsbnExists(isbn, s.getMaSach())) {
            return "Mã ISBN này đã tồn tại trong hệ thống!";
        }
        return "OK";
    }

    public String addSach(SachDTO s) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH)) {
            return "Bạn không có quyền thêm đầu sách mới!";
        }
        if (s == null) {
            return "Thông tin đầu sách không hợp lệ!";
        }
        if (s.getSoLuongTong() <= 0) {
            return "Số lượng tổng khi thêm đầu sách mới phải lớn hơn 0!";
        }
        // Khi thêm mới, số lượng còn lại mặc định bằng số lượng tổng, chưa có thanh lý, trạng thái mặc định Lưu hành
        s.setSoLuongConLai(s.getSoLuongTong());
        s.setSoLuongThanhLy(0);
        s.setTrangThai(true);
        if (s.getTinhTrangSach() == null || s.getTinhTrangSach().trim().isEmpty()) {
            s.setTinhTrangSach("Bình thường");
        }
        String check = validateSach(s);
        if (!"OK".equals(check)) return check;
        boolean ok = sachDAO.insert(s, Session.getCurrentMaNV());
        if (ok) {
            nhatKyBUS.ghiLog("Thêm sách mới", "Sach",
                    s.getIsbn() != null && !s.getIsbn().isEmpty() ? s.getIsbn() : s.getTenSach(),
                    null,
                    "Tên: " + s.getTenSach() + ", Tổng: " + s.getSoLuongTong());
            return "OK";
        }
        String detail = sachDAO.getLastError();
        return "Thêm sách thất bại!" + (detail != null && !detail.isEmpty() ? "\nChi tiết SQL: " + detail : "");
    }

    public String updateSach(SachDTO s) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH)) {
            return "Bạn không có quyền cập nhật thông tin sách!";
        }
        if (s == null || s.getMaSach() <= 0) {
            return "Vui lòng chọn đầu sách cần cập nhật!";
        }
        SachDTO existing = sachDAO.getById(s.getMaSach());
        if (existing == null) {
            return "Không tìm thấy thông tin đầu sách trong hệ thống!";
        }
        // Khóa sửa tay tồn kho & trạng thái lưu hành: giữ nguyên từ CSDL
        s.setSoLuongTong(existing.getSoLuongTong());
        s.setSoLuongConLai(existing.getSoLuongConLai());
        s.setSoLuongThanhLy(existing.getSoLuongThanhLy());
        s.setTrangThai(existing.isTrangThai());

        if (s.getTinhTrangSach() == null || s.getTinhTrangSach().trim().isEmpty()) {
            s.setTinhTrangSach("Bình thường");
        }
        String check = validateSach(s);
        if (!"OK".equals(check)) return check;
        boolean ok = sachDAO.update(s);
        if (ok) {
            nhatKyBUS.ghiLog("Cập nhật sách", "Sach", String.valueOf(s.getMaSach()), null,
                    "Tên: " + s.getTenSach() + ", Kệ: " + s.getViTriKe() + ", Tình trạng: " + s.getTinhTrangSach());
            return "OK";
        }
        String detail = sachDAO.getLastError();
        return "Cập nhật sách thất bại!" + (detail != null && !detail.isEmpty() ? "\nChi tiết SQL: " + detail : "");
    }

    public boolean toggleTrangThai(int maSach, boolean trangThaiMoi) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH)) {
            return false;
        }
        boolean ok = sachDAO.updateTrangThai(maSach, trangThaiMoi);
        if (ok) {
            nhatKyBUS.ghiLog(
                    "Ẩn / Hiện sách",
                    "Sach",
                    String.valueOf(maSach),
                    "Trạng thái: " + (!trangThaiMoi ? "Lưu hành" : "Đã ẩn"),
                    "Trạng thái: " + (trangThaiMoi ? "Lưu hành" : "Đã ẩn")
            );
        }
        return ok;
    }

    public String nhapThemSach(int maSach, int soLuongThem, String ghiChu) {
        if (!Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH)) {
            return "Bạn không có quyền nhập thêm sách vào kho!";
        }
        if (Session.getCurrentMaNV() <= 0) {
            return "Không xác định được nhân viên thực hiện! Vui lòng đăng nhập lại.";
        }
        if (maSach <= 0) {
            return "Vui lòng chọn đầu sách cần nhập thêm!";
        }
        if (soLuongThem <= 0) {
            return "Số lượng nhập thêm phải lớn hơn 0!";
        }
        SachDTO target = sachDAO.getById(maSach);
        if (target == null) {
            return "Không tìm thấy thông tin đầu sách!";
        }
        String cleanNote = (ghiChu != null && !ghiChu.trim().isEmpty()) ? ghiChu.trim() : "Nhập bổ sung kho";
        boolean ok = sachDAO.nhapThemSachTransaction(maSach, soLuongThem, Session.getCurrentMaNV(), cleanNote);
        if (ok) {
            nhatKyBUS.ghiLog(
                    "Nhập kho sách",
                    "Sach",
                    String.valueOf(maSach),
                    "Tổng=" + target.getSoLuongTong() + ", Còn=" + target.getSoLuongConLai(),
                    "Nhập +" + soLuongThem + " (" + cleanNote + ")"
            );
            return "OK";
        }
        return "Nhập thêm kho thất bại (kiểm tra bảng LichSuKhoSach trong CSDL)!";
    }

    public String thanhLySach(int maSach, int soLuongThanhLy, String tinhTrangMoi) {
        return thanhLySach(maSach, soLuongThanhLy, tinhTrangMoi, "Thanh lý sách từ kho");
    }

    public String thanhLySach(int maSach, int soLuongThanhLy, String tinhTrangMoi, String ghiChu) {
        if (!Session.isAdmin()) {
            return "Chỉ Quản trị viên (Admin) mới có quyền thanh lý sách!";
        }
        if (maSach <= 0) {
            return "Vui lòng chọn đầu sách cần thanh lý!";
        }
        if (soLuongThanhLy <= 0) {
            return "Số lượng thanh lý phải lớn hơn 0!";
        }
        SachDTO target = sachDAO.getById(maSach);
        if (target == null) {
            return "Không tìm thấy thông tin đầu sách!";
        }
        if (soLuongThanhLy > target.getSoLuongConLai()) {
            return "Số lượng thanh lý (" + soLuongThanhLy + ") vượt quá số lượng sách đang còn trong kho (" + target.getSoLuongConLai() + ")!";
        }

        String tt = (tinhTrangMoi != null && !tinhTrangMoi.trim().isEmpty())
                ? tinhTrangMoi.trim()
                : "Thanh lý";
        String cleanNote = (ghiChu != null && !ghiChu.trim().isEmpty()) ? ghiChu.trim() : "Thanh lý sách từ kho";
        boolean ok = sachDAO.thanhLySach(maSach, soLuongThanhLy, tt, Session.getCurrentMaNV(), cleanNote);
        if (ok) {
            nhatKyBUS.ghiLog(
                    "Thanh lý sách",
                    "Sach",
                    String.valueOf(maSach),
                    "Còn=" + target.getSoLuongConLai() + ", ĐãTL=" + target.getSoLuongThanhLy(),
                    "Thanh lý -" + soLuongThanhLy + " (" + cleanNote + ")"
            );
            return "OK";
        }
        return "Thanh lý sách thất bại (kiểm tra lại số lượng còn lại hoặc bảng LichSuKhoSach)!";
    }

    public List<LichSuKhoDTO> getLichSuKho(int maSachFilter, String loaiFilter) {
        return sachDAO.getLichSuKho(maSachFilter, loaiFilter);
    }
}