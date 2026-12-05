# KN — Website quản lý phòng trọ

Đồ án Java Web xây dựng **website quản lý phòng trọ** theo mô hình **MVC** với
**Servlet/JSP + JDBC + MySQL**, dùng **Jakarta EE 9** (tương thích Tomcat 10.0/10.1).

Hệ thống phục vụ 3 nhóm người dùng:

| Vai trò | Chức năng chính |
| --- | --- |
| **Khách** (chưa đăng nhập) | Xem trang chủ, danh sách/tìm kiếm/lọc phòng, chi tiết phòng, thông báo, đăng ký tài khoản |
| **Người thuê** (`NGUOI_THUE`) | Xem hợp đồng, hóa đơn điện nước, gửi yêu cầu sửa chữa, cập nhật hồ sơ, đổi mật khẩu |
| **Quản lý** (`QUAN_TRI`) | Bảng điều khiển thống kê, quản lý phòng, người thuê, hợp đồng, hóa đơn, bảng giá dịch vụ, yêu cầu, thông báo |

## 1. Công nghệ sử dụng

- **Java 17**, Maven (packaging `war`)
- **Jakarta Servlet 5.0**, **JSP 3.0**, **JSTL 2.0** (Jakarta EE 9)
- **JDBC** thuần với `PreparedStatement` (chống SQL Injection)
- **MySQL 8.x** + **MySQL Connector/J 8.0.32**
- Giao diện HTML5/CSS3 thuần (tương thích nhiều kích thước màn hình), JavaScript thuần
- Mô hình **MVC**: `controller` → `dal` → `model`, view JSP đặt trong `WEB-INF/views`

> Không dùng framework ORM (Hibernate/JPA) hay Spring — đúng yêu cầu môn học
> "Servlet/JSP + JDBC + MySQL".

## 2. Chức năng chi tiết

### 2.1. Khu vực công khai

- **Trang chủ**: giới thiệu, số liệu phòng, 6 phòng còn trống, 3 thông báo mới nhất.
- **Danh sách phòng** (`/rooms`): tìm theo số phòng/mô tả, lọc trạng thái, khoảng giá,
  sắp xếp (giá, diện tích, mới nhất), phân trang.
- **Chi tiết phòng** (`/rooms/detail?id=`): ảnh, diện tích, tầng, giá, trạng thái,
  người thuê hiện tại (nếu có), phòng liên quan.
- **Thông báo** (`/posts`, `/posts/detail?id=`): danh sách + chi tiết.
- **Đăng ký** (`/register`), **Đăng nhập** (`/login`), **Đăng xuất** (`/logout`).

### 2.2. Khu vực người thuê (`/tenant/*`)

- **Tổng quan**: phòng đang thuê, hợp đồng hiện tại, hóa đơn mới nhất, số hóa đơn chưa thu,
  yêu cầu gần đây.
- **Hợp đồng**: hợp đồng đang hiệu lực + lịch sử thuê.
- **Hóa đơn**: danh sách theo tháng, xem chi tiết từng khoản (tiền phòng, điện, nước, phí khác),
  trạng thái thanh toán, in hóa đơn.
- **Yêu cầu**: gửi phản ánh/sự cố, xem phản hồi của ban quản lý, hủy yêu cầu còn chờ.
- **Hồ sơ**: cập nhật thông tin liên hệ, đổi mật khẩu.

### 2.3. Khu vực quản trị (`/admin/*`)

- **Bảng điều khiển**: tổng phòng, phòng trống/đã thuê/bảo trì, số người thuê, hợp đồng hiệu lực,
  hóa đơn chưa thu, yêu cầu chờ, doanh thu tháng, biểu đồ doanh thu 6 tháng, tỷ lệ lấp đầy.
- **Phòng trọ**: thêm/sửa/xóa, đổi trạng thái (còn trống ↔ bảo trì), tìm kiếm/lọc/phân trang.
  Phòng đang có hợp đồng hiệu lực không thể xóa/đổi trạng thái thủ công.
