-- Script nâng cấp đồng bộ schema cho database LibraryManagementDB đã tạo trước đó
USE LibraryManagementDB;
GO

-- 1. Đồng bộ bảng Sach (thêm SoLuongThanhLy, TinhTrangSach và cập nhật CHECK số lượng)
IF COL_LENGTH('dbo.Sach', 'SoLuongThanhLy') IS NULL
BEGIN
    ALTER TABLE dbo.Sach
    ADD SoLuongThanhLy INT NOT NULL CONSTRAINT DF_Sach_SoLuongThanhLy DEFAULT 0 WITH VALUES;
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_Sach_SoLuongThanhLy' AND parent_object_id = OBJECT_ID('dbo.Sach'))
BEGIN
    ALTER TABLE dbo.Sach ADD CONSTRAINT CK_Sach_SoLuongThanhLy CHECK (SoLuongThanhLy >= 0);
END
GO

IF COL_LENGTH('dbo.Sach', 'TinhTrangSach') IS NULL
BEGIN
    ALTER TABLE dbo.Sach
    ADD TinhTrangSach NVARCHAR(50) NOT NULL CONSTRAINT DF_Sach_TinhTrangSach DEFAULT N'Bình thường' WITH VALUES;
END
GO

IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_Sach_SoLuong' AND parent_object_id = OBJECT_ID('dbo.Sach'))
BEGIN
    ALTER TABLE dbo.Sach DROP CONSTRAINT CK_Sach_SoLuong;
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.Sach WHERE SoLuongConLai + SoLuongThanhLy > SoLuongTong)
BEGIN
    ALTER TABLE dbo.Sach ADD CONSTRAINT CK_Sach_SoLuong CHECK (SoLuongConLai + SoLuongThanhLy <= SoLuongTong);
END
ELSE
BEGIN
    ALTER TABLE dbo.Sach ADD CONSTRAINT CK_Sach_SoLuong CHECK (SoLuongConLai <= SoLuongTong);
END
GO

-- 2. Đồng bộ bảng PhieuMuon (thêm SoLanGiaHan)
IF COL_LENGTH('dbo.PhieuMuon', 'SoLanGiaHan') IS NULL
BEGIN
    ALTER TABLE dbo.PhieuMuon
    ADD SoLanGiaHan INT NOT NULL CONSTRAINT DF_PhieuMuon_SoLanGiaHan DEFAULT 0 WITH VALUES;
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_PhieuMuon_SoLanGiaHan' AND parent_object_id = OBJECT_ID('dbo.PhieuMuon'))
BEGIN
    ALTER TABLE dbo.PhieuMuon ADD CONSTRAINT CK_PhieuMuon_SoLanGiaHan CHECK (SoLanGiaHan >= 0);
END
GO

