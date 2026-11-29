package bus;

import dao.NhatKyDAO;
import dto.NhatKyDTO;
import utils.Session;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class NhatKyBUS {
    private NhatKyDAO nhatKyDAO = new NhatKyDAO();

    public void ghiLog(String hanhDong, String doiTuong, String maDoiTuong, String chiTietCu, String chiTietMoi) {
        int accId = Session.getCurrentAccountId();
        ghiLogWithActor(
                accId > 0 ? accId : null,
                Session.getCurrentRole(),
                Session.getCurrentUsername(),
                hanhDong,
                doiTuong,
                maDoiTuong,
                chiTietCu,
                chiTietMoi
        );
    }

    public void ghiLogWithActor(Integer maTaiKhoan, String vaiTro, String tenDangNhap,
                                String hanhDong, String doiTuong, String maDoiTuong,
                                String chiTietCu, String chiTietMoi) {
        NhatKyDTO dto = new NhatKyDTO();
        dto.setMaTaiKhoan(maTaiKhoan);
        dto.setVaiTro(vaiTro != null ? vaiTro : "System");
        dto.setTenDangNhap(tenDangNhap != null ? tenDangNhap : "system");
        dto.setHanhDong(hanhDong);
        dto.setDoiTuong(doiTuong);
        dto.setMaDoiTuong(maDoiTuong);
        dto.setChiTietCu(chiTietCu);
        dto.setChiTietMoi(chiTietMoi);
        nhatKyDAO.insert(dto);
    }

    public List<NhatKyDTO> search(String hanhDong, String doiTuong, String nguoiThucHien,
                                  LocalDate tuNgay, LocalDate denNgay) {
        if (!Session.isAdmin()) {
            return Collections.emptyList();
        }
        return nhatKyDAO.search(hanhDong, doiTuong, nguoiThucHien, tuNgay, denNgay);
    }

    public List<String> getDanhSachHanhDong() {
        if (!Session.isAdmin()) {
            return Collections.emptyList();
        }
        return nhatKyDAO.getDistinctValues("HanhDong");
    }

    public List<String> getDanhSachDoiTuong() {
        if (!Session.isAdmin()) {
            return Collections.emptyList();
        }
        return nhatKyDAO.getDistinctValues("DoiTuong");
    }
}