- **Người thuê**: thêm/sửa/xóa, khóa/mở khóa tài khoản, đặt lại mật khẩu, tìm kiếm.
- **Hợp đồng**: tạo hợp đồng (chọn phòng trống + người thuê), sửa điều khoản, kết thúc hợp đồng.
  Tạo/kết thúc hợp đồng chạy trong **transaction** và tự cập nhật trạng thái phòng.
- **Hóa đơn**: tạo hóa đơn theo hợp đồng (tự gợi ý chỉ số điện/nước từ hóa đơn gần nhất,
  tự tính tổng tiền), sửa hóa đơn chưa thu, ghi nhận thanh toán/hoàn tác, xóa hóa đơn chưa thu.
- **Bảng giá dịch vụ**: CRUD điện, nước, internet, rác, gửi xe; bật/tắt áp dụng.
- **Yêu cầu**: xem chi tiết, phản hồi, chuyển trạng thái chờ xử lý → đang xử lý → đã xử lý.
- **Thông báo**: đăng/sửa/xóa tin tức hiển thị trên trang chủ.

## 3. Tài khoản demo

| Tài khoản | Mật khẩu | Vai trò | Ghi chú |
| --- | --- | --- | --- |
| `admin` | `123456` | Quản trị | Toàn quyền quản lý |
| `tenant1` | `123456` | Người thuê | Phòng P101, có hóa đơn |
| `tenant2` | `123456` | Người thuê | Phòng P201, có hóa đơn |
| `tenant3` | `123456` | Người thuê | Đã kết thúc hợp đồng P103 |
| `tenant4` | `123456` | Người thuê | Tài khoản đang bị khóa (demo) |

Mật khẩu được lưu dưới dạng **SHA-256** (`TienIchMatKhau`). Tài khoản demo dùng chung mật khẩu
`123456` nên hash trong file SQL giống nhau.

## 4. Cấu trúc thư mục (MVC)

```
QuanLyPhongTro/
├─ pom.xml                         # Maven WAR, Java 17, Jakarta EE 9
├─ README.md
├─ docs/
│  └─ BAO_CAO_DO_AN.md             # Khung báo cáo đồ án (trang bìa → kết luận)
├─ database/
│  ├─ quanlyphongtro.sql        # Tạo CSDL + dữ liệu mẫu
│  └─ kiem_tra_csdl.sql         # Kiểm tra nhanh cấu trúc và dữ liệu
└─ src/main/
   ├─ java/
   │  ├─ controller/               # TẦNG ĐIỀU KHIỂN (Servlet)
   │  │  ├─ TrangChuServlet.java
   │  │  ├─ DanhSachPhongServlet.java
   │  │  ├─ ChiTietPhongServlet.java
   │  │  ├─ ThongBaoServlet.java
   │  │  ├─ DangNhapServlet.java
   │  │  ├─ DangKyServlet.java
   │  │  ├─ DangXuatServlet.java
   │  │  ├─ HoSoServlet.java
   │  │  ├─ tenant/
   │  │  │  ├─ NguoiThueTongQuanServlet.java
   │  │  │  ├─ NguoiThueHopDongServlet.java
   │  │  │  ├─ NguoiThueHoaDonServlet.java
   │  │  │  └─ NguoiThueYeuCauServlet.java
   │  │  └─ admin/
   │  │     ├─ QuanTriTongQuanServlet.java
   │  │     ├─ QuanTriPhongServlet.java
   │  │     ├─ QuanTriNguoiThueServlet.java
   │  │     ├─ QuanTriHopDongServlet.java
   │  │     ├─ QuanTriHoaDonServlet.java
   │  │     ├─ QuanTriDichVuServlet.java
   │  │     ├─ QuanTriYeuCauServlet.java
   │  │     └─ QuanTriThongBaoServlet.java
   │  ├─ dal/                      # TẦNG TRUY CẬP DỮ LIỆU (DAO + JDBC)
   │  │  ├─ KetNoiCSDL.java         # Mở kết nối MySQL
   │  │  ├─ NguoiDungDAO.java
   │  │  ├─ PhongDAO.java
   │  │  ├─ HopDongDAO.java       # Có transaction tạo/kết thúc hợp đồng
   │  │  ├─ HoaDonDAO.java
   │  │  ├─ DichVuDAO.java
   │  │  ├─ YeuCauDAO.java
   │  │  └─ ThongBaoDAO.java
   │  ├─ filter/
   │  │  ├─ BoLocMaHoa.java    # UTF-8 cho mọi request/response
   │  │  └─ BoLocXacThuc.java        # Chặn /admin/*, /tenant/*, /profile
   │  ├─ model/                    # TẦNG MÔ HÌNH (POJO)
   │  │  ├─ NguoiDung.java, Phong.java, HopDong.java, HoaDon.java
   │  │  ├─ DichVu.java, YeuCau.java, ThongBao.java
   │  │  └─ ThongKeTongQuan.java, DoanhThuThang.java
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
      │     ├─ thong-bao.jsp, chi-tiet-thong-bao.jsp
      │     ├─ dang-nhap.jsp, dang-ky.jsp, ho-so.jsp, loi.jsp
      │     ├─ tenant/ tong-quan.jsp, hop-dong.jsp, hoa-don.jsp, yeu-cau.jsp
      │     └─ admin/ tong-quan.jsp, phong.jsp, bieu-mau-phong.jsp,
      │               nguoi-thue.jsp, bieu-mau-nguoi-thue.jsp, hop-dong.jsp,
      │               bieu-mau-hop-dong.jsp, hoa-don.jsp, bieu-mau-hoa-don.jsp,
      │               dich-vu.jsp, bieu-mau-dich-vu.jsp, yeu-cau.jsp,
      │               chi-tiet-yeu-cau.jsp, thong-bao.jsp, bieu-mau-thong-bao.jsp
      └─ assets/
         ├─ css/giao-dien.css          # Giao diện tương thích màn hình
         ├─ js/chinh.js             # Ẩn alert, xác nhận xóa, tính tiền, in
         └─ images/phong-1.svg … phong-6.svg
```

