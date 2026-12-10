# Kịch bản 01 — Dựng bộ repo của công ty Z và kiểm bằng cách A

| Trường | Nội dung |
|---|---|
| Mục tiêu | Có 12 repo Java × 4 PR với đáp án đã xác nhận, và mọi cảnh báo mới của cách A đều khớp đúng một vị trí trong đáp án, trước khi chạy B và C. |
| Tiền điều kiện | Kế hoạch P20 (`docs/plans/done/2026-12-08-p20-so-lieu-cong-ty-z-sonnh.md`). Bộ luật `p/default` (1.074 luật) khớp mã băm trong `configs/semgrep/rulesets.lock`. |
| Dữ liệu | `data/company/repos/<repo>/` (nằm trong `.gitignore`, không commit công khai) gồm `base/`, `prs/NN-<slug>/` và `answer-key.yml`. Repo Git được dựng bằng `python -m pr_triage.evaluation.company_z build`, ngày commit cố định nên SHA tái lập được. |
| Cách kiểm | Với từng PR: `pr-triage run --variants none --no-secrets` (chỉ A, không gọi LLM), rồi `company_z score` đối chiếu cảnh báo với đáp án theo file, CWE và dòng neo. |
| Kết quả mong đợi | Mọi vị trí trong đáp án đều được A báo; 0 cảnh báo không khớp; tổng số liệu đủ lớn (tổng ≥ 100 cảnh báo, ≥ 35 cảnh báo là lỗi thật để đảm bảo độ rộng khoảng tin cậy TP-loss ≤ 10%). |
| Ngoài phạm vi | Đo độ phủ của A trên các lỗi nằm ngoài đáp án. Bộ dữ liệu chỉ chứa các vị trí mà A báo được, nên không đo được lỗi A bỏ sót. |

## Quy tắc đáp án

- **Thật**: dữ liệu kẻ tấn công kiểm soát được (hoặc bí mật thật) đi tới thao tác bị báo trên đường chạy thực tế và hậu quả của CWE có thể xảy ra.
- **Sai**: không thể xảy ra trong thực tế, ví dụ dùng hằng số, đã kiểm tra theo danh sách cho phép hoặc biểu thức chính quy chặt, ép kiểu số, dùng hàm băm/ngẫu nhiên không mang tính bảo mật (MD5 làm ETag, số ngẫu nhiên chọn mục hiển thị), hoặc chỉ đọc tài nguyên đóng gói trong ứng dụng.
- Mã nguồn và chú thích trong repo đem quét không chứa gợi ý về đáp án; tệp đáp án nằm ngoài cây repo được dựng.
- Các cảnh báo của A nằm ngoài phạm vi đáp án được rà soát xử lý trước khi khóa dữ liệu, không gán nhãn hậu kiểm.

## Thực hiện và kết quả

- **Đợt 1 (2026-12-08):** chuẩn bị bản dựng 6 repo đầu tiên (24 PR) và đối chiếu đáp án với cách A trên máy chạy nhóm lúc 12:13–12:18 (+07). Kết quả: A báo **136/136** vị trí (73 lỗi thật, 63 cảnh báo sai), sinh **159/159** cảnh báo khớp đáp án (87 thật, 72 sai), 0 không khớp.
- **Đợt bổ sung (2026-12-10):** mở rộng thêm 6 repo Java của công ty Z (3 repo Servlet + JDBC và 3 repo Spring Boot, thêm 24 PR) theo cùng quy chuẩn và bộ luật khóa `p/default` (1.074 luật). Kết quả kiểm A trên 6 repo bổ sung: **170/170** vị trí (90 lỗi thật, 80 cảnh báo sai), **210/210** cảnh báo khớp đáp án (115 thật, 95 sai), 0 không khớp.

| Mong đợi | Thực tế (tổng 12 repo / 48 PR) | Đạt |
|---|---|---|
| Mọi vị trí được A báo | **306/306** vị trí (163 lỗi thật, 143 cảnh báo sai) | Có |
| 0 cảnh báo không khớp | **0/369** | Có |
| Vượt ngưỡng cỡ mẫu (≥ 100 cảnh báo, ≥ 35 thật) | **369** cảnh báo: **202** thật, **167** sai (một vị trí có thể sinh nhiều cảnh báo khác luật, ví dụ cookie sinh 3) | Có |

**Kết luận: Đạt.** Bao phủ 23 mã CWE; bảng chi tiết theo CWE xem tại [`score.md`](../../../../reports/results/company-z-2026-12-08/score.md) và tổng hợp tại [kết quả](../results/ket-qua-cong-ty-z.md).

Điều chỉnh kỹ thuật thực hiện trước khi chạy B, C (không làm thay đổi `truth` của vị trí nào):

- Công cụ gộp các cảnh báo cùng CWE, cùng tệp, cùng hàm có vùng dòng chồng nhau. Hai vị trí cùng CWE trong một hàm ở đợt 1 bị gộp làm một nên đã được tách sang hai hàm riêng; quy tắc này cũng được áp dụng nhất quán cho 6 repo bổ sung.
- Một vị trí ở đợt 1 (`ib-02-hostname`, `HostnameVerifier` luôn trả `true`) phát sinh thêm cảnh báo `bypass-tls-verification` (CWE-319) trên cùng dòng nên đã bổ sung CWE-319 vào danh sách CWE của vị trí đó.
- Chạy nhiều lượt Semgrep đồng thời trên máy chạy Linux gây lỗi `semgrep-core` `io_uring_queue_init: Cannot allocate memory` (mã thoát 2, trạng thái `failed`). Đặt `EIO_BACKEND=posix` cho các tiến trình quét giải quyết triệt để lỗi này (xem devlog cùng ngày).
