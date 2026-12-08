feat(mobile): API đăng nhập bằng token cho ứng dụng di động và bác sĩ nổi bật

Ứng dụng di động gọi /api/mobile/** bằng access token JWT (15 phút) và refresh token (30 ngày), không dùng
session. Tách chuỗi bảo mật riêng cho API di động. Kiosk của phòng khám đối tác gửi form đặt lịch từ domain
của họ nên chỉnh lại chuỗi cho portal. Trang chủ app hiện một bác sĩ nổi bật theo chuyên khoa.
