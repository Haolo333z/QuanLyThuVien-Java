package dto;

import java.time.LocalDateTime;

public class NhatKyDTO {
    private int maNhatKy;
    private Integer maTaiKhoan;
    private String vaiTro;
    private String tenDangNhap;
    private String hanhDong;
    private String doiTuong;
    private String maDoiTuong;
    private String chiTietCu;
    private String chiTietMoi;
    private LocalDateTime thoiGian;

    public NhatKyDTO() {
    }

    public NhatKyDTO(int maNhatKy, Integer maTaiKhoan, String vaiTro, String tenDangNhap,
                     String hanhDong, String doiTuong, String maDoiTuong,
                     String chiTietCu, String chiTietMoi, LocalDateTime thoiGian) {
        this.maNhatKy = maNhatKy;
        this.maTaiKhoan = maTaiKhoan;
        this.vaiTro = vaiTro;
        this.tenDangNhap = tenDangNhap;
        this.hanhDong = hanhDong;
        this.doiTuong = doiTuong;
        this.maDoiTuong = maDoiTuong;
        this.chiTietCu = chiTietCu;
        this.chiTietMoi = chiTietMoi;
        this.thoiGian = thoiGian;
    }

    public int getMaNhatKy() { return maNhatKy; }
    public void setMaNhatKy(int maNhatKy) { this.maNhatKy = maNhatKy; }

    public Integer getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(Integer maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getHanhDong() { return hanhDong; }
    public void setHanhDong(String hanhDong) { this.hanhDong = hanhDong; }

    public String getDoiTuong() { return doiTuong; }
    public void setDoiTuong(String doiTuong) { this.doiTuong = doiTuong; }

    public String getMaDoiTuong() { return maDoiTuong; }
    public void setMaDoiTuong(String maDoiTuong) { this.maDoiTuong = maDoiTuong; }

    public String getChiTietCu() { return chiTietCu; }
    public void setChiTietCu(String chiTietCu) { this.chiTietCu = chiTietCu; }

    public String getChiTietMoi() { return chiTietMoi; }
    public void setChiTietMoi(String chiTietMoi) { this.chiTietMoi = chiTietMoi; }

    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }
}
