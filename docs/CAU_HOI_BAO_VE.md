# Câu hỏi thường gặp khi bảo vệ đồ án — KN Quản lý phòng trọ

Tài liệu ôn nhanh: các câu hỏi giáo viên hay hỏi về **logic** và câu trả lời khái quát
(chỉ nêu ý chính "vì sao"). Phạm vi đồ án đã được lược bớt còn các chức năng cốt lõi:
đăng nhập/phân quyền, xem phòng, quản lý phòng – người thuê – hợp đồng – hóa đơn,
hồ sơ cá nhân (đã bỏ Thông báo, Yêu cầu, Bảng giá dịch vụ và biểu đồ doanh thu).

## 1. Tổng quan & kiến trúc

**1. Hệ thống có những chức năng chính nào?**
Ba nhóm: khách (xem phòng, đăng ký); người thuê (xem hợp đồng, hóa đơn, hồ sơ); quản lý
(quản lý phòng, người thuê, hợp đồng, hóa đơn + bảng điều khiển thống kê).

**2. Vì sao dùng mô hình MVC?**
Tách giao diện (JSP) – xử lý (Servlet) – dữ liệu (DAO) để dễ đọc, dễ sửa, không lặp code;
JSP đặt trong `WEB-INF/views` nên muốn vào phải qua controller.

**3. Một request đi qua những tầng nào?**
`Filter UTF-8 → Filter xác thực → Servlet → DAO (JDBC) → MySQL → Servlet gắn dữ liệu → forward JSP`.

**4. Vì sao dùng Servlet/JSP/JDBC thuần mà không dùng framework?**
Đúng yêu cầu môn Java Web và giúp hiểu bản chất: vòng đời request, session, JDBC,
`PreparedStatement`; code gọn, dễ giải thích từng dòng.

**5. Hai Filter dùng để làm gì?**
`BoLocMaHoa` ép UTF-8 cho mọi request/response (không lỗi tiếng Việt);
`BoLocXacThuc` kiểm tra đăng nhập + vai trò cho `/admin/*`, `/tenant/*`, `/profile`
→ phân quyền tập trung một chỗ thay vì lặp lại ở từng servlet.

**6. Kết nối CSDL được mở/đóng thế nào?**
`KetNoiCSDL` mở `Connection` trong constructor và implements `AutoCloseable`;
các DAO kế thừa, servlet dùng `try (XxxDAO dao = new XxxDAO()) { ... }` nên kết nối
luôn được đóng. (Hạn chế: mỗi request mở một kết nối, chưa dùng connection pool.)

**7. DAO là gì, vì sao tách riêng khỏi Servlet?**
DAO gom toàn bộ câu SQL của một bảng; servlet chỉ nhận tham số, gọi DAO, chọn trang JSP
→ khi đổi câu SQL chỉ sửa một nơi, logic nghiệp vụ không dính JDBC.

## 2. Xác thực & phân quyền

**8. Đăng nhập xử lý thế nào?**
Tìm tài khoản theo tên đăng nhập → so khớp mật khẩu với chuỗi băm → kiểm tra tài khoản
không bị khóa → hủy session cũ, tạo session mới (chống session fixation) → lưu `currentUser`
vào session → chuyển hướng theo vai trò (`/admin/dashboard` hoặc `/tenant/dashboard`).

**9. Vì sao băm mật khẩu (SHA-256) mà không lưu thô?**
Không ai đọc được mật khẩu thật, kể cả quản trị; lộ CSDL vẫn khó đoán. (Hạn chế: SHA-256
chưa có muối — hướng nâng cấp là BCrypt/PBKDF2.)

**10. Phân quyền dựa vào đâu?**
Vai trò lưu trong DB (`QUAN_TRI`/`NGUOI_THUE`) → lưu vào session khi đăng nhập.
Filter chặn theo tiền tố URL; các trang người thuê còn lọc theo `user.getId()` lấy từ session.

**11. Vì sao người thuê xem chi tiết hóa đơn phải so `tenantId`?**
Chống IDOR: nếu không kiểm tra, chỉ cần sửa `?id=` là xem được hóa đơn người khác;
so với id trong session thì chỉ xem được dữ liệu của chính mình.