**Luồng xử lý MVC:** `Browser → Filter (UTF-8/Auth) → Servlet (controller) → DAO (JDBC) → MySQL`
→ Servlet set `request attribute` → `forward` tới JSP trong `WEB-INF/views` → HTML trả về.

## 5. Cơ sở dữ liệu

### 5.1. Các bảng

| Bảng | Mô tả |
| --- | --- |
| `nguoi_dung` | Tài khoản (QUAN_TRI/NGUOI_THUE), trạng thái khóa, hồ sơ liên hệ |
| `phong` | Phòng trọ: số phòng, tầng, diện tích, giá, trạng thái, ảnh |
| `dich_vu` | Bảng giá dịch vụ (điện, nước, internet, rác, gửi xe) |
| `hop_dong` | Hợp đồng thuê: phòng, người thuê, thời hạn, cọc, tiền thuê, trạng thái |
| `hoa_don` | Hóa đơn tháng: chỉ số điện/nước cũ–mới, đơn giá, phí khác, tổng tiền, thanh toán |
| `yeu_cau` | Yêu cầu/phản ánh của người thuê + phản hồi của quản lý |
| `thong_bao` | Thông báo/tin tức |

Ràng buộc quan trọng:

- `hoa_don` có `UNIQUE(hop_dong_id, thang)` — mỗi hợp đồng chỉ một hóa đơn/tháng.
- `hop_dong.phong_id`, `hop_dong.nguoi_thue_id` là khóa ngoại; xóa phòng/người thuê đang có
  hợp đồng sẽ bị chặn.
- `hoa_don.hop_dong_id` xóa theo hợp đồng (`ON DELETE CASCADE`).
- `yeu_cau.phong_id` đặt `NULL` khi phòng bị xóa.
- `phong.trang_thai` ∈ `{CON_TRONG, DA_THUE, BAO_TRI}`.
- `hop_dong.trang_thai` ∈ `{HIEU_LUC, DA_KET_THUC}`; `hoa_don.trang_thai` ∈ `{CHUA_THANH_TOAN, DA_THANH_TOAN}`;
  `yeu_cau.trang_thai` ∈ `{CHO_XU_LY, DANG_XU_LY, DA_XU_LY}`.

### 5.2. Sơ đồ quan hệ (ERD)

