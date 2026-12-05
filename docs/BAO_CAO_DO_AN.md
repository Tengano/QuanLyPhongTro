# BÁO CÁO ĐỒ ÁN
## Ứng dụng Java phát triển Website quản lý phòng trọ

**Công nghệ:** Servlet/JSP + JDBC + MySQL (Jakarta EE 9) — mô hình MVC

**Sinh viên thực hiện:** ....................................................  
**MSSV:** ...................... **Lớp:** ......................  
**Giảng viên hướng dẫn:** ....................................................  
**Năm học:** 2026 - 2027

---

## Mục lục gợi ý

1. Tổng quan đề tài
2. Cơ sở lý thuyết và công nghệ
3. Phân tích và thiết kế hệ thống
4. Cài đặt chương trình
5. Kiểm thử và đánh giá
6. Kết luận và hướng phát triển
7. Tài liệu tham khảo
8. Phụ lục

---

## Chương 1. Tổng quan đề tài

### 1.1. Lý do chọn đề tài

Nhu cầu thuê phòng trọ tại các thành phố lớn ngày càng tăng. Việc quản lý thủ công bằng
sổ sách hoặc bảng tính dễ phát sinh sai sót: nhầm chỉ số điện nước, bỏ sót hóa đơn, không
theo dõi được ngày hết hạn hợp đồng, khó tổng hợp doanh thu. Một website quản lý phòng trọ
giúp chủ nhà và người thuê trao đổi thông tin minh bạch, giảm thao tác giấy tờ.

### 1.2. Mục tiêu

- Xây dựng website cho phép **hiển thị phòng trống**, tìm kiếm và lọc phòng.
- Số hóa **hợp đồng thuê**, **hóa đơn điện nước**, **yêu cầu sửa chữa**, **thông báo**.
- Cung cấp **bảng điều khiển thống kê** doanh thu, tỷ lệ lấp đầy, công nợ cho chủ nhà.
- Áp dụng đúng kiến trúc **MVC**, Servlet/JSP, JDBC, MySQL theo yêu cầu môn học.

### 1.3. Phạm vi

- Hệ thống phục vụ một khu trọ (nhiều phòng, nhiều người thuê).
- Không xử lý thanh toán trực tuyến; hóa đơn được ghi nhận thanh toán thủ công.
- Phân quyền hai vai trò: `QUAN_TRI` (ban quản lý) và `NGUOI_THUE` (người thuê).

### 1.4. Đối tượng sử dụng

| Tác nhân | Nhu cầu |
| --- | --- |
| Khách | Tìm hiểu khu trọ, xem phòng trống, đăng ký thuê |
| Người thuê | Xem hợp đồng/hóa đơn, gửi phản ánh, cập nhật hồ sơ |
| Ban quản lý | Quản lý phòng, người thuê, hợp đồng, hóa đơn, thông báo, doanh thu |

---

## Chương 2. Cơ sở lý thuyết và công nghệ

### 2.1. Kiến trúc MVC

- **Model**: các lớp POJO (`model/NguoiDung`, `model/Phong`, …) và tầng dữ liệu `dal` (DAO + JDBC).
- **View**: JSP đặt trong `WEB-INF/views` để không truy cập trực tiếp, dùng JSTL/EL hiển thị.
- **Controller**: các Servlet nhận request, gọi DAO, đặt dữ liệu vào `request`, forward tới JSP.

Luồng xử lý:

```mermaid
flowchart LR
    A[Người dùng] -->|HTTP| B[Filter UTF-8 / Auth]
    B --> C[Servlet Controller]
    C --> D[DAO - JDBC]
    D --> E[(MySQL)]
    E --> D --> C
    C -->|set attribute + forward| F[JSP View]
    F -->|HTML| A
```

### 2.2. Servlet và JSP

- Servlet 5.0 (`jakarta.servlet`) xử lý GET/POST, ánh xạ bằng `@WebServlet`.
- JSP 3.0 hiển thị dữ liệu; JSTL 2.0 dùng các thẻ `c:forEach`, `c:if`, `c:choose`,
  `fmt:formatNumber`, `fmt:formatDate`.
- `web.xml` cấu hình welcome file, session timeout và trang lỗi 403/404/500.

### 2.3. JDBC

- `KetNoiCSDL` mở kết nối bằng `DriverManager`, các DAO kế thừa và dùng chung `Connection`.
- Dùng `PreparedStatement` để truyền tham số, đóng tài nguyên bằng try-with-resources.
- Transaction cho nghiệp vụ tạo/kết thúc hợp đồng (`setAutoCommit(false)`, `commit`, `rollback`).

### 2.4. MySQL