-- 3. Tạo bảng QuyDinh nếu chưa tồn tại và chèn dữ liệu mặc định
IF OBJECT_ID('dbo.QuyDinh', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.QuyDinh (
        MaQuyDinh INT IDENTITY(1,1) PRIMARY KEY,
        SoNgayMuonMacDinh INT NOT NULL CHECK (SoNgayMuonMacDinh > 0),
        SoNgayGiaHanMacDinh INT NOT NULL CHECK (SoNgayGiaHanMacDinh > 0),
        SoLanGiaHanToiDa INT NOT NULL CHECK (SoLanGiaHanToiDa >= 0),
        SoSachToiDa INT NOT NULL CHECK (SoSachToiDa > 0),
        PhatTreMoiNgay BIGINT NOT NULL CHECK (PhatTreMoiNgay >= 0),
        PhatHuHong BIGINT NOT NULL CHECK (PhatHuHong >= 0),
        PhatMatSach BIGINT NOT NULL CHECK (PhatMatSach >= 0)
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.QuyDinh)
BEGIN
    INSERT INTO dbo.QuyDinh (SoNgayMuonMacDinh, SoNgayGiaHanMacDinh, SoLanGiaHanToiDa, SoSachToiDa, PhatTreMoiNgay, PhatHuHong, PhatMatSach)
    VALUES (14, 7, 1, 5, 5000, 50000, 150000);
END
GO

-- 4. Tạo bảng LichSuKhoSach nếu chưa tồn tại
IF OBJECT_ID('dbo.LichSuKhoSach', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.LichSuKhoSach (
        MaLichSu INT IDENTITY(1,1) PRIMARY KEY,
        MaSach INT NOT NULL FOREIGN KEY REFERENCES dbo.Sach(MaSach),
        MaNV INT NOT NULL FOREIGN KEY REFERENCES dbo.NhanVien(MaNV),
        LoaiBienDong NVARCHAR(30) NOT NULL CHECK (LoaiBienDong IN (N'Khởi tạo', N'Nhập thêm', N'Thanh lý', N'Mất sách')),
        SoLuong INT NOT NULL CHECK (SoLuong > 0),
        GhiChu NVARCHAR(255),
        NgayThucHien DATETIME NOT NULL DEFAULT GETDATE()
    );
END
GO

-- 5. Tạo bảng DatTruocSach nếu chưa tồn tại (MaNV cho phép NULL khi độc giả tự đặt trước)
IF OBJECT_ID('dbo.DatTruocSach', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.DatTruocSach (
        MaDatTruoc INT IDENTITY(1,1) PRIMARY KEY,
        MaDocGia INT NOT NULL FOREIGN KEY REFERENCES dbo.DocGia(MaDocGia),
        MaSach INT NOT NULL FOREIGN KEY REFERENCES dbo.Sach(MaSach),
        MaNV INT NULL FOREIGN KEY REFERENCES dbo.NhanVien(MaNV),
        NgayDat DATETIME NOT NULL DEFAULT GETDATE(),
        HanGiuCho DATE NULL,
        TrangThai NVARCHAR(30) NOT NULL DEFAULT N'Đang chờ'
            CHECK (TrangThai IN (N'Đang chờ', N'Đã có sách', N'Đã nhận', N'Đã hủy')),
        GhiChu NVARCHAR(255)
    );
END
ELSE
BEGIN
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.DatTruocSach') AND name = 'MaNV' AND is_nullable = 0)
    BEGIN
        ALTER TABLE dbo.DatTruocSach ALTER COLUMN MaNV INT NULL;
    END
END
GO

-- 6. Bổ sung tài khoản đăng nhập cho bảng DocGia (TenDangNhap, MatKhauHash) và cấp mặc định cho dữ liệu cũ
IF COL_LENGTH('dbo.DocGia', 'TenDangNhap') IS NULL
BEGIN
    ALTER TABLE dbo.DocGia ADD TenDangNhap VARCHAR(50) NULL;
END
GO

IF COL_LENGTH('dbo.DocGia', 'MatKhauHash') IS NULL
BEGIN
    ALTER TABLE dbo.DocGia ADD MatKhauHash VARCHAR(255) NOT NULL CONSTRAINT DF_DocGia_MatKhauHash DEFAULT '123456' WITH VALUES;
END
GO

UPDATE dbo.DocGia
SET TenDangNhap = 'dg' + CAST(MaDocGia AS VARCHAR(20))
WHERE TenDangNhap IS NULL OR LTRIM(RTRIM(TenDangNhap)) = '';
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UQ_DocGia_TenDangNhap' AND object_id = OBJECT_ID('dbo.DocGia'))
BEGIN
    CREATE UNIQUE INDEX UQ_DocGia_TenDangNhap
    ON dbo.DocGia(TenDangNhap)
    WHERE TenDangNhap IS NOT NULL;
END
GO

-- 7. Tạo bảng NhatKyHeThong (Audit Log) nếu chưa tồn tại
IF OBJECT_ID('dbo.NhatKyHeThong', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.NhatKyHeThong (
        MaNhatKy INT IDENTITY(1,1) PRIMARY KEY,
        MaTaiKhoan INT NULL,
        VaiTro NVARCHAR(20) NOT NULL,
        TenDangNhap VARCHAR(100) NOT NULL,
        HanhDong NVARCHAR(80) NOT NULL,
        DoiTuong NVARCHAR(50) NOT NULL,
        MaDoiTuong NVARCHAR(50) NULL,
        ChiTietCu NVARCHAR(500) NULL,
        ChiTietMoi NVARCHAR(500) NULL,
        ThoiGian DATETIME NOT NULL DEFAULT GETDATE()
    );
END
GO

-- 8. Bổ sung cột QuyenHan cho NhanVien (phân công nhiệm vụ chi tiết cho Thủ thư)
IF COL_LENGTH('dbo.NhanVien', 'QuyenHan') IS NULL
BEGIN
    ALTER TABLE dbo.NhanVien
    ADD QuyenHan NVARCHAR(300) NULL;
END
GO

-- Tương thích ngược: Admin mặc định ALL, Thủ thư cũ chưa có QuyenHan được cấp đủ 4 nhiệm vụ cơ bản
UPDATE dbo.NhanVien
SET QuyenHan = N'ALL'
WHERE VaiTro = N'Admin' AND (QuyenHan IS NULL OR LTRIM(RTRIM(QuyenHan)) = '');
GO

UPDATE dbo.NhanVien
SET QuyenHan = N'THONG_KE,QUAN_LY_SACH,QUAN_LY_DOC_GIA,MUON_TRA'
WHERE VaiTro = N'ThuThu' AND QuyenHan IS NULL;
GO

-- 9. Sửa ràng buộc UNIQUE trên Sach(ISBN) để cho phép nhiều sách không có ISBN (NULL/rỗng)
DECLARE @uqIsbnName NVARCHAR(128);
SELECT TOP 1 @uqIsbnName = kc.name
FROM sys.key_constraints kc
JOIN sys.index_columns ic ON kc.parent_object_id = ic.object_id AND kc.unique_index_id = ic.index_id
JOIN sys.columns c ON ic.object_id = c.object_id AND ic.column_id = c.column_id
WHERE kc.parent_object_id = OBJECT_ID('dbo.Sach')
  AND kc.type = 'UQ'
  AND c.name = 'ISBN';

IF @uqIsbnName IS NOT NULL
BEGIN
    EXEC('ALTER TABLE dbo.Sach DROP CONSTRAINT [' + @uqIsbnName + ']');
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UQ_Sach_ISBN' AND object_id = OBJECT_ID('dbo.Sach'))
BEGIN
    CREATE UNIQUE INDEX UQ_Sach_ISBN
    ON dbo.Sach(ISBN)
    WHERE ISBN IS NOT NULL AND ISBN <> '';
END
GO


USE LibraryManagementDB;
GO

-- Kiểm tra bảng NhatKyHeThong và các cột mới ở DocGia
SELECT OBJECT_ID('dbo.NhatKyHeThong', 'U') AS BangNhatKy;
SELECT COLUMN_NAME
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'DocGia'
  AND COLUMN_NAME IN ('TenDangNhap', 'MatKhauHash');