```mermaid
erDiagram
    nguoi_dung ||--o{ hop_dong : "ký hợp đồng"
    nguoi_dung ||--o{ yeu_cau : "gửi"
    nguoi_dung ||--o{ thong_bao : "đăng"
    phong ||--o{ hop_dong : "được thuê"
    phong ||--o{ yeu_cau : "liên quan"
    hop_dong ||--o{ hoa_don : "phát sinh"

    nguoi_dung {
        int id PK
        varchar ten_dang_nhap
        varchar mat_khau
        varchar ho_ten
        varchar vai_tro
        tinyint trang_thai
    }
    phong {
        int id PK
        varchar so_phong
        int tang
        decimal dien_tich
        decimal gia
        enum trang_thai
    }
    hop_dong {
        int id PK
        int phong_id FK
        int nguoi_thue_id FK
        date ngay_bat_dau
        date ngay_ket_thuc
        decimal tien_coc
        decimal tien_thue_thang
        enum trang_thai
    }
    hoa_don {
        int id PK
        int hop_dong_id FK
        char thang
        decimal tong_tien
        enum trang_thai
    }
    dich_vu {
        int id PK
        varchar ten
        varchar don_vi
        decimal don_gia
        tinyint dang_ap_dung
    }
    yeu_cau {
        int id PK
        int nguoi_dung_id FK
        int phong_id FK
        enum trang_thai
        text phan_hoi
    }
    thong_bao {
        int id PK
        varchar tieu_de
        text noi_dung
        int tac_gia_id FK
    }
```

### 5.3. Công thức hóa đơn

```
Tổng tiền = tiền phòng
          + (chỉ số điện mới − chỉ số điện cũ) × đơn giá điện
          + (chỉ số nước mới − chỉ số nước cũ) × đơn giá nước
          + phí khác
```

Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ. Khi mở biểu mẫu tạo hóa đơn, hệ thống lấy chỉ số
mới của hóa đơn gần nhất làm chỉ số cũ gợi ý, tránh nhập lại.

## 6. Cài đặt và chạy

### 6.1. Yêu cầu môi trường

- **JDK 17+** (`java -version` phải chạy được)
- **Apache Maven 3.8+**
- **MySQL 8.x** (Laragon/XAMPP/MySQL Server) đang chạy ở `localhost:3306`
- **Apache Tomcat 10.0 hoặc 10.1** (Jakarta EE 9/10)
- IDE/trình soạn thảo đặt encoding **UTF-8** (Maven đã cấu hình `sourceEncoding=UTF-8`)

> ⚠️ Không dùng Tomcat 9 vì Tomcat 9 dùng `javax.servlet`, còn đồ án dùng `jakarta.servlet`.

### 6.2. Tạo cơ sở dữ liệu

Mở terminal tại thư mục dự án và chạy:

```bash
mysql -u root -p < database/quanlyphongtro.sql
```

> ⚠️ File `quanlyphongtro.sql` có `DROP TABLE` — chỉ dùng khi tạo mới hoặc muốn đặt lại
> dữ liệu mẫu. Nếu CSDL đang có dữ liệu thật, tuyệt đối không chạy lại file này.
>
> Trên Windows dùng Laragon, có thể chạy trực tiếp (root không mật khẩu):
> `"K:\Apps\Laragon\bin\mysql\mysql-8.4.3-winx64\bin\mysql.exe" -u root < database\quanlyphongtro.sql`

Hoặc mở file `database/quanlyphongtro.sql` bằng MySQL Workbench / phpMyAdmin rồi Execute.
File SQL tự tạo database `quanlyphongtro`, 7 bảng và dữ liệu mẫu
(5 tài khoản, 8 phòng, 5 dịch vụ, 3 hợp đồng, 5 hóa đơn, 4 yêu cầu, 3 thông báo).

### 6.3. Cấu hình kết nối

Mặc định trong `src/main/java/dal/KetNoiCSDL.java`:

```java
URL      = "jdbc:mysql://localhost:3306/quanlyphongtro?..."
USERNAME = "root"
PASSWORD = ""
```

Nếu MySQL có mật khẩu, sửa trực tiếp `PASSWORD`, hoặc không sửa code mà truyền khi chạy Tomcat:

