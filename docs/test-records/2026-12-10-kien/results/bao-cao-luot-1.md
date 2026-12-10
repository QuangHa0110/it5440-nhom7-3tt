# Kết quả lượt 1 — Kiên


## 1. Thông tin đợt chạy

| Mục | Giá trị |
|---|---|
| Người phụ trách | Kiên |
| Khoảng thời gian | 09–10/12/2026 (UTC+7) |
| Phạm vi | 8 repo Java riêng tư, mã R01–R08 |
| Mô hình LLM | DeepSeek V4.1 Flash, trần 1.500 token đầu ra mỗi lời gọi |
| Bộ luật Semgrep | Semgrep CE 1.185.0, `p/default` (1.074 luật) |

## 2. Quy mô

| Repo | PR đã quét | PR có cảnh báo mới | Cảnh báo mới |
|---|---:|---:|---:|
| R01 | 23 | 3 | 4 |
| R02 | 19 | 2 | 3 |
| R03 | 16 | 0 | 0 |
| R04 | 28 | 5 | 9 |
| R05 | 25 | 3 | 4 |
| R06 | 17 | 1 | 1 |
| R07 | 21 | 3 | 5 |
| R08 | 15 | 2 | 3 |
| **Tổng** | **164** | **19** | **29** |

Có 19/164 PR phát sinh cảnh báo mới (11,6%), tương đương 17,7 cảnh báo mới trên 100 PR. 145 PR còn lại không cần gọi LLM.

Có 163 lượt `ok` và 1 lượt `degraded`. Lượt `degraded` vẫn có kết quả quét và được tính vào tổng.

## 3. Xử lý cảnh báo

| Kết cục | Cảnh báo |
|---|---:|
| Đã sửa trước khi merge | 3 |
| Tác giả trả lời báo nhầm | 2 |
| Bị bỏ qua | 18 |
| PR chưa merge | 6 |
| **Tổng** | **29** |

Mỗi cảnh báo thuộc đúng một nhóm. Nhóm bị bỏ qua biểu thị cảnh báo không có hành động xử lý, chưa xác định thật hay sai.

## 4. Lọc bằng LLM

| Cách | Giữ | Loại | Chưa rõ | Tổng |
|---|---:|---:|---:|---:|
| B | 15 | 14 | 0 | 29 |
| C | 19 | 8 | 2 | 29 |

Nếu cả 29 cảnh báo từ A đều đủ điều kiện hiển thị, B thu gọn 14 cảnh báo (48,3%) và để 15 cảnh báo hiện mặc định. C thu gọn 8 cảnh báo (27,6%) và để 21 cảnh báo hiện mặc định, gồm 2 trường hợp chưa rõ. Người review vẫn có thể mở xem các cảnh báo có nhận định hợp lệ `likely_false` đã được thu gọn.

Tỷ lệ thu gọn mô tả cách trình bày cảnh báo. Việc tính tỷ lệ lọc đúng cảnh báo sai (FP-removal) và tỷ lệ thu gọn nhầm lỗi thật (TP-loss) cần nhãn tham chiếu độc lập.

## 5. Chi phí

| Phạm vi | Số PR | Thời gian toàn pipeline mỗi PR, trung vị / lâu nhất (giây) | Token B+C mỗi PR, trung vị / cao nhất |
|---|---:|---:|---:|
| Tất cả PR | 164 | 35,57 / 107,61 | 0 / 11.557 |
| PR có cảnh báo | 19 | 60,81 / 107,61 | 3.038 / 11.557 |

Tổng 57.883 token vào và 19.978 token ra. Có 145 PR không gọi LLM, nên trung vị token trên toàn bộ PR bằng 0. Để tính thời gian CI tăng thêm do bước LLM, cần đo riêng cách A trên cùng tập PR và lấy chênh lệch theo từng PR.

## 6. Ghi chú

- Trạng thái `degraded` của R04 PR 14 tương ứng với lỗi gọi LLM ở C sau bước quét Semgrep. Nhận định chưa rõ còn lại là phản hồi hợp lệ ở C trên R01 PR 4, do thiếu ngữ cảnh. Khi hiển thị theo C, cả hai cảnh báo đều để mở mặc định nếu đã qua bước chọn cảnh báo.
