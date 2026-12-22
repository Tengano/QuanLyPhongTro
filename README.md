# KN — Website quản lý phòng trọ

Đồ án Java Web xây dựng **website quản lý phòng trọ** theo mô hình **MVC** với
**Servlet/JSP + JDBC + MySQL**, dùng **Jakarta EE 9** (tương thích Tomcat 10.0/10.1).

Hệ thống phục vụ 3 nhóm người dùng:

| Vai trò | Chức năng chính |
| --- | --- |
| **Khách** (chưa đăng nhập) | Xem trang chủ, danh sách/tìm kiếm/lọc phòng, chi tiết phòng, đăng ký tài khoản |
| **Người thuê** (`NGUOI_THUE`) | Xem hợp đồng, hóa đơn điện nước, cập nhật hồ sơ, đổi mật khẩu |
| **Quản lý** (`QUAN_TRI`) | Bảng điều khiển thống kê, quản lý phòng, người thuê, hợp đồng, hóa đơn |

## 1. Công nghệ sử dụng

- **Java 17**, Maven (packaging `war`)
- **Jakarta Servlet 5.0**, **JSP 3.0**, **JSTL 2.0** (Jakarta EE 9)
- **JDBC** thuần với `PreparedStatement` (chống SQL Injection)
- **MySQL 8.x** + **MySQL Connector/J 8.0.32**
- Giao diện HTML5/CSS3 thuần (tương thích nhiều kích thước màn hình), JavaScript thuần
- Mô hình **MVC**: `controller` → `dal` → `model`, view JSP đặt trong `WEB-INF/views`

## 2. Chức năng chi tiết

### 2.1. Khu vực công khai

- **Trang chủ**: giới thiệu, số liệu phòng, 6 phòng còn trống.
- **Danh sách phòng** (`/rooms`): tìm theo số phòng/mô tả, lọc trạng thái, khoảng giá,
  sắp xếp (giá, diện tích, mới nhất), phân trang.
- **Chi tiết phòng** (`/rooms/detail?id=`): ảnh, diện tích, tầng, giá, trạng thái,
  người thuê hiện tại (nếu có), phòng liên quan.
- **Đăng ký** (`/register`), **Đăng nhập** (`/login`), **Đăng xuất** (`/logout`).

### 2.2. Khu vực người thuê (`/tenant/*`)

- **Tổng quan**: phòng đang thuê, hợp đồng hiện tại, hóa đơn mới nhất, số hóa đơn chưa thu.
- **Hợp đồng**: hợp đồng đang hiệu lực + lịch sử thuê.
- **Hóa đơn**: danh sách theo tháng, xem chi tiết từng khoản (tiền phòng, điện, nước, phí khác),
  trạng thái thanh toán, in hóa đơn.
- **Hồ sơ**: cập nhật thông tin liên hệ, đổi mật khẩu.

### 2.3. Khu vực quản trị (`/admin/*`)

- **Bảng điều khiển**: tổng phòng, phòng trống/đã thuê/bảo trì, số người thuê, hợp đồng hiệu lực,
  hóa đơn chưa thu, doanh thu tháng, tỷ lệ lấp đầy, danh sách hóa đơn chưa thu.
- **Phòng trọ**: thêm/sửa/xóa, đổi trạng thái (còn trống ↔ bảo trì), tìm kiếm/lọc/phân trang.
  Phòng đang có hợp đồng hiệu lực không thể xóa/đổi trạng thái thủ công.
- **Người thuê**: thêm/sửa/xóa, khóa/mở khóa tài khoản, đặt lại mật khẩu, tìm kiếm.
- **Hợp đồng**: tạo hợp đồng (chọn phòng trống + người thuê), sửa điều khoản, kết thúc hợp đồng.
  Tạo/kết thúc hợp đồng chạy trong **transaction** và tự cập nhật trạng thái phòng.
- **Hóa đơn**: tạo hóa đơn theo hợp đồng (tự gợi ý chỉ số điện/nước từ hóa đơn gần nhất, đơn giá
  mặc định 3.500 đ/kWh và 15.000 đ/m³ có thể sửa trên biểu mẫu, tự tính tổng tiền), sửa hóa đơn
  chưa thu, ghi nhận thanh toán/hoàn tác, xóa hóa đơn chưa thu.

Mật khẩu được lưu dưới dạng **SHA-256**.

## 3. Cấu trúc thư mục (MVC)