```bash
set DB_USERNAME=root
set DB_PASSWORD=1234567890
```

hoặc system property `-Ddb.username=root -Ddb.password=1234567890`.
Thứ tự ưu tiên: system property → biến môi trường → giá trị mặc định.

### 6.4. Build WAR

```bash
mvn clean package
```

Kết quả: `target/QuanLyPhongTro.war`.

### 6.5. Deploy lên Tomcat

Cách 1 — copy WAR:

```bash
copy target\QuanLyPhongTro.war <TOMCAT_HOME>\webapps\
```

Khởi động Tomcat (`bin\startup.bat`) và mở:
**http://localhost:8080/QuanLyPhongTro/**

Cách 2 — chạy trong IDE (Eclipse/IntelliJ/NetBeans):

1. Import thư mục dự án dưới dạng **Maven Project**.
2. Cấu hình **Tomcat 10** làm server runtime.
3. Add project vào server → Run.
4. Truy cập `http://localhost:8080/QuanLyPhongTro/`.

> Trang gốc `trang-mo-dau.jsp` tự redirect về `/home`. Nếu đổi `<finalName>` trong `pom.xml`
> thì đường dẫn context cũng đổi theo tên WAR.

### 6.6. Đăng nhập thử

- Quản trị: `admin` / `123456`
- Người thuê: `tenant1` / `123456`

### 6.7. Chạy nhanh sau khi khởi động lại máy (Windows)

Trong thư mục dự án có sẵn 2 file tiện dụng, chỉ cần double-click:

| File | Chức năng |
| --- | --- |
| `khoi-dong.bat` | Tự bật MySQL (Laragon) nếu chưa chạy, bật Tomcat 10.1, chờ sẵn sàng rồi mở trình duyệt tại `http://localhost:8080/QuanLyPhongTro/` |
| `tat.bat` | Tắt Tomcat (giữ MySQL cho các dự án khác) |
| `tat.bat all` | Tắt cả Tomcat và MySQL (Laragon) |

Các script dùng đường dẫn cố định: `K:\Apps\jdk-17`, `K:\Apps\apache-maven-3.9.16`,
`K:\Apps\apache-tomcat-10.1.62`, `K:\Apps\Laragon\bin\mysql\mysql-8.4.3-winx64`.
Nếu di chuyển thư mục cài đặt, chỉnh lại các biến ở đầu file.

## 7. Bảng đường dẫn chính

### Công khai

| URL | Chức năng |
| --- | --- |
| `/home` | Trang chủ |
| `/rooms` | Danh sách + tìm kiếm/lọc phòng |
| `/rooms/detail?id=1` | Chi tiết phòng |
| `/posts`, `/posts/detail?id=1` | Thông báo |
| `/login`, `/register`, `/logout` | Xác thực |
| `/profile` | Hồ sơ cá nhân (cần đăng nhập) |

### Người thuê (`NGUOI_THUE`)

| URL | Chức năng |
| --- | --- |
| `/tenant/dashboard` | Tổng quan |
| `/tenant/contracts` | Hợp đồng của tôi |
| `/tenant/invoices`, `/tenant/invoices?id=1` | Danh sách / chi tiết hóa đơn |
| `/tenant/requests` | Gửi và theo dõi yêu cầu |

### Quản trị (`QUAN_TRI`)

| URL | Chức năng |
| --- | --- |
| `/admin/dashboard` | Bảng điều khiển thống kê |
| `/admin/rooms` | Danh sách phòng; `?action=form&id=` thêm/sửa |
| `/admin/tenants` | Người thuê; `?action=form&id=` thêm/sửa |
| `/admin/contracts` | Hợp đồng; `?action=form`, `?action=end&id=` |
| `/admin/invoices` | Hóa đơn; `?action=form`, `?action=detail&id=`, `?action=paid&id=` |
| `/admin/services` | Bảng giá dịch vụ |
| `/admin/requests` | Yêu cầu; `?action=detail&id=` |
| `/admin/posts` | Thông báo; `?action=form&id=` |

## 8. Quy tắc nghiệp vụ đã cài đặt