**12. Vì sao người đăng ký không thể tự nhận vai trò admin?**
`DangKyServlet` luôn gán cứng vai trò `NGUOI_THUE`, không lấy vai trò từ dữ liệu client gửi lên.

**13. Chống SQL Injection bằng cách nào?**
Mọi câu SQL dùng `PreparedStatement` với tham số `?`; riêng phần sắp xếp dùng danh sách
trắng (`switch`) thay vì ghép chuỗi từ tham số.

**14. Chống XSS bằng cách nào?**
In dữ liệu người dùng bằng `<c:out>` (tự escape HTML); không in chuỗi thô bằng EL.

**15. Vì sao sau khi lưu phải `sendRedirect` mà không `forward`?**
Redirect tạo request mới nên người dùng bấm F5 không bị gửi lại form (tránh tạo trùng dữ liệu);
`forward` chỉ dùng khi cần hiển thị lại form kèm thông báo lỗi.

**16. Flash message là gì?**
Thông báo lưu vào session, hiển thị ở trang kế tiếp rồi xóa — chính là mẫu Post/Redirect/Get
để báo "Đã lưu..." mà không lặp thao tác.

## 3. Nghiệp vụ chính

**17. Trạng thái phòng và ràng buộc?**
`CON_TRONG`, `DA_THUE`, `BAO_TRI`. `DA_THUE` chỉ do nghiệp vụ hợp đồng cập nhật; phòng đang
thuê không xóa được (khóa ngoại) và không đổi trạng thái thủ công → luôn khớp với hợp đồng.

**18. Tạo hợp đồng chạy thế nào?**
Kiểm tra phòng còn trống, người thuê chưa có hợp đồng hiệu lực; sau đó trong một transaction:
`SELECT ... FOR UPDATE` khóa dòng phòng (tránh 2 người cùng thuê một phòng) → `INSERT hop_dong`
→ `UPDATE phong = DA_THUE` → commit; lỗi thì rollback.

**19. Vì sao dùng transaction khi tạo/kết thúc hợp đồng?**
Hai bảng phải thay đổi cùng lúc (tính nguyên tử ACID); nếu không, có thể xảy ra trạng thái
nửa vời: đã có hợp đồng nhưng phòng vẫn ghi "còn trống" (hoặc ngược lại).

**20. Kết thúc hợp đồng làm gì?**
Transaction: khóa hợp đồng, kiểm tra đang `HIEU_LUC` → chuyển `DA_KET_THUC`, cập nhật ngày
kết thúc là hôm nay → trả phòng về `CON_TRONG`.

**21. Vì sao không xóa hợp đồng?**
Phải giữ lịch sử thuê (hóa đơn tham chiếu tới hợp đồng); muốn thuê lại thì tạo hợp đồng mới.

**22. Công thức tính hóa đơn?**
Tổng = tiền phòng + (điện mới − điện cũ) × đơn giá điện + (nước mới − nước cũ) × đơn giá nước
+ phí khác. Công thức viết một chỗ trong `HoaDon.recalculateTotal()`; JSP chỉ hiển thị.

**23. Vì sao chỉ số mới phải ≥ chỉ số cũ?**
Chỉ số đồng hồ chỉ tăng; chặn ở servlet để không tạo hóa đơn vô lý/âm.

**24. Vì sao gợi ý chỉ số cũ từ hóa đơn gần nhất?**
Chỉ số mới của kỳ trước chính là chỉ số cũ của kỳ sau → giảm nhập tay, tránh sai lệch giữa
các kỳ. Đơn giá điện/nước gợi ý sẵn 3.500 đ/kWh, 15.000 đ/m³ và sửa được trên biểu mẫu.

**25. Vì sao mỗi hợp đồng chỉ có một hóa đơn mỗi tháng?**
Ràng buộc `UNIQUE(hop_dong_id, thang)` ở DB + kiểm tra trùng ở servlet → không lập trùng kỳ.

**26. Vì sao hóa đơn đã thanh toán không được sửa/xóa?**
Là chứng từ đã thu tiền, sửa sẽ lệch doanh thu/đối soát; muốn sửa phải bấm "Hoàn tác" để
chuyển về chưa thanh toán trước (`markUnpaid`).

