# Lượt quét chính bằng mô hình máy chủ tại công ty Z mô phỏng — Trinq

## 1. Thông tin đợt chạy

- Người chạy: Trinq, với trợ lý Codex. Chạy ngày 08/12/2026 từ 16:31:10 đến 16:35:27 (UTC+7).
- Nguồn: sáu repo Java riêng tư tự tạo cho kịch bản của nhóm, bốn PR mỗi repo.
- Lượt chính dùng `v-llm-v1-tool-call`. Lượt [Qwen2.5-Coder-3B-Instruct tại chỗ](ket-qua-sau-repo-java-trinq.md) dùng làm mốc đối chiếu. Cả hai lượt dùng Semgrep CE 1.185.0, `p/default` gồm 1074 luật.
- Cấu hình lượt chính khóa tại `7f7f42de23af` (tag cục bộ `eval-freeze-4`). Xem [tham số và mã băm](../scenarios/03-cau-hinh-khoa-may-chu-trinq.md).

## 2. Quy mô

| Repo | PR đã quét | PR có cảnh báo mới | Cảnh báo mới |
|---|---:|---:|---:|
| R01 | 4 | 1 | 1 |
| R02 | 4 | 1 | 1 |
| R03 | 4 | 1 | 1 |
| R04 | 4 | 1 | 1 |
| R05 | 4 | 1 | 1 |
| R06 | 4 | 1 | 1 |
| **Tổng** | **24** | **6** | **6** |

Hai lượt có cùng 24 cặp base/head, cùng 6 cảnh báo mới và cùng dấu vân tay cho cả 6 cảnh báo. Có 18 PR quét thành công với 0 cảnh báo mới.

## 3. Xử lý cảnh báo

| Kết cục theo mẫu của nhóm | Số cảnh báo |
|---|---:|
| Đã sửa trước khi hợp nhất | 0 |
| Tác giả trả lời báo nhầm | 0 |
| Bị bỏ qua | 0 |
| PR chưa hợp nhất | 6 |
| **Tổng** | **6** |

Đối soát lại GitHub lúc 16:35:29 ngày 08/12/2026 (UTC+7). Cả sáu PR có cảnh báo còn mở ở đúng commit đã quét. Lượt `shadow` ghi nhận trạng thái PR tại mốc chốt.

## 4. Lọc bằng LLM

| Cách | Máy chủ, giữ / loại / chưa rõ | Qwen tại chỗ, giữ / loại / chưa rõ |
|---|---:|---:|
| B | 4 / 2 / 0 | 6 / 0 / 0 |
| C | 6 / 0 / 0 | 6 / 0 / 0 |

Giữ là `likely_true`. Loại là `likely_false` và tương ứng với thu gọn cảnh báo. Các đáp án còn lại được tính vào chưa rõ.

Cách B chuyển từ giữ sang loại ở 2/6 cảnh báo, cả hai thuộc luật `use-of-md5`. Cách C giữ cả sáu cảnh báo ở hai lượt.

Rà soát bổ trợ do Codex thực hiện trước lượt máy chủ đã đánh giá cả 6 cảnh báo là sai trong ngữ cảnh tạo nhãn đối chiếu bản in. Theo riêng bộ nhãn này, máy chủ loại 2/6 ở B và 0/6 ở C. Qwen loại 0/6 ở B và 0/6 ở C. Tỉ lệ loại nhầm lỗi thật chưa xác định vì mẫu số bằng 0. Số liệu này dùng nhãn tham chiếu do AI rà soát.

## 5. Chi phí

| Phép đo | Máy chủ | Qwen tại chỗ |
|---|---:|---:|
| Thời gian mỗi PR (giây, trung vị / lớn nhất) | 6,69 / 23,91 | 6,55 / 23,02 |
| Token B+C mỗi PR (trung vị / lớn nhất) | 0 / 6.159 | 0 / 1.578 |
| Token B+C mỗi PR có cảnh báo (trung vị / lớn nhất) | 4.530 / 6.159 | 1.552,5 / 1.578 |
| Tổng token B+C | 28.071 | 9.319 |

Lượt máy chủ ghi 8.678 token vào và 19.393 token ra. Bảng dùng số token do pipeline ghi, gồm các lần sửa định dạng nếu có. Chưa có chi phí tiền theo từng lượt gọi của máy chủ.

## 6. Ghi chú

- Trạng thái lượt máy chủ theo thứ tự `ok` / `degraded` / `failed` là 24 / 0 / 0. Mã cấu hình trong kết quả pipeline là `3971025a0d8c0333`.
- Cả B và C đều trả nhận định hợp lệ cho toàn bộ cảnh báo. Pipeline ghi 0 lỗi ở mỗi cách.
- Cấu hình máy chủ dùng trần 12.000 token và JSON qua prompt. Lượt Qwen dùng trần 1.500 token và chế độ JSON của API. Chênh lệch thời gian và token phản ánh hai cấu hình vận hành.
- Dùng [bảng 24 PR lượt máy chủ](so-lieu-tung-pr-may-chu-trinq.tsv) khi tổng hợp quy mô và kết quả chính. Bảng Qwen ghi một lượt đo trên cùng 24 PR.
- Cả sáu cảnh báo đến từ hai luật kiểm toán `use-of-md5` và `use-of-sha1`. Phạm vi đối chiếu là bộ mẫu này.
