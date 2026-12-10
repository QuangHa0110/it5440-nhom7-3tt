# Kịch bản 01 — Dựng bộ repo của công ty Z và kiểm bằng cách A

| Trường | Nội dung |
|---|---|
| Mục tiêu | Có 6 repo Java × 4 PR với đáp án đã xác nhận, và mọi cảnh báo mới của A đều khớp một vị trí trong đáp án, trước khi chạy B, C. |
| Tiền điều kiện | Kế hoạch P20 (`docs/plans/done/2026-12-08-p20-so-lieu-cong-ty-z-sonnh.md`). Bộ luật `p/default` khớp `configs/semgrep/rulesets.lock`. |
| Dữ liệu | `data/company/repos/<repo>/` (nằm trong `.gitignore`, không commit công khai) gồm `base/`, `prs/NN-<slug>/` và `answer-key.yml`. Repo được dựng bằng `python -m pr_triage.evaluation.company_z build`, ngày commit cố định nên SHA tái lập được. |
| Cách kiểm | Với từng PR: `pr-triage run --variants none --no-secrets` (chỉ A, không gọi LLM), rồi `company_z score` khớp cảnh báo với đáp án theo file, CWE và dòng neo. |
| Kết quả mong đợi | Mọi vị trí được A báo; 0 cảnh báo không khớp; tổng ≥ 100 cảnh báo, ≥ 35 cảnh báo là lỗi thật. |
| Ngoài phạm vi | Đo độ phủ của A trên lỗi ngoài đáp án. Bộ dữ liệu chỉ chứa lỗi mà A báo được, nên không đo được lỗi A bỏ sót. |

## Quy tắc đáp án

- **Thật**: dữ liệu kẻ tấn công kiểm soát được (hoặc bí mật thật) tới được thao tác bị báo trên đường chạy thật và hậu quả
  của CWE xảy ra được.
- **Sai**: không xảy ra được, ví dụ hằng số, đã kiểm tra theo danh sách cho phép hay biểu thức chính quy chặt, ép kiểu số,
  dùng không mang tính bảo mật (MD5 làm ETag, số ngẫu nhiên làm độ trễ), chỉ đọc tài nguyên đóng gói trong ứng dụng.
- Mã và chú thích trong repo được quét không chứa gợi ý về đáp án. Đáp án nằm ngoài repo được dựng.
- Cảnh báo của A ngoài phạm vi đáp án được rà soát xử lý trước khi khóa, không gán nhãn hậu kiểm.

## Thực hiện và kết quả

Chuẩn bị bản dựng bộ repo và đối chiếu đáp án ngày 2026-12-08, rà soát từng repo với cách A cho tới khi khớp hoàn toàn. Lượt A kiểm cuối trên cả 24 PR
(cấu hình như kịch bản 02, chỉ khác `--variants none`) chạy trên máy chạy nhóm 12:13–12:18 (+07).

| Mong đợi | Thực tế | Đạt |
|---|---|---|
| Mọi vị trí được A báo | 136/136 vị trí, 73 lỗi thật và 63 cảnh báo sai | Có |
| 0 cảnh báo không khớp | 0/159 | Có |
| ≥ 100 cảnh báo, ≥ 35 là lỗi thật | 159 cảnh báo: 87 thật, 72 sai (một vị trí có thể sinh vài cảnh báo khác luật, ví dụ cookie sinh 3) | Có |

**Kết luận: Đạt.** 23 CWE, chi tiết theo CWE ở [kết quả](../results/ket-qua-cong-ty-z.md).

Điều chỉnh trước khi khóa, đều làm trước lượt B, C đầu tiên và không đổi `truth` của vị trí nào:

- Công cụ gộp các cảnh báo cùng CWE, cùng file, cùng hàm có vùng dòng chồng nhau. Hai vị trí cùng CWE trong một hàm
  vì vậy bị gộp làm một; đã tách sang hai hàm.
- Một vị trí (`ib-02-hostname`, HostnameVerifier luôn trả true) sinh thêm cảnh báo `bypass-tls-verification` với CWE-319
  trên cùng dòng; đã thêm CWE-319 vào danh sách CWE của vị trí đó.
- Chạy nhiều lượt Semgrep cùng lúc trên máy chạy làm `semgrep-core` lỗi `io_uring_queue_init: Cannot allocate memory`
  (mã thoát 2, lượt `failed`). Đặt `EIO_BACKEND=posix` cho các lượt chạy thì hết (10/10 lượt song song qua); xem devlog
  cùng ngày.