```
QuanLyPhongTro/
├─ pom.xml                         # Maven WAR, Java 17, Jakarta EE 9
├─ README.md
├─ docs/
│  └─ CAU_HOI_BAO_VE.md            # Câu hỏi thường gặp khi bảo vệ + trả lời ngắn
├─ database/
│  └─ quanlyphongtro.sql        # Tạo CSDL + dữ liệu mẫu
└─ src/main/
   ├─ java/
   │  ├─ controller/               # TẦNG ĐIỀU KHIỂN (Servlet)
   │  │  ├─ TrangChuServlet.java
   │  │  ├─ DanhSachPhongServlet.java
   │  │  ├─ ChiTietPhongServlet.java
   │  │  ├─ DangNhapServlet.java
   │  │  ├─ DangKyServlet.java
   │  │  ├─ DangXuatServlet.java
   │  │  ├─ HoSoServlet.java
   │  │  ├─ tenant/
   │  │  │  ├─ NguoiThueTongQuanServlet.java
   │  │  │  ├─ NguoiThueHopDongServlet.java
   │  │  │  └─ NguoiThueHoaDonServlet.java
   │  │  └─ admin/
   │  │     ├─ QuanTriTongQuanServlet.java
   │  │     ├─ QuanTriPhongServlet.java
   │  │     ├─ QuanTriNguoiThueServlet.java
   │  │     ├─ QuanTriHopDongServlet.java
   │  │     └─ QuanTriHoaDonServlet.java
   │  ├─ dal/                      # TẦNG TRUY CẬP DỮ LIỆU (DAO + JDBC)
   │  │  ├─ KetNoiCSDL.java         # Mở kết nối MySQL
   │  │  ├─ NguoiDungDAO.java
   │  │  ├─ PhongDAO.java
   │  │  ├─ HopDongDAO.java       # Có transaction tạo/kết thúc hợp đồng
   │  │  └─ HoaDonDAO.java
   │  ├─ filter/
   │  │  ├─ BoLocMaHoa.java    # UTF-8 cho mọi request/response
   │  │  └─ BoLocXacThuc.java        # Chặn /admin/*, /tenant/*, /profile
   │  ├─ model/                    # TẦNG MÔ HÌNH (POJO)
   │  │  ├─ NguoiDung.java, Phong.java, HopDong.java, HoaDon.java
   │  │  └─ ThongKeTongQuan.java
   │  └─ util/
   │     ├─ TienIchMatKhau.java      # Băm / kiểm tra mật khẩu SHA-256
   │     └─ TienIchWeb.java           # Đọc tham số, flash message, parse ngày
   └─ webapp/
      ├─ trang-mo-dau.jsp                 # Redirect về /home
      ├─ WEB-INF/
      │  ├─ web.xml                # Welcome file, session, error-page
      │  └─ views/                 # TẦNG GIAO DIỆN (JSP, không truy cập trực tiếp)
      │     ├─ layout/dau-trang.jsp, chan-trang.jsp, thanh-ben-quan-tri.jsp
      │     ├─ trang-chu.jsp, danh-sach-phong.jsp, chi-tiet-phong.jsp
      │     ├─ dang-nhap.jsp, dang-ky.jsp, ho-so.jsp, loi.jsp
      │     ├─ tenant/ tong-quan.jsp, hop-dong.jsp, hoa-don.jsp
      │     └─ admin/ tong-quan.jsp, phong.jsp, bieu-mau-phong.jsp,
      │               nguoi-thue.jsp, bieu-mau-nguoi-thue.jsp, hop-dong.jsp,
      │               bieu-mau-hop-dong.jsp, hoa-don.jsp, bieu-mau-hoa-don.jsp
      └─ assets/
         ├─ css/giao-dien.css          # Giao diện tương thích màn hình
         ├─ js/chinh.js             # Ẩn alert, xác nhận xóa, tính tiền, in
         └─ images/phong-1.svg … phong-6.svg
```

**Luồng xử lý MVC:** `Browser → Filter (UTF-8/Auth) → Servlet (controller) → DAO (JDBC) → MySQL`
→ Servlet set `request attribute` → `forward` tới JSP trong `WEB-INF/views` → HTML trả về.

## 4. Cơ sở dữ liệu

### 4.1. Các bảng

| Bảng | Mô tả |
| --- | --- |
| `nguoi_dung` | Tài khoản (QUAN_TRI/NGUOI_THUE), trạng thái khóa, hồ sơ liên hệ |
| `phong` | Phòng trọ: số phòng, tầng, diện tích, giá, trạng thái, ảnh |
| `hop_dong` | Hợp đồng thuê: phòng, người thuê, thời hạn, cọc, tiền thuê, trạng thái |
| `hoa_don` | Hóa đơn tháng: chỉ số điện/nước cũ–mới, đơn giá, phí khác, tổng tiền, thanh toán |

### 4.2. Công thức hóa đơn

```
Tổng tiền = tiền phòng
          + (chỉ số điện mới − chỉ số điện cũ) × đơn giá điện
          + (chỉ số nước mới − chỉ số nước cũ) × đơn giá nước
          + phí khác
```

Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ. Khi mở biểu mẫu tạo hóa đơn, hệ thống lấy chỉ số
mới của hóa đơn gần nhất làm chỉ số cũ gợi ý, tránh nhập lại. Đơn giá điện/nước được gợi ý sẵn
3.500 đ/kWh và 15.000 đ/m³ (sửa trực tiếp trên biểu mẫu nếu cần).

## 5. Cài đặt và chạy

### 5.1. Yêu cầu môi trường

- **JDK 17+** (`java -version` phải chạy được)
- **Apache Maven 3.8+**
- **MySQL 8.x** (Laragon/XAMPP/MySQL Server) đang chạy ở `localhost:3306`
- **Apache Tomcat 10.0 hoặc 10.1** (Jakarta EE 9/10)
- IDE/trình soạn thảo đặt encoding **UTF-8** (Maven đã cấu hình `sourceEncoding=UTF-8`)

