# Hải Dương – Website giới thiệu tỉnh Hải Dương

Website Spring Boot (mô hình MVC) giới thiệu tỉnh Hải Dương (trước ngày 1/7/2025): tổng quan, địa lý
(bản đồ tỉnh và từng huyện), lịch sử, 12 huyện/thị xã/thành phố cùng các xã/phường, trường học
(THPT, THCS, tiểu học), đặc sản, du lịch, nhân vật tiêu biểu.

**Công nghệ:** Java 25, Spring Boot 4 (Web MVC, Thymeleaf, Data JPA, Security), MySQL 8, Leaflet + OpenStreetMap.

## Chạy trên máy

1. Cài JDK 25+, Maven và MySQL 8.
2. Tạo file `local.properties` ở thư mục gốc dự án (file này **không** đưa lên GitHub):
   ```properties
   spring.datasource.password=MAT_KHAU_MYSQL_CUA_BAN
   ```
3. Chạy `mvn spring-boot:run` rồi mở http://localhost:8080.
   CSDL `haiduong` được tự tạo và nạp dữ liệu ở lần chạy đầu.

Tài khoản quản trị (`/dang-nhap`): tên `admin`.

- Mật khẩu lần chạy đầu: giá trị biến môi trường `ADMIN_PASSWORD`; nếu không đặt thì là mật khẩu mặc định
  **`HaiDuong@2025`** – web **bắt buộc đổi mật khẩu** ngay sau khi đăng nhập bằng mật khẩu này.
- Đổi mật khẩu bất cứ lúc nào tại `/admin/doi-mat-khau`.
- Quên mật khẩu: đặt biến `ADMIN_RESET_PASSWORD=<mật khẩu tạm>` (trên Render: Environment; trên máy: dòng
  `app.admin.reset-password=...` trong `local.properties`), khởi động lại, đăng nhập bằng mật khẩu tạm, đổi mật khẩu,
  rồi **xoá biến đó** (nếu không, mỗi lần khởi động lại mật khẩu sẽ bị đặt lại).

## Chức năng

- Trang chi tiết đặc sản (`/dac-san/{id}`), di tích (`/du-lich/{id}`, có bản đồ vị trí) và nhân vật (`/nhan-vat/{id}`).
- Tìm kiếm toàn trang (`/tim-kiem`), gõ không dấu vẫn ra kết quả.
- Danh sách trường học có phân trang (30 trường/trang).
- Trang lỗi 404/403/500 bằng tiếng Việt; breadcrumb; nút lên đầu trang; thẻ Open Graph; `/sitemap.xml`, `/robots.txt`.
- Đối chiếu xã/phường cũ với xã/phường mới thuộc TP Hải Phòng sau 01/7/2025 (`/sap-nhap`), trang từng xã (`/xa/{mã}`).
- Lịch lễ hội (`/le-hoi`), thư viện ảnh (`/thu-vien-anh`), trang tiếng Anh cho khách du lịch (`/en`).
- Form góp ý, báo sai sót (`/gop-y`, có chống spam); quản trị viên xem tại `/admin/gop-y`.
- Nhập danh sách trường hàng loạt (dán từ Excel) tại `/admin/truong-hoc/nhap`.
- Tải ảnh lên trong trang quản trị: ảnh lưu trong CSDL (JPG/PNG/WebP/GIF, tối đa 3 MB), phục vụ tại `/anh/{id}`.
- Quản trị (`/admin`): thêm/sửa/xóa trường học, đặc sản, di tích, nhân vật, sự kiện lịch sử.
  Trường đã sửa/xóa qua quản trị được đánh dấu khóa nên lần khởi động sau không bị dữ liệu đồng bộ ghi đè;
  xóa trường là ẩn đi (xóa mềm).

## Triển khai lên Render

Dự án có sẵn `Dockerfile` (bật profile `render`). Cần một MySQL trên mạng, ví dụ TiDB Cloud Starter (miễn phí, tương thích MySQL).

Biến môi trường trên Render:

| Biến | Giá trị |
|------|---------|
| `DB_URL` | Dán nguyên chuỗi kết nối: dạng `mysql://user:pass@host:port/db` hoặc JDBC có sẵn `user=...&password=...` (TiDB Cloud) (tự đổi sang JDBC, không cần `DB_USERNAME` / `DB_PASSWORD`). Cũng chấp nhận dạng `jdbc:mysql://...` kèm `DB_USERNAME`, `DB_PASSWORD`. |
| `ADMIN_PASSWORD` | Mật khẩu đăng nhập quản trị ở lần chạy đầu (không đặt thì dùng mật khẩu mặc định, buộc đổi khi đăng nhập) |
| `ADMIN_RESET_PASSWORD` | Chỉ đặt khi quên mật khẩu (xem trên), đổi xong thì xoá |

Không đặt `DB_URL` thì web dùng H2 trong bộ nhớ (dữ liệu thêm/sửa sẽ mất khi khởi động lại). `PORT` do Render tự cấp.

## Nguồn dữ liệu

- Danh sách xã/phường: Tổng cục Thống kê (qua `daohoangson/dvhcvn`, dữ liệu 01/03/2025).
- Trường THPT: quyết định điểm chuẩn tuyển sinh lớp 10 của Sở GD&ĐT Hải Dương 2024–2025.
- Trường THCS: danh mục mã trường của Bộ GD&ĐT (10/2020).
- Ảnh đặc sản, di tích, nhân vật (`static/img/anh/`): Wikimedia Commons, giấy phép PD / CC0 / CC BY / CC BY-SA;
  tác giả và giấy phép ghi dưới từng ảnh (khai báo trong `CultureSync`).
- Đối chiếu sáp nhập 2025 (`data/merger.csv`): bộ dữ liệu [vietnamadminunits](https://github.com/tranngocminhhieu/vietnamadminunits) (MIT),
  tổng hợp từ sapnhap.bando.com.vn và danh mục hành chính của Cục Thống kê.
- Thời gian lễ hội: báo Nhân Dân và báo chí địa phương (ghi nguồn dưới từng lễ hội).
- Ranh giới bản đồ: © OpenStreetMap contributors (ODbL).
- Nhạc nền (đang tắt): "Hát trống quân" – Đỗ Văn Thâm, 1931, public domain (Wikimedia Commons).
