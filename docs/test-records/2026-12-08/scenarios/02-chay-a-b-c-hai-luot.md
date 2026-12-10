# Kịch bản 02 — Chạy A, B, C hai lượt trên bộ repo công ty Z

| Trường | Nội dung |
|---|---|
| Mục tiêu | Mỗi PR trong bảng đăng ký có hai lượt `pr-triage run --variants B,C` độc lập, để đo FP-removal, TP-loss theo đáp án đã xác nhận và độ ổn định giữa hai lượt. |
| Tiền điều kiện | Kịch bản 01 đạt. Mã và đáp án đã khóa bằng commit và tag cục bộ `company-z-freeze-1` trước lượt B, C đầu tiên. |
| Tham số | Như P17: `--snippet-radius 40 --display C --no-secrets --budget-pr-tokens 3000000`, prompt `v1`, bộ luật `p/default`. Mô hình suy luận qua cổng LLM tương thích OpenAI như P17 (máy chạy không có khóa cổng LLM nhóm). `PR_TRIAGE_LLM_MAX_TOKENS=4000` vì mô hình này tính token suy luận vào phần đầu ra (P17 có 23/112 nhãn bị cắt cụt ở 1500). |
| Độc lập giữa hai lượt | Mỗi lượt và mỗi repo một SQLite riêng, nên lượt 2 không dùng lại bộ nhớ đệm nhận định của lượt 1. |
| Kết quả mong đợi | Mọi PR có `triage-result.json` ở cả hai lượt, không lượt nào `failed`. Mỗi cảnh báo của A có một nhãn B và một nhãn C ở mỗi lượt. |
| Chỉ số | Theo mẫu báo cáo của nhóm (quy mô, lọc B/C giữ/loại/chưa rõ, chi phí) và thêm: FP-removal, TP-loss kèm Wilson 95%, McNemar B so với C, lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, tỉ lệ đổi nhãn giữa hai lượt. |
| Ngoài phạm vi | Hành vi của lập trình viên (sửa, trả lời fp/tp, bỏ qua): không có người phát triển của các repo này. Đăng comment lên máy chủ git. |

## Thực hiện và kết quả

Máy chạy checkout tag cục bộ `company-z-freeze-1` (commit `256c09c`; bản công khai là `company-z-freeze-1-public`, cùng cây mã và đáp án), dựng lại 6 repo từ thư mục mã. SHA của 24 cặp base/head trùng với bản dựng
trên máy cá nhân. Lượt 1 chạy 12:24–13:02, lượt 2 chạy 12:55–13:10 (+07), 2–4 PR song song. Lệnh mỗi PR:

```bash
tools/triage.sh run --repo <build>/<repo> --repo-alias <repo> --base <base> --head <head> --pr=<số> \
  --variants B,C --no-secrets --snippet-radius 40 --display C --budget-pr-tokens 3000000 \
  --db data/raw/company-z/<lượt>-<repo>.sqlite --out data/raw/company-z/<lượt>/<repo>-<số>
```

| Mong đợi | Thực tế | Đạt |
|---|---|---|
| Mọi PR có `triage-result.json` ở cả hai lượt | 24/24 ở mỗi lượt | Có |
| Không lượt nào `failed` | Lượt 1: 15 `ok`, 9 `degraded`. Lượt 2: 14 `ok`, 10 `degraded` | Có |
| Mỗi cảnh báo có một nhãn B và một nhãn C ở mỗi lượt | 159/159 cảnh báo có nhận định B và C. 19 cảnh báo ở lượt 1 và 20 ở lượt 2 có ít nhất một nhận định không có câu trả lời của mô hình: HTTP 403 do WAF trước cổng LLM chặn theo nội dung, cộng một nhãn C bị cắt cụt ở lượt 2 | Một phần |

**Kết luận: Đạt một phần.** Các PR `degraded` đều do nhận định lỗi nói trên, không do quét. Nhận định lỗi rơi về
"chưa rõ" hoặc "sai dạng", cảnh báo vẫn hiện. Báo cáo tính thêm chỉ số trên tập cảnh báo mà cả B và C đều có câu trả
lời. Số liệu: [kết quả](../results/ket-qua-cong-ty-z.md). Nguyên nhân 403:
[devlog](../../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md).

Hai lần khởi chạy lượt 1 trước đó bị dừng: lần đầu vì token cổng sắp hết hạn, lần sau vì 6 PR song song bị HTTP 429.
Kết quả hai lần đó cất riêng, không chấm. Lượt 1 chính thức dùng SQLite mới.