- CSDL `quanlyphongtro`, charset `utf8mb4`, engine InnoDB, có khóa ngoại và chỉ mục.
- Ràng buộc `UNIQUE(hop_dong_id, thang)` bảo đảm mỗi hợp đồng chỉ có một hóa đơn mỗi tháng.

### 2.5. Bảo mật cơ bản

- Mật khẩu băm SHA-256 (`TienIchMatKhau`).
- `BoLocXacThuc` kiểm tra session và vai trò trước khi vào khu vực bảo vệ.
- `<c:out>` escape dữ liệu hiển thị; `PreparedStatement` chống SQL Injection.

---

## Chương 3. Phân tích và thiết kế hệ thống

### 3.1. Danh sách chức năng

**Khách / Người thuê**

1. Xem trang chủ, danh sách phòng, chi tiết phòng.
2. Tìm kiếm, lọc theo trạng thái, khoảng giá, sắp xếp.
3. Đăng ký, đăng nhập, đăng xuất.
4. Xem và cập nhật hồ sơ, đổi mật khẩu.
5. Xem hợp đồng, hóa đơn, trạng thái thanh toán.
6. Gửi/hủy yêu cầu, xem phản hồi của ban quản lý.

**Quản trị**

1. Bảng điều khiển thống kê phòng, người thuê, hợp đồng, doanh thu, công nợ.
2. CRUD phòng trọ, đổi trạng thái phòng.
3. CRUD người thuê, khóa/mở khóa tài khoản.
4. Tạo/sửa/kết thúc hợp đồng.
5. Tạo/sửa/xóa hóa đơn, ghi nhận thanh toán.
6. CRUD bảng giá dịch vụ.
7. Phản hồi yêu cầu của người thuê.
8. CRUD thông báo.

### 3.2. Biểu đồ ca sử dụng (mức tổng quát)

```mermaid
flowchart TB
    subgraph Khách
        K1[Xem phòng]
        K2[Tìm kiếm / lọc]
        K3[Đăng ký / đăng nhập]
    end
    subgraph Người thuê
        T1[Xem hợp đồng]
        T2[Xem hóa đơn]
        T3[Gửi yêu cầu]
        T4[Cập nhật hồ sơ]
    end
    subgraph Quản trị
        A1[Quản lý phòng]
        A2[Quản lý người thuê]
        A3[Quản lý hợp đồng]
        A4[Quản lý hóa đơn]
        A5[Quản lý dịch vụ]
        A6[Phản hồi yêu cầu]
        A7[Quản lý thông báo]
        A8[Xem bảng điều khiển]
    end
```

### 3.3. Thiết kế cơ sở dữ liệu

Bảy bảng: `nguoi_dung`, `phong`, `dich_vu`, `hop_dong`, `hoa_don`, `yeu_cau`, `thong_bao`.
Chi tiết cột, kiểu dữ liệu và quan hệ trình bày trong `README.md` (mục 5) và file
`database/quanlyphongtro.sql`.

Quan hệ chính:

- `phong (1) — (n) hop_dong`
- `nguoi_dung (1) — (n) hop_dong`
- `hop_dong (1) — (n) hoa_don`
- `nguoi_dung (1) — (n) yeu_cau`; `phong (1) — (n) yeu_cau`
- `nguoi_dung (1) — (n) thong_bao`

### 3.4. Thiết kế giao diện

- Khu vực công khai: trang chủ, danh sách phòng dạng thẻ, chi tiết phòng, thông báo.
- Khu người thuê: bảng điều khiển, bảng hóa đơn, chi tiết hóa đơn dạng phiếu, danh sách yêu cầu.
- Khu quản trị: thanh bên cố định, bảng điều khiển thẻ số liệu + biểu đồ cột doanh thu,
  bảng quản lý có bộ lọc và phân trang, biểu mẫu thêm/sửa.
- Giao diện tương thích màn hình bằng CSS Grid/Flexbox, có trạng thái màu cho nhãn.

### 3.5. Thiết kế xử lý (ví dụ)

**Tạo hợp đồng**

```mermaid
sequenceDiagram
    participant Admin
    participant Servlet as QuanTriHopDongServlet
    participant DAO as HopDongDAO
    participant DB as MySQL
    Admin->>Servlet: POST /admin/contracts (phòng, người thuê, thời hạn)
    Servlet->>DAO: insert(contract)
    DAO->>DB: BEGIN; SELECT phòng FOR UPDATE
    DAO->>DB: INSERT hop_dong; UPDATE phong SET DA_THUE
    DAO->>DB: COMMIT
    DAO-->>Servlet: true/false
    Servlet-->>Admin: redirect + thông báo
```

