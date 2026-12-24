# Kết quả một ngày quét tại công ty Z mô phỏng — Trinq

> **Ghi chú 24/12/2026:** Sáu repo này do nhóm tự tạo để mô phỏng, không phải mã của công ty Z. Số liệu ở đây không được dùng trong báo cáo và bài báo.

## 1. Thông tin đợt chạy

- Người chạy: Trinq, với trợ lý Codex. Đợt chính thức ngày 08/12/2026 từ 14:18:40 đến 14:23:03 (UTC+7).
- Nguồn: công ty Z mô phỏng, gồm sáu repo riêng tư tự tạo cho kịch bản của nhóm. Mỗi repo có bốn PR tiếng Việt trên một ứng dụng dòng lệnh Java 17.
- Mô hình: Qwen2.5-Coder-3B-Instruct Q4_K_M chạy tại chỗ trên CPU. Bộ quét: Semgrep CE 1.185.0, `p/default` gồm 1074 luật.
- Cấu hình khóa tại commit `9d50950bf999` (`eval-freeze-3`, tag cục bộ). Phiên bản, tham số chạy và mã băm có trong [kịch bản khóa cấu hình](../scenarios/02-cau-hinh-khoa-trinq.md).

## 2. Quy mô

| Bí danh | Ứng dụng mẫu | PR đã quét | PR có cảnh báo mới | Cảnh báo mới |
|---|---|---:|---:|---:|
| R01 | Kiểm kê cây đô thị | 4 | 1 | 1 |
| R02 | Nhật ký mực nước kênh | 4 | 1 | 1 |
| R03 | Hồ sơ độ dốc tuyến xe đạp | 4 | 1 | 1 |
| R04 | Ước tính điện mặt trời mái nhà | 4 | 1 | 1 |
| R05 | Sổ số hóa tài liệu di sản | 4 | 1 | 1 |
| R06 | Nhật ký quan trắc bầu trời | 4 | 1 | 1 |
| **Tổng** | | **24** | **6** | **6** |

Cảnh báo mới là các phát hiện đã đối chiếu giữa commit gốc và đầu PR, sau bước gộp trùng của pipeline. Số PR đã quét bao gồm 18 PR không có cảnh báo mới.

## 3. Xử lý cảnh báo

| Kết cục theo mẫu của nhóm | Số cảnh báo |
|---|---:|
| Đã sửa trước khi hợp nhất | 0 |
| Tác giả trả lời báo nhầm | 0 |
| Bị bỏ qua | 0 |
| PR chưa hợp nhất | 6 |
| **Tổng** | **6** |

Chốt lúc 15:46:37 ngày 08/12/2026 (UTC+7). Đối soát sáu PR có cảnh báo trên GitHub. Cả sáu còn mở, đầu nhánh trùng SHA đã quét, mỗi PR vẫn có một commit và chưa có bình luận hay phản hồi rà soát. Chế độ `shadow` không đăng bình luận. Mục này ghi trạng thái tại thời điểm chốt và chưa đo hành vi của tác giả.

## 4. Lọc bằng LLM

Giữ tương ứng với `likely_true`. Loại tương ứng với `likely_false` (cảnh báo sẽ được thu gọn theo chính sách hiển thị). Cột chưa rõ gồm `unknown`, phản hồi sai định dạng và nhận định thiếu nếu có.

| Cách | Giữ | Loại | Chưa rõ | Tổng |
|---|---:|---:|---:|---:|
| B | 6 | 0 | 0 | 6 |
| C | 6 | 0 | 0 | 6 |

B và C trùng nhãn hợp lệ ở 6/6 cảnh báo. Số liệu trên là phân bố nhận định của mô hình. Bộ mẫu chưa có nhãn tham chiếu độc lập để tính tỉ lệ loại cảnh báo sai hay tỉ lệ loại nhầm lỗi thật.

## 5. Chi phí

| Phép đo | Trung vị | Lớn nhất |
|---|---:|---:|
| Thời gian toàn pipeline trên mỗi PR (giây) | 6,55 | 23,02 |
| Token vào và ra của B + C mỗi PR | 0 | 1.578 |
| Token B + C mỗi PR có cảnh báo | 1.552,5 | 1.578 |

Tổng đợt gồm 7.722 token vào và 1.597 token ra (9.319 token). Thống kê trên toàn bộ PR tính cả các lượt không gọi LLM vì không có cảnh báo. Không phát sinh phí gọi API cho mô hình tại chỗ. Điện năng và chi phí phần cứng chưa được đo.

## 6. Ghi chú

- Trạng thái của 24 lượt theo thứ tự `ok` / `degraded` / `failed` là 24 / 0 / 0. Mã cấu hình do pipeline ghi là `1c9ca2fb64df76d3`.
- Mỗi cách có 0 nhãn `unknown`, 0 phản hồi sai định dạng, 0 nhận định thiếu và 0 lỗi gọi mô hình.
- Cả sáu cảnh báo phát sinh từ chức năng tạo nhãn đối chiếu bản in. Hai luật Semgrep báo là `use-of-md5` (3) và `use-of-sha1` (3).
- Bộ mẫu có các PR kiểm chứng không phát hiện cảnh báo và các PR sinh cảnh báo kiểm toán. Các ứng dụng dùng chung cấu trúc dòng lệnh và lặp lại một số mẫu mã. Mẫu nhỏ, dùng để kiểm tra quy trình và mô tả lượt chạy.
- Chỉ chạy một lượt chính thức. Lượt kiểm tra thử đã lưu riêng. Kết quả B/C và độ trễ dùng cấu hình tại chỗ của đợt Trinq.
- [Bảng tổng hợp 24 PR](so-lieu-tung-pr-trinq.tsv) có một dòng cho mỗi PR, gồm các PR có 0 cảnh báo. Khóa gộp là ngày chạy, thành viên, lượt, bí danh repo và số PR. Tính trung vị và giá trị lớn nhất của cả nhóm từ từng dòng PR. Khi trình bày B/C, giữ mã cấu hình để nhận biết mô hình và bộ luật của từng đợt.
- Mã repo mẫu, nội dung cảnh báo và kết quả thô được lưu riêng. Báo cáo công khai dùng bí danh repo và số liệu tổng hợp.
