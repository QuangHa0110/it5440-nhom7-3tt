# Kết quả lượt 1 – vd.minh

## 1. Thông tin đợt chạy

Người chạy: vd.minh

- model: deepseek/deepseek-v4.1-flash-1017
- semgrep_version: 1.185.0
- rules_sha: 9c76333af7c9555a45560d8398cf5fa03432d8f86ca4e458eac3686599fd8f1b
- engine_commit: c8544181ddc6a6274c64815248f1f2ffcdb31066
- config_id: 11ce4b2667ec4f65
- started_at: 2026-12-09T02:45:39Z
- closed_at: 2026-12-09T11:16:59+07:00
- max_tokens: 1500

## 2. Quy mô

PR được bao phủ: 208. PR dùng được: 208. Quét lỗi: 0.
PR có cảnh báo: 2. Tổng cảnh báo: 2.
PR có kết quả một phần: 0.
Các lượt quét lỗi bị loại khỏi tổng cảnh báo, quyết định, thời gian và token.

| Project | PR | Dùng được | Quét lỗi | Cảnh báo | Đã sửa | Tác giả xác nhận sai | Bỏ qua | Chưa merge | Còn quan sát thấy | Chưa đủ căn cứ |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| project 1 | 40 | 40 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| project 2 | 18 | 18 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| project 3 | 40 | 40 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| project 4 | 40 | 40 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| project 5 | 38 | 38 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| project 6 | 20 | 20 | 0 | 1 | 0 | 0 | 1 | 0 | 0 | 1 |
| project 7 | 12 | 12 | 0 | 1 | 0 | 0 | 1 | 0 | 1 | 0 |

## 3. Xử lý cảnh báo

- Đã sửa: 0
- Tác giả xác nhận cảnh báo sai: 0
- Bỏ qua: 2
- Chưa merge: 0

Đã sửa + tác giả xác nhận cảnh báo sai + bỏ qua + chưa merge = tổng cảnh báo.
Trong số bỏ qua: còn quan sát thấy 1; chưa đủ căn cứ 1. Hai nhóm này cộng bằng số bỏ qua.

## 4. Lọc bằng LLM

| Bước | Giữ | Loại | Chưa rõ | Lỗi |
|---|---:|---:|---:|---:|
| B | 1 | 1 | 0 | 0 |
| C | 0 | 2 | 0 | 0 |

Mỗi bước có giữ + loại + chưa rõ = tổng cảnh báo dùng được. Lỗi được đếm riêng, có thể thuộc nhóm chưa rõ; không cộng lỗi vào tổng quyết định. Kết quả degraded là một phần.

## 5. Chi phí

- Thời gian A (giây): trung vị 39.698499999999996; lớn nhất 323.021; đo được 208/208 PR.
- Thời gian A+B+C (giây): trung vị 39.6065; lớn nhất 323.021; đo được 208/208 PR.
- Token vào, tổng PR dùng được: 6327.
- Token vào, PR thành công: trung vị 0.0; lớn nhất 3400; đo được 208/208 PR.
- Token vào, PR thành công có cảnh báo: trung vị 3163.5; lớn nhất 3400; đo được 2/2 PR.
- Token ra, tổng PR dùng được: 4139.
- Token ra, PR thành công: trung vị 0.0; lớn nhất 2982; đo được 208/208 PR.
- Token ra, PR thành công có cảnh báo: trung vị 2069.5; lớn nhất 2982; đo được 2/2 PR.
Trung vị và lớn nhất chỉ tính trên các PR có số đo; mẫu số cho biết phạm vi đo. Tổng không có đủ số đo được ghi unavailable.

## 6. Ghi chú

- Mỗi PR dùng snapshot đầu và mốc cuối trước merge. Không đăng nhận định trong quá trình đo.
- Thời gian A+B+C của PR sạch lấy từ lượt A vì pipeline không gọi model khi số cảnh báo bằng 0.
- Nhãn tác giả chỉ dựa trên phản hồi khớp trực tiếp với cảnh báo.
- Chi phí lượt chính theo API: 0.002441 USD.
- Chi phí pilot riêng: 0.002401 USD.