**27. Doanh thu tháng tính thế nào?**
`SUM(tong_tien)` các hóa đơn `DA_THANH_TOAN` có `thang` = tháng hiện tại (`yyyy-MM`).

**28. Khóa tài khoản khác gì xóa tài khoản?**
Khóa chỉ đổi cột `trang_thai` → chặn đăng nhập nhưng giữ dữ liệu; xóa bị chặn khi người thuê
đã có hợp đồng (khóa ngoại), nên khóa là cách an toàn.

**29. Tìm kiếm/lọc/phân trang làm sao?**
Servlet chuẩn hóa tham số; DAO dựng SQL động bằng `StringBuilder` + tham số `?`, thêm
`LIMIT ? OFFSET ?`; JSP chỉ vẽ lại bộ lọc và nút trang.

**30. Vì sao phòng "Bảo trì" không được chọn khi tạo hợp đồng?**
Chỉ phòng `CON_TRONG` mới thuê được; bảo trì nghĩa là chưa sẵn sàng cho thuê.

## 4. Cơ sở dữ liệu

**31. CSDL gồm những bảng nào, quan hệ ra sao?**
`nguoi_dung`, `phong`, `hop_dong`, `hoa_don`. `hop_dong` nối `phong` + `nguoi_dung`;
`hoa_don` thuộc `hop_dong` (xóa hợp đồng thì hóa đơn xóa theo — `ON DELETE CASCADE`).

**32. Vì sao dùng khóa ngoại?**
Đảm bảo toàn vẹn: không thể có hợp đồng trỏ tới phòng/người thuê không tồn tại; xóa dữ liệu
đang được tham chiếu sẽ bị DB chặn.

**33. Vì sao dùng ENUM cho trạng thái?**
DB chỉ nhận các giá trị hợp lệ, tránh dữ liệu rác; code so sánh với hằng chuỗi cố định.

**34. Vì sao tiền dùng DECIMAL?**
Tránh sai số của số thực (float/double) khi cộng tiền và khi tính doanh thu.

**35. Vì sao đặt UNIQUE cho tên đăng nhập / số phòng?**
Chặn trùng ở tầng dữ liệu, kể cả khi có 2 request cùng lúc; servlet vẫn kiểm tra trước
để báo lỗi thân thiện.

## 5. Giao diện & các câu hỏi khác

**36. Vì sao JSP để trong `WEB-INF/views`?**
Không truy cập trực tiếp bằng URL được → buộc phải qua servlet, nơi luôn kiểm tra quyền và
chuẩn bị dữ liệu trước khi hiển thị.

**37. JSTL/EL dùng để làm gì?**
Thay code Java trong JSP: `<c:forEach>`, `<c:if>`, `<fmt:formatNumber>` định dạng tiền/ngày,
`<c:out>` escape dữ liệu.

**38. Vì sao dùng `<jsp:include>` cho header/footer?**
Tái sử dụng layout một lần, sửa một chỗ áp dụng mọi trang.

**39. Đã lược bớt những tính năng nào và vì sao?**
Bỏ module Thông báo, Yêu cầu/Phản ánh, Bảng giá dịch vụ và biểu đồ doanh thu 6 tháng
(bảng `thong_bao`, `yeu_cau`, `dich_vu` cũng bỏ) để tập trung nghiệp vụ cốt lõi
phòng – hợp đồng – hóa đơn; đơn giá điện/nước chuyển thành hằng số mặc định trong
`QuanTriHoaDonServlet`.

**40. Hạn chế của đồ án và hướng phát triển?**
Chưa có CSRF token, SHA-256 chưa muối, chưa dùng connection pool, chưa upload ảnh thật;
hướng phát triển: BCrypt, HikariCP, thêm lại các module phụ (thông báo, yêu cầu, bảng giá).

**41. Vì sao dùng session thay vì cookie lưu user?**
Session lưu phía server nên an toàn hơn; cookie chỉ giữ mã session (`JSESSIONID`).

**42. Nếu mở 2 tab admin và người thuê thì sao?**
Mỗi trình duyệt giữ một session; đăng nhập tài khoản khác sẽ ghi đè `currentUser`
(và hủy session cũ) — muốn test 2 vai trò thì dùng 2 trình duyệt hoặc cửa sổ ẩn danh.
