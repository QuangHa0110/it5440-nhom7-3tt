# Hồ sơ kiểm thử — Bộ repo Java của công ty Z (P20)

> **Đính chính 24/12/2026:** Bộ dữ liệu này gồm 12 repo Java do nhóm tự tạo, có lỗi cài sẵn, không phải mã của công ty Z. Tên "công ty Z" trong tệp và thư mục là đặt nhầm. Số liệu ở đây không được dùng trong báo cáo và bài báo.

Đánh giá A, B, C hai lượt độc lập trên **12 repo Java (48 PR)** của công ty Z (kế hoạch P20: 6 repo đợt đầu ngày 2026-12-08 và 6 repo bổ sung ngày 2026-12-10 theo cùng cấu hình và bộ luật khóa `p/default`). Đáp án được xác nhận trước khi chạy B và C; cấu hình công cụ khóa bằng tag `company-z-freeze-1-public` (xem mục 1 của [kết quả](results/ket-qua-cong-ty-z.md)). **Mã nguồn lưu cục bộ ngoài Git, không phải mã nguồn mở.**

| Mục | Kết luận |
|---|---|
| [Kịch bản 01: dựng bộ repo và kiểm A](scenarios/01-dung-bo-repo-va-kiem-a.md) | Đạt: A báo **306/306** vị trí, **369/369** cảnh báo khớp đáp án, 0 không khớp |
| [Kịch bản 02: chạy A, B, C hai lượt](scenarios/02-chay-a-b-c-hai-luot.md) | Đạt một phần: **48/48** PR mỗi lượt, không `failed`; 20–22 cảnh báo mỗi lượt có nhận định bị WAF chặn (`HTTP 403`) hoặc chạm trần 4.000 token |
| [Kết quả theo mẫu của nhóm](results/ket-qua-cong-ty-z.md) | FP-removal **B 79,0–79,6%**, **C 61,7–65,9%** (McNemar `p < 0,001`); TP-loss B **1,0%** (2/202), C **0,0–1,0%** (0–2/202); **0/163** vị trí lỗi thật mất hết cảnh báo |
| [Người thực hiện](testers/tester-record.md) | `sonnh95` phụ trách dữ liệu và xác nhận đáp án; AI agent dựng môi trường chạy và tổng hợp số liệu; chưa có người kiểm lại chéo |

Số liệu gốc của bảng chấm: [`reports/results/company-z-2026-12-08/`](../../../reports/results/company-z-2026-12-08/score.md).
Devlog liên quan: [WAF chặn lời gọi LLM](../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md),
[Semgrep lỗi io_uring khi chạy song song](../../devlog/2026-12-08-semgrep-io-uring-khi-chay-song-song.md).
