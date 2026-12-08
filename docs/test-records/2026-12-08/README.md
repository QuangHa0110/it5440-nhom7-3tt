# Hồ sơ kiểm thử — 2026-12-08

A, B, C trên bộ 6 repo Java tự tạo có lỗi gieo (kế hoạch P20). Đáp án quyết định lúc viết mã và khóa bằng tag
`synth-freeze-1-public` trước lượt B, C đầu tiên (xem mục 1 của [kết quả](results/ket-qua-repo-tu-tao.md)). **Không phải dữ liệu công ty Z, không phải mã nguồn mở.**

| Mục | Kết luận |
|---|---|
| [Kịch bản 01: dựng bộ repo và kiểm A](scenarios/01-dung-bo-repo-va-kiem-a.md) | Đạt: A báo 136/136 vị trí, 159 cảnh báo, 0 không khớp |
| [Kịch bản 02: chạy A, B, C hai lượt](scenarios/02-chay-a-b-c-hai-luot.md) | Đạt một phần: 24/24 PR mỗi lượt, không `failed`; 19–20 cảnh báo mỗi lượt có nhận định bị WAF trước cổng LLM chặn |
| [Kết quả theo mẫu của nhóm](results/ket-qua-repo-tu-tao.md) | FP-removal B 70,8–73,6%, C 62,5–68,1%; B loại nhầm 1/87 cảnh báo lỗi thật, C 0/87; B và C khác nhau không có ý nghĩa thống kê |
| [Người thực hiện](testers/tester-record.md) | AI agent theo yêu cầu của `sonnh95`; chưa có người kiểm lại đáp án |

Số liệu gốc của bảng: [`reports/results/synthetic-java-2026-12-08/`](../../../reports/results/synthetic-java-2026-12-08/score.md).
Devlog cùng ngày: [WAF chặn lời gọi LLM](../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md),
[Semgrep lỗi io_uring khi chạy song song](../../devlog/2026-12-08-semgrep-io-uring-khi-chay-song-song.md).
