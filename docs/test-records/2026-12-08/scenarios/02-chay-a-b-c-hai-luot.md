# Kịch bản 02 — Chạy A, B, C hai lượt trên bộ repo tự tạo

| Trường | Nội dung |
|---|---|
| Mục tiêu | Mỗi PR trong bảng đăng ký có hai lượt `pr-triage run --variants B,C` độc lập, để đo FP-removal, TP-loss theo đáp án thiết kế và độ ổn định giữa hai lượt. |
| Tiền điều kiện | Kịch bản 01 đạt. Mã và đáp án đã khóa bằng commit và tag cục bộ `synth-freeze-1` trước lượt B, C đầu tiên. |
| Tham số | Như P17: `--snippet-radius 40 --display C --no-secrets --budget-pr-tokens 3000000`, prompt `v1`, bộ luật `p/default`. Mô hình suy luận qua cổng LLM tương thích OpenAI như P17 (máy chạy không có khóa cổng LLM nhóm). `PR_TRIAGE_LLM_MAX_TOKENS=4000` vì mô hình này tính token suy luận vào phần đầu ra (P17 có 23/112 nhãn bị cắt cụt ở 1500). |
| Độc lập giữa hai lượt | Mỗi lượt và mỗi repo một SQLite riêng, nên lượt 2 không dùng lại bộ nhớ đệm nhận định của lượt 1. |
| Kết quả mong đợi | Mọi PR có `triage-result.json` ở cả hai lượt, không lượt nào `failed`. Mỗi cảnh báo của A có một nhãn B và một nhãn C ở mỗi lượt. |
| Chỉ số | Theo mẫu báo cáo của nhóm (quy mô, lọc B/C giữ/loại/chưa rõ, chi phí) và thêm: FP-removal, TP-loss kèm Wilson 95%, McNemar B so với C, lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, tỉ lệ đổi nhãn giữa hai lượt. |
| Ngoài phạm vi | Hành vi của lập trình viên (sửa, trả lời fp/tp, bỏ qua): repo tự tạo không có tác giả thật. Đăng comment lên máy chủ git. |

## Thực hiện và kết quả

Chưa chạy.
