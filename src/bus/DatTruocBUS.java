package bus;

import dao.DatTruocDAO;
import dao.DocGiaDAO;
import dao.SachDAO;
import dto.DatTruocDTO;
import dto.DocGiaDTO;
import dto.NhanVienDTO;
import dto.SachDTO;
import utils.Session;

import java.time.LocalDate;
import java.util.List;

public class DatTruocBUS {
    private DatTruocDAO datTruocDAO = new DatTruocDAO();
    private DocGiaDAO docGiaDAO = new DocGiaDAO();
    private SachDAO sachDAO = new SachDAO();
    private NhatKyBUS nhatKyBUS = new NhatKyBUS();

    public List<DatTruocDTO> search(String keyword, String trangThaiFilter) {
        datTruocDAO.autoExpireHolds();
        return datTruocDAO.search(keyword, trangThaiFilter);
    }

    public List<DatTruocDTO> getByDocGia(int maDocGia, String trangThaiFilter) {
        datTruocDAO.autoExpireHolds();
        return datTruocDAO.getByDocGia(maDocGia, trangThaiFilter);
    }

    public String datTruocSach(int maDocGia, int maSach, int maNV, String ghiChu) {
        boolean isSelfReserve = Session.isDocGia() && Session.getCurrentMaDocGia() == maDocGia;
        if (!isSelfReserve) {
            if (!Session.hasPermission(NhanVienDTO.PERM_MUON_TRA)) {
                return "Bạn không có quyền xử lý đặt trước sách cho độc giả!";
            }
            if (maNV <= 0) {
                return "Không xác định được nhân viên thực hiện! Vui lòng đăng nhập lại.";
            }
        }
        if (maDocGia <= 0 || maSach <= 0) {
            return "Vui lòng chọn đầy đủ Độc giả và Đầu sách!";
        }

        DocGiaDTO dg = docGiaDAO.getById(maDocGia);
        if (dg == null) {
            return "Không tìm thấy thông tin độc giả!";
        }
        if (!dg.isTrangThai()) {
            return "Thẻ độc giả đang bị KHÓA, không thể đặt trước sách!";
        }
        if (dg.getNgayHetHan() != null && dg.getNgayHetHan().isBefore(LocalDate.now())) {
            return "Thẻ độc giả đã HẾT HẠN (" + dg.getNgayHetHan() + "), vui lòng gia hạn thẻ trước!";
        }

        SachDTO sach = sachDAO.getById(maSach);
        if (sach == null) {
            return "Không tìm thấy thông tin đầu sách!";
        }
        if (!sach.isTrangThai()) {
            return "Đầu sách này đã ngừng lưu hành!";
        }
        if (sach.getSoLuongConLai() > 0) {
            return "Đầu sách này hiện vẫn còn " + sach.getSoLuongConLai() + " cuốn trong kho, có thể mượn trực tiếp!";
        }

        if (datTruocDAO.isReaderBorrowingBook(maDocGia, maSach)) {
            return "Độc giả đang mượn cuốn sách này chưa trả, không thể đặt trước thêm!";
        }
        if (datTruocDAO.hasActiveReservation(maDocGia, maSach)) {
            return "Độc giả đã có yêu cầu đặt trước đang chờ / giữ chỗ cho đầu sách này!";
        }

        DatTruocDTO dt = new DatTruocDTO();
        dt.setMaDocGia(maDocGia);
        dt.setMaSach(maSach);
        dt.setMaNV(isSelfReserve ? 0 : maNV);
        dt.setGhiChu(ghiChu);
        if (datTruocDAO.insert(dt)) {
            nhatKyBUS.ghiLog(
                    "Đặt trước sách",
                    "DatTruocSach",
                    "DG=" + maDocGia + ",Sach=" + maSach,
                    null,
                    "Độc giả: " + dg.getHoTen() + " đặt sách: " + sach.getTenSach()
            );
            return "OK";
        }
        return "Đăng ký đặt trước thất bại (kiểm tra bảng DatTruocSach trong CSDL)!";
    }

    public String huyDatTruoc(int maDatTruoc) {
        if (!Session.hasPermission(NhanVienDTO.PERM_MUON_TRA)) {
            return "Bạn không có quyền hủy phiếu đặt trước này!";
        }
        if (maDatTruoc <= 0) {
            return "Vui lòng chọn phiếu đặt trước cần hủy!";
        }
        if (datTruocDAO.cancelReservation(maDatTruoc)) {
            nhatKyBUS.ghiLog("Hủy đặt trước", "DatTruocSach", String.valueOf(maDatTruoc),
                    null, "Nhân viên hủy phiếu đặt trước #" + maDatTruoc);
            return "OK";
        }
        return "Chỉ có thể hủy các đặt trước ở trạng thái 'Đang chờ' hoặc 'Đã có sách'!";
    }

    public String huyDatTruocCuaDocGia(int maDatTruoc, int maDocGia) {
        if (maDatTruoc <= 0 || maDocGia <= 0) {
            return "Vui lòng chọn yêu cầu đặt trước cần hủy!";
        }
        if (datTruocDAO.cancelReservationByReader(maDatTruoc, maDocGia)) {
            nhatKyBUS.ghiLog("Độc giả hủy đặt trước", "DatTruocSach", String.valueOf(maDatTruoc),
                    "Đang chờ", "Đã hủy bởi ĐG #" + maDocGia);
            return "OK";
        }
        return "Chỉ có thể hủy phiếu đặt trước của chính bạn khi còn ở trạng thái 'Đang chờ'!";
    }
}