**Lập hóa đơn**

1. Admin chọn hợp đồng đang hiệu lực.
2. Hệ thống lấy hóa đơn gần nhất → gợi ý chỉ số cũ.
3. Nhập chỉ số mới, đơn giá, phí khác.
4. Server kiểm tra chỉ số mới ≥ cũ, trùng tháng, tính tổng tiền và lưu `CHUA_THANH_TOAN`.
5. Khi thu tiền: cập nhật `DA_THANH_TOAN` + `ngay_thanh_toan`.

---

## Chương 4. Cài đặt chương trình

### 4.1. Môi trường

- JDK 17, Maven 3.9, MySQL 8.4, Tomcat 10.1
- Dự án Maven packaging `war`, `finalName = QuanLyPhongTro`
- Thư viện: `jakarta.servlet-api` (provided), `jakarta.servlet.jsp-api` (provided),
  JSTL 2.0 (api + impl), `mysql-connector-j 8.0.32`

### 4.2. Các thành phần chính

| Tầng | Lớp tiêu biểu | Nhiệm vụ |
| --- | --- | --- |
| Controller | `TrangChuServlet`, `DanhSachPhongServlet`, `DangNhapServlet`, `QuanTriHoaDonServlet`, … | Nhận request, kiểm tra dữ liệu, gọi DAO, forward JSP |
| Filter | `BoLocMaHoa`, `BoLocXacThuc` | UTF-8, xác thực & phân quyền |
| DAO | `NguoiDungDAO`, `PhongDAO`, `HopDongDAO`, `HoaDonDAO`, … | Câu lệnh SQL, mapping `ResultSet` → model |
| Model | `NguoiDung`, `Phong`, `HopDong`, `HoaDon`, … | Chứa dữ liệu + getter tính toán (`getElectricUsage`, `getMonthLabel`, …) |
| Util | `TienIchMatKhau`, `TienIchWeb` | Băm mật khẩu, parse tham số, flash message |
| View | 30+ file JSP | Hiển thị, dùng JSTL/EL, include layout dùng chung |

### 4.3. Một số đoạn mã tiêu biểu

**Kiểm tra quyền trong `BoLocXacThuc`:**

```java
if (user == null) {
    String encoded = URLEncoder.encode(path, StandardCharsets.UTF_8);
    resp.sendRedirect(req.getContextPath() + "/login?next=" + encoded);
    return;
}
if (path.startsWith("/admin") && !user.isAdmin()) {
    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
    return;
}
if (path.startsWith("/tenant") && !user.isTenant()) {
    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
    return;
}
chain.doFilter(request, response);
```

**Transaction tạo hợp đồng (`HopDongDAO`):**

```java
connection.setAutoCommit(false);
// khóa phòng, kiểm tra còn trống
// INSERT hop_dong ...
// UPDATE phong SET trang_thai = 'DA_THUE' WHERE id = ?
connection.commit();
```

Nếu phòng không còn trống hoặc lỗi SQL → `rollback()` và trả `false`.

**Tính tổng tiền hóa đơn (`HoaDon.recalculateTotal`):**

```java
public void recalculateTotal() {
    this.totalAmount = roomFee
            + getElectricUsage() * electricPrice
            + getWaterUsage() * waterPrice
            + otherFee;
}
```

**Hiển thị tiền Việt trong JSP:**

```jsp
<fmt:setLocale value="vi_VN" />
<fmt:formatNumber value="${room.price}" type="number" maxFractionDigits="0" /> đ
```

### 4.4. Giao diện

- Trang chủ: khối giới thiệu nền chuyển sắc, số liệu phòng, thẻ phòng, thông báo.
- Danh sách phòng: bộ lọc 5 tiêu chí + lưới thẻ + phân trang.
- Chi tiết phòng: ảnh lớn, bảng thông số, nút liên hệ.
- Người thuê: bảng điều khiển 3 thẻ số liệu, hợp đồng, hóa đơn dạng phiếu in được.
- Quản trị: thanh bên 8 mục, bảng điều khiển biểu đồ, bảng dữ liệu + biểu mẫu.
- Màu trạng thái: xanh (còn trống/đã thu/hoàn tất), đỏ (đã thuê/chưa thu/chờ),
  vàng (bảo trì/đang xử lý).

### 4.5. Xử lý lỗi và tiếng Việt

- `BoLocMaHoa` đặt UTF-8 cho request/response.
- CSDL `utf8mb4`; URL JDBC có `useUnicode=true&characterEncoding=UTF-8`.
- `web.xml` ánh xạ 403/404/500 và `Throwable` tới `loi.jsp` hiển thị thân thiện.
- DAO bắt `SQLException`, in stack trace và trả kết quả rỗng/false để servlet thông báo.

