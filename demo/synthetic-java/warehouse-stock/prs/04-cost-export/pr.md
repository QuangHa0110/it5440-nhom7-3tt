feat(finance): xuất file giá vốn mã hóa cho kế toán

Cuối tháng kế toán cần file giá vốn theo kho. File được mã hóa trước khi rời máy chủ, đặt vào thư mục dùng chung
cho máy chủ kế toán lấy về, đồng thời đẩy lên cổng nhận file của phần mềm kế toán qua HTTPS. Phần mềm kế toán cũ
ở chi nhánh Đà Nẵng chỉ đọc được định dạng mã hóa cũ nên giữ thêm một nhánh xuất tương thích.
