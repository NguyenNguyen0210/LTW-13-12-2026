# Bài tập Spring Security

Ba ứng dụng Spring Boot 4.1.1 dùng Spring Security 7, Spring Data JPA, Thymeleaf và MapStruct. Mỗi ứng dụng có cơ sở dữ liệu riêng khi chạy demo. Mã nguồn dùng Java 21 để build với JDK sẵn có. Có thể chọn JDK 26 theo tài liệu bằng `mvn -Djava.version=26 clean verify`.

| Ví dụ | Chức năng | Địa chỉ mặc định |
| --- | --- | --- |
| [1 · Email login](vd1-email-login) | Đăng nhập bằng email, hiển thị họ tên, email, vai trò trong header, trang quản trị dành cho ADMIN. Layout dùng fragment Thymeleaf. | [localhost:8081](http://localhost:8081) |
| [2 · Custom login](vd2-custom-login) | Đăng nhập bằng username hoặc email, hiển thị avatar, họ tên, username, email và vai trò trong header. Trang chủ dùng Thymeleaf Layout Dialect. | [localhost:8082](http://localhost:8082) |
| [3 · UTEShop](vd3-shop) | Đăng ký, gửi lại OTP, xác nhận email, login/logout theo session, đặt lại mật khẩu, quản lý người dùng và sản phẩm, tìm kiếm, phân trang, thống kê, tải ảnh. | [localhost:8083](http://localhost:8083) |

## Chạy trên máy cá nhân

Cần JDK 21 trở lên và Maven. Chạy ở thư mục gốc.

```powershell
mvn clean verify
java -jar vd1-email-login/target/vd1-email-login-1.0.0.jar
java -jar vd2-custom-login/target/vd2-custom-login-1.0.0.jar
java -jar vd3-shop/target/vd3-shop-1.0.0.jar
```

Nếu chạy cả ba, dùng một terminal cho mỗi lệnh `java -jar`. Mặc định profile `demo` lắng nghe trên `127.0.0.1` và sử dụng H2 trong bộ nhớ. Ví dụ 3 hiển thị OTP trong terminal và lưu ảnh thử nghiệm tại `uploads/`. Cơ sở dữ liệu trong bộ nhớ được tạo lại khi khởi động lại ứng dụng.

| Quyền | Username ở ví dụ 2 và 3 | Email | Mật khẩu demo |
| --- | --- | --- | --- |
| ADMIN | `admin01` | `admin@example.test` | `DemoAdmin123!` |
| USER | `user01` | `user01@example.test` | `DemoUser123!` |

## Thử ví dụ 3

1. Nhập email tại **Đăng ký**. Đọc mã OTP từ terminal chạy ứng dụng, hoặc từ hộp thư khi bật SMTP. Tại bước xác minh, nhập OTP, username, họ tên và mật khẩu. Mã hết hạn sau 5 phút, có tối đa 5 lượt thử và mỗi lần gửi lại cách nhau ít nhất 60 giây.
2. Đăng nhập bằng username hoặc email. Mở **Sản phẩm** để thêm, sửa, xóa, tìm kiếm và phân trang. USER quản lý sản phẩm do mình tạo, ADMIN xem và quản lý toàn bộ sản phẩm.
3. Đăng nhập bằng tài khoản ADMIN. Mở **Người dùng** để tạo, tìm kiếm, phân trang, đổi vai trò hoặc trạng thái, và xóa người dùng. Danh sách hiển thị số sản phẩm của mỗi tài khoản. Thao tác xóa tài khoản cũng xóa sản phẩm và các OTP của tài khoản đó.
4. Đăng xuất rồi dùng **Quên mật khẩu**. Nhập mã OTP và đặt mật khẩu mới. Sau đó đăng nhập lại bằng mật khẩu vừa đặt.

## SQL Server, SMTP và Cloudinary

1. Tạo một database SQL Server cho mỗi ứng dụng cần chạy. Chép [mẫu cấu hình](.env.example) thành `.env` trong thư mục chạy ứng dụng và đặt `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Profile `sqlserver` bật JDBC SQL Server và Hibernate cập nhật lược đồ khi chạy. Có thể cấu hình bằng biến môi trường với các tên tương ứng. Nếu chạy đồng thời, dùng thư mục hoặc môi trường riêng cho từng tiến trình để mỗi ứng dụng chọn đúng database.
2. Đặt `ADMIN_EMAIL` và `ADMIN_PASSWORD` để tạo tài khoản ADMIN ban đầu. Tại ví dụ 2 và 3, username của tài khoản này là `admin01`.
3. Với ví dụ 3, đặt `MAIL_HOST`, `MAIL_PORT`, `MAIL_FROM` và các biến xác thực SMTP theo nhà cung cấp. Đặt `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY` và `CLOUDINARY_API_SECRET` để sản phẩm tải ảnh lên Cloudinary.
4. Chạy lại lệnh `java -jar` ở trên với cấu hình đã điền. `.env` và thư mục ảnh demo được Git bỏ qua.

## Nội dung bài giảng áp dụng

`SecurityFilterChain` thiết lập quyền truy cập theo đường dẫn. Spring Security xử lý form login qua `UserDetailsService`, kiểm tra mật khẩu BCrypt và lưu xác thực trong HTTP session. Các biểu mẫu POST của Thymeleaf giữ CSRF token. Ví dụ 3 kiểm tra quyền sở hữu tại service khi truy cập sản phẩm theo ID, rồi dùng MapStruct để ánh xạ entity và DTO. [Bài giảng Spring Security 6](https://utexlms.hcmute.edu.vn/pluginfile.php/2316364/mod_page/content/5/03_springsecurity6%20%281%29.pdf)
