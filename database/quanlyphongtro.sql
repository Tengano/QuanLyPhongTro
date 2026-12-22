-- =====================================================================
-- Cơ sở dữ liệu: quanlyphongtro
-- Đồ án: Ứng dụng Java phát triển Website quản lý phòng trọ
-- Công nghệ: Servlet/JSP + JDBC + MySQL 8.x
-- Mật khẩu mẫu của MỌI tài khoản: 123456 (lưu dưới dạng SHA-256)
-- Cách chạy: mysql -u root -p < database/quanlyphongtro.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS quanlyphongtro
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE quanlyphongtro;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS hoa_don;
DROP TABLE IF EXISTS hop_dong;
DROP TABLE IF EXISTS phong;
DROP TABLE IF EXISTS nguoi_dung;
-- Dọn các bảng của tính năng đã lược bớt (nếu CSDL còn từ phiên bản cũ)
DROP TABLE IF EXISTS yeu_cau;
DROP TABLE IF EXISTS thong_bao;
DROP TABLE IF EXISTS dich_vu;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. nguoi_dung: tài khoản người dùng (QUAN_TRI = quản lý, NGUOI_THUE = người thuê)
-- ---------------------------------------------------------------------
CREATE TABLE nguoi_dung (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(50)  NOT NULL UNIQUE,
    mat_khau      VARCHAR(64)  NOT NULL,
    ho_ten        VARCHAR(100) NOT NULL,
    so_dien_thoai VARCHAR(20),
    email         VARCHAR(100),
    dia_chi       VARCHAR(255),
    vai_tro       ENUM('QUAN_TRI','NGUOI_THUE') NOT NULL DEFAULT 'NGUOI_THUE',
    trang_thai    TINYINT(1)   NOT NULL DEFAULT 1,
    ngay_tao      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 2. phong: phòng trọ
-- ---------------------------------------------------------------------
CREATE TABLE phong (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    so_phong  VARCHAR(20)   NOT NULL UNIQUE,
    tang      INT           NOT NULL DEFAULT 1,
    dien_tich DECIMAL(6,2)  NOT NULL,
    gia       DECIMAL(12,0) NOT NULL,
    trang_thai ENUM('CON_TRONG','DA_THUE','BAO_TRI') NOT NULL DEFAULT 'CON_TRONG',
    mo_ta     TEXT,
    hinh_anh  VARCHAR(255),
    ngay_tao  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_phong_trang_thai (trang_thai)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 3. hop_dong: hợp đồng thuê phòng
-- ---------------------------------------------------------------------
CREATE TABLE hop_dong (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    phong_id        INT NOT NULL,
    nguoi_thue_id   INT NOT NULL,
    ngay_bat_dau    DATE NOT NULL,
    ngay_ket_thuc   DATE NULL,
    tien_coc        DECIMAL(12,0) NOT NULL DEFAULT 0,
    tien_thue_thang DECIMAL(12,0) NOT NULL,
    trang_thai      ENUM('HIEU_LUC','DA_KET_THUC') NOT NULL DEFAULT 'HIEU_LUC',
    ghi_chu         VARCHAR(255),
    ngay_tao        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hop_dong_phong      FOREIGN KEY (phong_id)      REFERENCES phong(id),
    CONSTRAINT fk_hop_dong_nguoi_thue FOREIGN KEY (nguoi_thue_id) REFERENCES nguoi_dung(id),
    INDEX idx_hop_dong_phong (phong_id),
    INDEX idx_hop_dong_nguoi_thue (nguoi_thue_id),
    INDEX idx_hop_dong_trang_thai (trang_thai)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 4. hoa_don: hóa đơn hằng tháng
--    tong_tien = tien_phong
--              + (chi_so_dien_moi - chi_so_dien_cu) * don_gia_dien
--              + (chi_so_nuoc_moi - chi_so_nuoc_cu) * don_gia_nuoc
--              + phi_khac
-- ---------------------------------------------------------------------
CREATE TABLE hoa_don (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    hop_dong_id      INT NOT NULL,
    thang            CHAR(7) NOT NULL,               -- định dạng yyyy-MM
    tien_phong       DECIMAL(12,0) NOT NULL DEFAULT 0,
    chi_so_dien_cu   INT NOT NULL DEFAULT 0,
    chi_so_dien_moi  INT NOT NULL DEFAULT 0,
    don_gia_dien     DECIMAL(12,0) NOT NULL DEFAULT 0,
    chi_so_nuoc_cu   INT NOT NULL DEFAULT 0,
    chi_so_nuoc_moi  INT NOT NULL DEFAULT 0,
    don_gia_nuoc     DECIMAL(12,0) NOT NULL DEFAULT 0,
    phi_khac         DECIMAL(12,0) NOT NULL DEFAULT 0,
    ghi_chu_khac     VARCHAR(255),
    tong_tien        DECIMAL(12,0) NOT NULL DEFAULT 0,
    trang_thai       ENUM('CHUA_THANH_TOAN','DA_THANH_TOAN') NOT NULL DEFAULT 'CHUA_THANH_TOAN',
    ngay_tao         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ngay_thanh_toan  DATETIME NULL,
    CONSTRAINT fk_hoa_don_hop_dong FOREIGN KEY (hop_dong_id) REFERENCES hop_dong(id) ON DELETE CASCADE,
    UNIQUE KEY uk_hoa_don_hop_dong_thang (hop_dong_id, thang),
    INDEX idx_hoa_don_thang (thang),
    INDEX idx_hoa_don_trang_thai (trang_thai)
) ENGINE = InnoDB;

-- =====================================================================
-- DỮ LIỆU MẪU
-- Tài khoản: admin / 123456  |  tenant1..tenant4 / 123456
-- (SHA-256 của chuỗi "123456")
-- =====================================================================
INSERT INTO nguoi_dung (id, ten_dang_nhap, mat_khau, ho_ten, so_dien_thoai, email, dia_chi, vai_tro, trang_thai, ngay_tao) VALUES
(1, 'admin',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
 'Nguyễn Văn Quản', '0901234567', 'admin@nhatro.vn', '12 Nguyễn Trãi, Quận 5, TP. Hồ Chí Minh', 'QUAN_TRI', 1, '2026-01-02 08:00:00'),
(2, 'tenant1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
 'Trần Thị Mai', '0912345678', 'mai.tran@gmail.com', 'Quận Bình Thạnh, TP. Hồ Chí Minh', 'NGUOI_THUE', 1, '2026-01-10 09:30:00'),
(3, 'tenant2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
 'Lê Hoàng Nam', '0987654321', 'nam.le@gmail.com', 'Quận 3, TP. Hồ Chí Minh', 'NGUOI_THUE', 1, '2026-02-15 14:10:00'),
(4, 'tenant3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
 'Phạm Thu Hà', '0905556667', 'ha.pham@gmail.com', 'Quận Phú Nhuận, TP. Hồ Chí Minh', 'NGUOI_THUE', 1, '2026-03-05 10:20:00'),
(5, 'tenant4', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
 'Vũ Đức Anh', '0933112233', 'anh.vu@gmail.com', 'Thủ Đức, TP. Hồ Chí Minh', 'NGUOI_THUE', 0, '2026-04-20 16:45:00');

INSERT INTO phong (id, so_phong, tang, dien_tich, gia, trang_thai, mo_ta, hinh_anh, ngay_tao) VALUES
(1, 'P101', 1, 20.00, 2500000, 'DA_THUE',
 'Phòng 20 m² có ban công thoáng mát, máy lạnh, tủ lạnh, nhà vệ sinh riêng. Giờ giấc tự do, có camera an ninh.',
 'assets/images/phong-1.svg', '2026-01-02 08:10:00'),
(2, 'P102', 1, 18.00, 2200000, 'CON_TRONG',
 'Phòng 18 m² gần cầu thang, cửa sổ lớn đón nắng sáng. Đã trang bị giường, tủ quần áo, nóng lạnh.',
 'assets/images/phong-2.svg', '2026-01-02 08:10:00'),
(3, 'P103', 1, 25.00, 3000000, 'CON_TRONG',
 'Phòng rộng 25 m² phù hợp 2 người, có khu bếp riêng và chỗ phơi đồ. Miễn phí wifi, chỗ để xe máy.',
 'assets/images/phong-3.svg', '2026-01-02 08:10:00'),
(4, 'P104', 1, 22.00, 2600000, 'BAO_TRI',
 'Phòng 22 m² đang sơn sửa lại trần và hệ thống điện, dự kiến mở cho thuê trong tháng tới.',
 'assets/images/phong-4.svg', '2026-01-02 08:10:00'),
(5, 'P201', 2, 20.00, 2600000, 'DA_THUE',
 'Phòng tầng 2 yên tĩnh, cửa sổ hướng Đông, đầy đủ nội thất cơ bản, gần khu giặt phơi chung.',
 'assets/images/phong-5.svg', '2026-01-02 08:10:00'),
(6, 'P202', 2, 18.00, 2300000, 'CON_TRONG',
 'Phòng 18 m² sạch sẽ, vừa được thay rèm và đèn LED. Phù hợp sinh viên hoặc người đi làm một mình.',
 'assets/images/phong-6.svg', '2026-01-02 08:10:00'),
(7, 'P203', 2, 30.00, 3500000, 'CON_TRONG',
 'Phòng lớn 30 m² có gác lửng, ban công riêng, thích hợp ở ghép 2 - 3 người. Có sẵn máy lạnh.',
 'assets/images/phong-1.svg', '2026-01-02 08:10:00'),
(8, 'P204', 2, 24.00, 2800000, 'CON_TRONG',
 'Phòng 24 m² ban công rộng, nhìn ra sân trong. Cách trạm xe buýt 200 m, thuận tiện đi lại.',
 'assets/images/phong-2.svg', '2026-01-02 08:10:00');

-- Hợp đồng: 2 hợp đồng đang hiệu lực + 1 hợp đồng đã kết thúc
INSERT INTO hop_dong (id, phong_id, nguoi_thue_id, ngay_bat_dau, ngay_ket_thuc, tien_coc, tien_thue_thang, trang_thai, ghi_chu, ngay_tao) VALUES
(1, 1, 2, '2026-01-15', '2027-01-15', 5000000, 2500000, 'HIEU_LUC',
 'Hợp đồng 12 tháng, thanh toán tiền phòng trước ngày 05 hằng tháng.', '2026-01-15 10:00:00'),
(2, 5, 3, '2026-06-01', '2027-06-01', 5200000, 2600000, 'HIEU_LUC',
 'Hợp đồng 12 tháng, đóng thêm 1 tháng tiền cọc.', '2026-06-01 09:15:00'),
(3, 3, 4, '2025-03-01', '2026-02-28', 6000000, 3000000, 'DA_KET_THUC',
 'Khách đã trả phòng đúng hạn, hoàn cọc đầy đủ.', '2025-03-01 08:30:00');

-- Hóa đơn tháng 09, 10, 11/2026
INSERT INTO hoa_don (id, hop_dong_id, thang, tien_phong, chi_so_dien_cu, chi_so_dien_moi, don_gia_dien,
                     chi_so_nuoc_cu, chi_so_nuoc_moi, don_gia_nuoc, phi_khac, ghi_chu_khac, tong_tien, trang_thai, ngay_tao, ngay_thanh_toan) VALUES
(1, 1, '2026-09', 2500000, 1200, 1290, 3500, 300, 308, 15000, 200000,
 'Internet 100.000 + Rác 20.000 + Gửi xe 80.000', 3135000, 'DA_THANH_TOAN', '2026-09-28 08:00:00', '2026-10-05 09:15:00'),
(2, 1, '2026-10', 2500000, 1290, 1385, 3500, 308, 317, 15000, 200000,
 'Internet 100.000 + Rác 20.000 + Gửi xe 80.000', 3167500, 'DA_THANH_TOAN', '2026-10-28 08:00:00', '2026-11-05 08:40:00'),
(3, 1, '2026-11', 2500000, 1385, 1470, 3500, 317, 325, 15000, 200000,
 'Internet 100.000 + Rác 20.000 + Gửi xe 80.000', 3117500, 'CHUA_THANH_TOAN', '2026-11-20 08:00:00', NULL),
(4, 2, '2026-10', 2600000, 500, 548, 3500, 100, 105, 15000, 200000,
 'Internet 100.000 + Rác 20.000 + Gửi xe 80.000', 3043000, 'DA_THANH_TOAN', '2026-10-28 08:00:00', '2026-11-06 17:25:00'),
(5, 2, '2026-11', 2600000, 548, 612, 3500, 105, 112, 15000, 200000,
 'Internet 100.000 + Rác 20.000 + Gửi xe 80.000', 3129000, 'CHUA_THANH_TOAN', '2026-11-20 08:00:00', NULL);

-- Kiểm tra nhanh sau khi import
SELECT 'nguoi_dung' AS ten_bang, COUNT(*) AS tong_so FROM nguoi_dung
UNION ALL SELECT 'phong', COUNT(*) FROM phong
UNION ALL SELECT 'hop_dong', COUNT(*) FROM hop_dong
UNION ALL SELECT 'hoa_don', COUNT(*) FROM hoa_don;



