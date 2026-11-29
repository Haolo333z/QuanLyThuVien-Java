package utils;

import dto.DocGiaDTO;
import dto.NhanVienDTO;

public class Session {
    public static NhanVienDTO currentUser = null;
    public static DocGiaDTO currentDocGia = null;

    public static void setCurrentUser(NhanVienDTO user) {
        currentUser = user;
        if (user != null) {
            currentDocGia = null;
        }
    }

    public static NhanVienDTO getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentDocGia(DocGiaDTO docGia) {
        currentDocGia = docGia;
        if (docGia != null) {
            currentUser = null;
        }
    }

    public static DocGiaDTO getCurrentDocGia() {
        return currentDocGia;
    }

    public static int getCurrentMaNV() {
        return currentUser != null ? currentUser.getMaNV() : 0;
    }

    public static int getCurrentMaDocGia() {
        return currentDocGia != null ? currentDocGia.getMaDocGia() : 0;
    }

    public static boolean isAdmin() {
        return currentUser != null && "Admin".equalsIgnoreCase(currentUser.getVaiTro());
    }

    public static boolean isThuThu() {
        return currentUser != null && "ThuThu".equalsIgnoreCase(currentUser.getVaiTro());
    }

    public static boolean hasPermission(String permCode) {
        if (currentUser == null) {
            return false;
        }
        if (isAdmin()) {
            return true;
        }
        return currentUser.hasPermission(permCode);
    }

    public static boolean isStaff() {
        return currentUser != null;
    }

    public static boolean isDocGia() {
        return currentDocGia != null;
    }

    public static String getCurrentRole() {
        if (currentUser != null && currentUser.getVaiTro() != null) {
            return currentUser.getVaiTro();
        }
        if (currentDocGia != null) {
            return "DocGia";
        }
        return "Guest";
    }

    public static String getCurrentUsername() {
        if (currentUser != null) {
            return currentUser.getTenDangNhap() != null ? currentUser.getTenDangNhap() : ("nv" + currentUser.getMaNV());
        }
        if (currentDocGia != null) {
            if (currentDocGia.getTenDangNhap() != null && !currentDocGia.getTenDangNhap().trim().isEmpty()) {
                return currentDocGia.getTenDangNhap();
            }
            return "dg" + currentDocGia.getMaDocGia();
        }
        return "system";
    }

    public static int getCurrentAccountId() {
        if (currentUser != null) {
            return currentUser.getMaNV();
        }
        if (currentDocGia != null) {
            return currentDocGia.getMaDocGia();
        }
        return 0;
    }

    public static boolean isLoggedIn() {
        return currentUser != null || currentDocGia != null;
    }

    public static void clear() {
        currentUser = null;
        currentDocGia = null;
    }
}