---

## Chương 5. Kiểm thử và đánh giá

### 5.1. Phương pháp

- Build WAR bằng Maven, deploy lên Tomcat 10.1.34, dùng MySQL 8.4.3 với dữ liệu mẫu.
- Kiểm thử chức năng (functional test) thủ công qua HTTP cho cả 3 vai trò.
- Kiểm thử các trường hợp biên: trùng hóa đơn, chỉ số âm/giảm, phòng đã thuê,
  người thuê có hợp đồng thứ 2, tài khoản bị khóa, sai quyền truy cập.

### 5.2. Kết quả

Xem bảng 17 kịch bản tại `README.md` mục 9. Tất cả kịch bản đều đạt:

- 100% trang công khai và trang quản trị trả HTTP 200 khi có quyền.
- Chuyển hướng đúng khi chưa đăng nhập; 403 khi sai vai trò; 404 có trang lỗi riêng.
- Tính tiền hóa đơn chính xác theo công thức; chặn dữ liệu không hợp lệ.
- Transaction hợp đồng hoạt động: phòng đổi trạng thái đồng bộ với hợp đồng.

### 5.3. Hạn chế

- Chưa có kiểm thử tự động (JUnit) cho DAO/Servlet.
- Chưa có CSRF token, chưa giới hạn số lần đăng nhập sai.
- Mật khẩu dùng SHA-256 không salt (đủ cho đồ án, chưa đủ cho production).
- Chưa hỗ trợ tải ảnh phòng lên; ảnh minh họa dùng SVG có sẵn.

---

## Chương 6. Kết luận và hướng phát triển

### 6.1. Kết quả đạt được

- Hoàn thiện website quản lý phòng trọ với đầy đủ nghiệp vụ cơ bản: phòng, người thuê,
  hợp đồng, hóa đơn, dịch vụ, yêu cầu, thông báo, thống kê.
- Áp dụng đúng MVC, tách bạch controller – DAO – model – view.
- Sử dụng JDBC `PreparedStatement`, transaction, khóa ngoại và ràng buộc dữ liệu.
- Giao diện tiếng Việt, tương thích màn hình, có phân quyền rõ ràng.

### 6.2. Hướng phát triển

1. Bổ sung JUnit test cho DAO và các tiện ích.
2. Tải ảnh phòng lên, nén ảnh, lưu file.
3. Xuất hóa đơn PDF/Excel, gửi email nhắc nợ tự động.
4. Biểu đồ doanh thu theo năm, thống kê công nợ theo khách.
5. Đăng nhập bằng Google, quên mật khẩu qua email.
6. Bổ sung CSRF, giới hạn tần suất yêu cầu, phân quyền chi tiết theo chức năng.
7. Chuyển sang Hibernate/JPA hoặc Spring Boot nếu mở rộng quy mô.

---

## Chương 7. Tài liệu tham khảo

1. Jakarta Servlet Specification 5.0 — Eclipse Foundation.
2. Jakarta Server Pages Specification 3.0; Jakarta Standard Tag Library 2.0.
3. Oracle Java SE 17 API — `java.sql`, `java.time`.
4. MySQL 8.0 Reference Manual — Data Types, InnoDB, Foreign Keys.
5. MySQL Connector/J 8.0 Developer Guide.
6. Apache Tomcat 10 Documentation — Deployment, JSP/JSTL.

---

## Chương 8. Phụ lục

### 8.1. Tài khoản demo

| Tài khoản | Mật khẩu | Vai trò |
| --- | --- | --- |
| admin | 123456 | Quản trị |
| tenant1 | 123456 | Người thuê (P101) |
| tenant2 | 123456 | Người thuê (P201) |
| tenant3 | 123456 | Người thuê (hợp đồng đã kết thúc) |
| tenant4 | 123456 | Người thuê (tài khoản bị khóa) |

### 8.2. Lệnh nhanh

```bash
# Tạo CSDL
mysql -u root -p < database/quanlyphongtro.sql

# Build
mvn clean package

# Deploy
copy target\QuanLyPhongTro.war C:\apache-tomcat-10.1.34\webapps\
```

### 8.3. Checklist nộp bài

- [ ] File WAR hoặc mã nguồn đầy đủ
- [ ] File `database/quanlyphongtro.sql`
- [ ] Báo cáo đồ án (file này) + ảnh chụp màn hình
- [ ] Slide thuyết trình (10 - 15 slide)
- [ ] Điền họ tên, MSSV, lớp ở trang bìa và README



