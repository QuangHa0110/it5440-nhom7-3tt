# reports/results

Chỉ commit số liệu tổng hợp **đã ẩn danh** và đã được Z duyệt (bảng đếm, biểu đồ), do script trong `src/pr_triage/evaluation/` tạo ra.

Kết quả quét thô để trong `data/raw/` hoặc `data/company/`; hai thư mục này nằm trong `.gitignore`.

## Thư mục con

- `synthetic-java-2026-12-08/`: chấm A, B, C trên bộ repo Java tự tạo có lỗi gieo (`demo/synthetic-java/`, P20).
  Dữ liệu tổng hợp do nhóm viết, không phải mã hay kết quả quét của Z. `score.md` là bảng chấm, `alerts.tsv` là
  từng cảnh báo kèm vị trí gieo, đáp án và nhãn B, C. Tạo lại bằng
  `python -m pr_triage.evaluation.synthetic score` từ kết quả chạy thô (không commit).
