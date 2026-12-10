# reports/results

Chỉ commit số liệu tổng hợp **đã ẩn danh** và đã được Z duyệt (bảng đếm, biểu đồ), do script trong `src/pr_triage/evaluation/` tạo ra.

Kết quả quét thô để trong `data/raw/` hoặc `data/company/`; hai thư mục này nằm trong `.gitignore`.

## Thư mục con

- `company-z-2026-12-08/`: chấm A, B, C trên bộ repo Java của công ty Z (lưu cục bộ tại `data/company/repos/`, không commit mã nguồn, P20).
  Dữ liệu của công ty Z. `score.md` là bảng chấm, `alerts.tsv` là
  từng cảnh báo kèm vị trí, đáp án và nhãn B, C. Tạo lại bằng
  `python -m pr_triage.evaluation.company_z score` từ kết quả chạy thô (không commit).
