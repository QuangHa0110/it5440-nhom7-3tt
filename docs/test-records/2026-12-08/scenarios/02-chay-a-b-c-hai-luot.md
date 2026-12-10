# Kịch bản 02 — Chạy A, B, C hai lượt trên bộ repo công ty Z

| Trường | Nội dung |
|---|---|
| Mục tiêu | Mỗi PR trong toàn bộ 12 repo (48 PR) có hai lượt `pr-triage run --variants B,C` độc lập để đo FP-removal, TP-loss theo đáp án đã xác nhận, sự khác biệt giữa B và C, và độ ổn định giữa hai lượt. |
| Tiền điều kiện | Kịch bản 01 đạt (100% vị trí và cảnh báo khớp đáp án). Cấu hình công cụ khóa bằng tag `company-z-freeze-1-public`. |
| Tham số | Nhất quán với P17: `--snippet-radius 40 --display C --no-secrets --budget-pr-tokens 3000000`, prompt `v1`, bộ luật `p/default` (1.074 luật). Dùng mô hình suy luận qua cổng LLM tương thích OpenAI (máy chạy không dùng khóa cổng LLM chung của nhóm). Đặt `PR_TRIAGE_LLM_MAX_TOKENS=4000` do mô hình tính token suy luận vào giới hạn đầu ra (ở P17 mức 1.500 làm 23/112 nhãn bị cắt cụt). |
| Độc lập giữa hai lượt | Mỗi lượt và mỗi repo sử dụng một tệp SQLite riêng, bảo đảm lượt 2 không tái sử dụng bộ nhớ đệm nhận định của lượt 1. |
| Kết quả mong đợi | Mọi PR có `triage-result.json` ở cả hai lượt, không có lượt nào ở trạng thái `failed`. Mỗi cảnh báo của A có một nhãn B và một nhãn C ở mỗi lượt. |
| Chỉ số | Theo mẫu báo cáo của nhóm (quy mô, lọc B/C giữ/loại/chưa rõ, chi phí) cùng FP-removal, TP-loss kèm khoảng tin cậy Wilson 95%, kiểm định McNemar B so với C, lượt đọc tiết kiệm trên mỗi lỗi thật bị mất và tỉ lệ đổi nhãn giữa hai lượt. |
| Ngoài phạm vi | Hành vi xử lý của lập trình viên (sửa mã, trả lời `fp`/`tp`, bỏ qua) và việc đăng comment lên máy chủ git. |

## Thực hiện và kết quả

Quá trình chạy thực hiện trên máy chạy Linux của nhóm qua container `tools/triage.sh`, cùng bộ tham số và bộ luật `p/default` khóa mã băm:

- **Đợt 1 (2026-12-08, 6 repo / 24 PR):** lượt 1 chạy lúc 12:24–13:02, lượt 2 lúc 12:55–13:10 (+07), 2–4 PR song song.
- **Đợt bổ sung (2026-12-10, 6 repo / 24 PR):** lượt 1 chạy lúc 16:28–16:50, lượt 2 lúc 16:51–17:09 (+07), 2 repo song song. Ở lượt 1 của đợt bổ sung, 2 PR (`helpdesk-queue` PR 3 và `vendor-procurement` PR 2) gặp `HTTP 401` do gián đoạn đồng bộ token và được chạy lại qua `retry-1` bằng cùng SQLite (gọi lại đúng 8 nhận định lỗi).

Lệnh chạy cho mỗi PR:

```bash
tools/triage.sh run --repo <build>/<repo> --repo-alias <repo> --base <base> --head <head> --pr=<số> \
  --variants B,C --no-secrets --snippet-radius 40 --display C --budget-pr-tokens 3000000 \
  --db data/raw/company-z/<lượt>-<repo>.sqlite --out data/raw/company-z/<lượt>/<repo>-<số>
```

| Mong đợi | Thực tế (12 repo / 48 PR) | Đạt |
|---|---|---|
| Mọi PR có `triage-result.json` ở cả hai lượt | **48/48** PR ở mỗi lượt | Có |
| Không lượt nào `failed` | Lượt 1 (sau khi chạy lại 2 PR): **38 `ok`, 10 `degraded`**. Lượt 2: **36 `ok`, 12 `degraded`** | Có |
| Mỗi cảnh báo có một nhãn B và một nhãn C ở mỗi lượt | **369/369** cảnh báo có nhận định B và C. Lượt 1 có 20 cảnh báo và lượt 2 có 22 cảnh báo có ít nhất một nhận định không có câu trả lời hợp lệ của mô hình (19 cảnh báo ở đợt 1 bị WAF `HTTP 403` chặn theo nội dung, cộng 1 nhãn bị cắt cụt ở lượt 1 và 3 nhãn bị cắt cụt ở lượt 2) | Một phần |

**Kết luận: Đạt một phần.** Toàn bộ các PR ở trạng thái `degraded` đều bắt nguồn từ lỗi ở khâu gọi/giới hạn đầu ra LLM nêu trên, không phát sinh lỗi ở khâu quét Semgrep. Các nhận định lỗi đều rơi về `unknown` hoặc `invalid` để cảnh báo vẫn được hiển thị an toàn. Báo cáo trình bày cả số liệu trên toàn bộ 369 cảnh báo lẫn trên tập cảnh báo mà cả B và C đều nhận được câu trả lời của mô hình; chi tiết xem [kết quả](../results/ket-qua-cong-ty-z.md) và [devlog WAF](../../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md).

Ghi nhận các lần dừng kỹ thuật ở đợt 1 (2026-12-08): hai lần khởi chạy lượt 1 ban đầu (12:20 và 12:22) dừng sau 1 và 6 PR do token sắp hết hạn và giới hạn tốc độ `HTTP 429` khi chạy 6 PR song song; kết quả hai lần này được loại bỏ và lượt 1 chính thức được chạy mới với SQLite sạch.
