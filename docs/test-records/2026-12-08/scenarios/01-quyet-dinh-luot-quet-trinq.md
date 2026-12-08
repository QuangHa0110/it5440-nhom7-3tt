# Kịch bản 01. Quét mô phỏng trên sáu repo Java của Trinq

**Mục tiêu.** Đo số cảnh báo mới, phân bố nhãn của B và C, thời gian và token mỗi PR trong một ngày quét mô phỏng.

**Tiền điều kiện.** Có sáu repo riêng tư, mỗi repo bốn PR vào `main`, tất cả đã kiểm tra bằng Java 17. Chốt danh sách bí danh repo, số PR, SHA gốc và SHA đầu PR. Chạy thử trên một PR, rồi khóa cấu hình đợt chính thức bằng tag Git trước khi chạy. Đợt chính thức dùng SQLite mới và lưu một `triage-result.json` cho mỗi PR trong `data/raw/`.

**Cách thực hiện.** Chạy `pr-triage run` ở chế độ `shadow` với các biến thể B và C. Đếm cảnh báo mới từ tập kết quả A của chính lượt đó. Mỗi biến thể có một nhận định cho mỗi cảnh báo. Ghi riêng nhãn `invalid`, tình trạng thiếu nhận định và lỗi hạ tầng. Tổng token mỗi PR bằng token vào và ra của cả B lẫn C theo số đo pipeline. Tính trung vị và giá trị lớn nhất trên các PR đã quét được, gồm các PR có 0 cảnh báo.

**Kết quả mong đợi.** Quét thành công 24 PR. Mỗi cảnh báo đối soát được với B và C, kể cả trường hợp chưa rõ. Kết quả tổng hợp ghi nguồn là mã tự tạo. Phản hồi tác giả không áp dụng ở chế độ `shadow`.

**Kết quả thực tế.** Đạt. Cả 24 lượt có trạng thái `ok`. Sáu cảnh báo mới của A đều có nhận định hợp lệ của B và C. Xem [bảng số liệu](../results/ket-qua-sau-repo-java-trinq.md).