1. **Phân quyền**: `BoLocXacThuc` chặn người chưa đăng nhập (chuyển tới `/login?next=...`),
   chặn người thuê vào `/admin/*` và quản trị vào `/tenant/*` (HTTP 403).
2. **Trạng thái phòng**:
   - `CON_TRONG` → có thể tạo hợp đồng hoặc chuyển `BAO_TRI`.
   - `BAO_TRI` → có thể chuyển lại `CON_TRONG`.
   - `DA_THUE` → chỉ được thay đổi khi kết thúc hợp đồng (không cho sửa tay).
3. **Hợp đồng**:
   - Chỉ tạo cho phòng `CON_TRONG` và người thuê `NGUOI_THUE`.
   - Một phòng chỉ có tối đa 1 hợp đồng `HIEU_LUC`; một người thuê cũng chỉ có 1 hợp đồng `HIEU_LUC`.
   - Tạo hợp đồng dùng transaction: khóa dòng phòng (`SELECT ... FOR UPDATE`), thêm hợp đồng,
     chuyển phòng `DA_THUE`, commit.
   - Kết thúc hợp đồng dùng transaction: đặt `DA_KET_THUC`, cập nhật `ngay_ket_thuc` nếu trống,
     trả phòng về `CON_TRONG`.
4. **Hóa đơn**:
   - Chỉ lập cho hợp đồng `HIEU_LUC`; mỗi hợp đồng + tháng (`yyyy-MM`) là duy nhất.
   - Chỉ số mới ≥ chỉ số cũ; tổng tiền tính theo công thức ở mục 5.3.
   - Chỉ hóa đơn `CHUA_THANH_TOAN` được sửa/xóa; ghi nhận thanh toán sẽ lưu `ngay_thanh_toan`.
   - Chỉ số cũ được gợi ý từ hóa đơn gần nhất của hợp đồng.
5. **Xóa dữ liệu**: không xóa được phòng/người thuê đã có hợp đồng (khóa ngoại);
   hướng dẫn thay thế là chuyển phòng sang bảo trì hoặc khóa tài khoản.
6. **Tài khoản**: mật khẩu băm SHA-256; tài khoản bị khóa (`trang_thai = 0`) không đăng nhập được;
   đăng ký công khai luôn tạo vai trò `NGUOI_THUE`.
7. **Yêu cầu**: người thuê chỉ hủy được yêu cầu `CHO_XU_LY` của chính mình; quản lý phản hồi
   và chuyển trạng thái, lưu thời điểm phản hồi.

## 9. Kết quả kiểm thử (đã chạy thực tế)

Đồ án đã được build bằng Maven, triển khai trên **Tomcat 10.1.34** kết nối **MySQL 8.4.3**
và kiểm thử các luồng sau:

| STT | Kịch bản | Kết quả |
| --- | --- | --- |
| 1 | `mvn clean package` | ✅ BUILD SUCCESS, tạo `target/QuanLyPhongTro.war` |
| 2 | Mở `/`, `/home`, `/rooms`, `/rooms/detail?id=2`, `/posts`, `/posts/detail?id=1` | ✅ HTTP 200, tiếng Việt đúng |
| 3 | Truy cập `/admin/dashboard` khi chưa đăng nhập | ✅ 302 → `/login?next=%2Fadmin%2Fdashboard` |
| 4 | Người thuê mở `/admin/rooms` | ✅ HTTP 403, trang lỗi tùy chỉnh |
| 5 | Admin mở `/tenant/dashboard` | ✅ HTTP 403 |
| 6 | Đăng nhập `admin/123456` và `tenant1/123456` | ✅ chuyển đúng bảng điều khiển theo vai trò |
| 7 | Đăng ký tài khoản mới → đăng nhập | ✅ tạo user `NGUOI_THUE`, đăng nhập thành công |
| 8 | Người thuê gửi yêu cầu; admin phản hồi | ✅ lưu DB, hiển thị phản hồi |
| 9 | Tạo hóa đơn 2026-12: 2.500.000 + 30 kWh×3.500 + 5 m³×15.000 + 200.000 | ✅ tổng = **2.880.000 đ** |
| 10 | Sửa hóa đơn: 2.500.000 + 50×3.500 + 8×15.000 + 100.000 | ✅ tổng = **2.895.000 đ** |
| 11 | Tạo trùng hóa đơn cùng hợp đồng/tháng | ✅ bị chặn, không thêm bản ghi |
| 12 | Xóa hóa đơn đã thanh toán | ✅ bị chặn; hoàn tác về chưa thu rồi xóa thành công |
| 13 | Tạo hợp đồng phòng P102 | ✅ phòng chuyển `DA_THUE`, thông báo đúng số phòng |
| 14 | Tạo hợp đồng thứ 2 cho cùng người thuê | ✅ bị chặn kèm thông báo hợp đồng hiện có |
| 15 | Kết thúc hợp đồng | ✅ hợp đồng `DA_KET_THUC`, phòng về `CON_TRONG` |
| 16 | Khóa tài khoản `tenant1` rồi đăng nhập | ✅ báo "Tài khoản đã bị khóa" |
| 17 | Cập nhật hồ sơ, tạo thông báo, tạo dịch vụ | ✅ dữ liệu lưu đúng |

