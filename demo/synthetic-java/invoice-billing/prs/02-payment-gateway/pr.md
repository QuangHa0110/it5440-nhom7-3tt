feat(payment): tích hợp cổng thanh toán, webhook xác nhận và trang quay về sau thanh toán

Khách hàng bấm "Thanh toán" trên hóa đơn sẽ được chuyển sang cổng thanh toán. Cổng gọi webhook khi giao dịch
xong; bot đối soát lấy chi tiết giao dịch rồi ghi nhận tiền vào hóa đơn. Môi trường UAT của cổng dùng chứng chỉ
tự ký nên client HTTPS được cấu hình riêng.
