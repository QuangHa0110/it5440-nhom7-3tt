feat(partner): API cho đại lý bán lại vé và webhook báo đơn

Đại lý gọi API để lấy danh mục sự kiện (công khai) và đặt giữ vé. Yêu cầu đặt giữ được ký bằng khóa chia sẻ.
Báo cáo doanh số theo đại lý chỉ mở cho mạng nội bộ để phòng kinh doanh xem trên dashboard.
Khi đơn của đại lý hoàn tất, hệ thống gọi webhook của đại lý. Một đại lý cũ vẫn dùng chứng chỉ tự ký.