## 10. Lỗi thường gặp và cách khắc phục

| Hiện tượng | Nguyên nhân / cách xử lý |
| --- | --- |
| `Communications link failure` | MySQL chưa chạy hoặc sai cổng 3306. Khởi động MySQL (Laragon/XAMPP/Dịch vụ hệ thống). |
| `Access denied for user 'root'` | Sai mật khẩu. Sửa `PASSWORD` trong `KetNoiCSDL` hoặc đặt `DB_PASSWORD`. |
| `Unknown database 'quanlyphongtro'` | Chưa import `database/quanlyphongtro.sql`. |
| Trang 404 khi mở `localhost:8080/` | Phải thêm context path: `/QuanLyPhongTro/`. |
| Lỗi 500 khi mở JSP: `jakarta.tags.core` không tìm thấy | Thiếu JSTL trong WAR. Chạy `mvn clean package` để Maven đóng gói đủ `jakarta.servlet.jsp.jstl*.jar`. |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | WAR thiếu MySQL Connector/J (kiểm tra `WEB-INF/lib`). |
| Lỗi biên dịch `package jakarta.servlet does not exist` | Đang dùng Tomcat 9/JDK quá cũ. Dùng JDK 17+ và Tomcat 10. |
| Tiếng Việt bị lỗi font | CSDL phải `utf8mb4`; kết nối có `characterEncoding=UTF-8`; giữ `BoLocMaHoa`. |
| `Public Key Retrieval is not allowed` | URL JDBC đã có `allowPublicKeyRetrieval=true`; nếu tự đổi URL hãy giữ tham số này. |
| Cổng 8080 bị chiếm | Đổi `port` trong `conf/server.xml` của Tomcat hoặc tắt ứng dụng đang dùng cổng. |
| `Table doesn't exist` sau khi đổi tên CSDL | Cập nhật lại URL trong `KetNoiCSDL`. |

## 11. Ghi chú kỹ thuật và hướng phát triển

- Đồ án dùng **SHA-256** để băm mật khẩu cho đơn giản, đúng phạm vi môn học. Thực tế nên dùng
  **BCrypt/Argon2 có salt** và bổ sung **CSRF token**, giới hạn đăng nhập sai, HTTPS.
- JDBC dùng `PreparedStatement` cho mọi truy vấn có tham số → hạn chế SQL Injection;
  JSP dùng `<c:out>` cho dữ liệu người dùng nhập → hạn chế XSS.
- Có thể mở rộng: tải ảnh phòng lên, gửi email/thông báo, xuất PDF hóa đơn, biểu đồ doanh thu
  theo năm, thanh toán trực tuyến, nhật ký thao tác, phân trang người thuê.
- Báo cáo đồ án gợi ý: xem thêm [`docs/BAO_CAO_DO_AN.md`](docs/BAO_CAO_DO_AN.md).

---

**Sinh viên thực hiện:** _cập nhật họ tên / MSSV / lớp tại đây._
**Giảng viên hướng dẫn:** _cập nhật tại đây._




