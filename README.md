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

Tài khoản quản trị (`/dang-nhap`): tên `admin`; mật khẩu lấy từ biến môi trường `ADMIN_PASSWORD`,
nếu không đặt thì mật khẩu ngẫu nhiên được in ra console ở lần chạy đầu.

## Triển khai lên Render

Dự án có sẵn `Dockerfile` và `render.yaml`. Render không có MySQL miễn phí, nên cần một MySQL trên mạng
(ví dụ Aiven, TiDB Cloud, Railway…).

Biến môi trường cần đặt trên Render:

| Biến | Ví dụ |
|------|-------|
| `DB_URL` | `jdbc:mysql://HOST:PORT/haiduong?sslMode=REQUIRED&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh` |
| `DB_USERNAME` | tài khoản MySQL |
| `DB_PASSWORD` | mật khẩu MySQL |
| `ADMIN_PASSWORD` | mật khẩu đăng nhập quản trị (tối thiểu 8 ký tự) |

`PORT` do Render tự cấp.

## Nguồn dữ liệu

- Danh sách xã/phường: Tổng cục Thống kê (qua `daohoangson/dvhcvn`, dữ liệu 01/03/2025).
- Trường THPT: quyết định điểm chuẩn tuyển sinh lớp 10 của Sở GD&ĐT Hải Dương 2024–2025.
- Trường THCS: danh mục mã trường của Bộ GD&ĐT (10/2020).
- Ranh giới bản đồ: © OpenStreetMap contributors (ODbL).
- Nhạc nền (đang tắt): "Hát trống quân" – Đỗ Văn Thâm, 1931, public domain (Wikimedia Commons).
