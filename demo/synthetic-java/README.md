# Bộ repo Java tự tạo có lỗi gieo (P20)

Sáu ứng dụng Java nhỏ, mỗi ứng dụng một nhánh main và 4 PR, dùng để đo cách B và C trên tập có **đáp án theo thiết kế**:
mỗi vị trí công cụ quét báo đã được quyết định là lỗi thật hay cảnh báo sai lúc viết mã, trước khi chạy B và C.
Đây là dữ liệu tổng hợp, không phải mã của công ty Z và không phải mã nguồn mở. Kế hoạch:
`docs/plans/active/2026-12-08-p20-so-lieu-repo-tu-tao-sonnh.md`. Hồ sơ chạy: `docs/test-records/2026-12-08/`.

| Repo | Kiểu | PR |
|---|---|---|
| `leave-portal` | Servlet + JDBC, nghỉ phép | tìm kiếm, xuất CSV, quên mật khẩu, nhập lịch lễ XML |
| `warehouse-stock` | Servlet + JDBC, tồn kho | in nhãn mã vạch, nhập từ nhà cung cấp, API đối tác, xuất giá vốn |
| `event-ticketing` | Servlet + JDBC, bán vé | mua vé, check-in QR, API đại lý, công cụ ban tổ chức |
| `clinic-booking` | Spring Boot, đặt lịch khám | tìm bác sĩ, API di động, kết quả xét nghiệm, nhắc lịch |
| `invoice-billing` | Spring Boot, hóa đơn | tìm hóa đơn, cổng thanh toán, cổng khách hàng OTP, hóa đơn điện tử XML |
| `training-lms` | Spring Boot, đào tạo nội bộ | danh mục khóa học, nộp bài, chứng chỉ, nhập đề thi và video |

## Cấu trúc và đáp án

- `<repo>/base/`: mã của main. `<repo>/prs/NN-<slug>/files/`: file PR thêm hoặc thay thế; `pr.md`: tiêu đề và mô tả.
- `<repo>/answer-key.yml`: mỗi vị trí một mục gồm file, chuỗi neo trên dòng bị báo, CWE, `truth` và lý do một câu.
  Đáp án nằm ngoài repo được dựng, nên công cụ quét và LLM không thấy.
- **Thật**: dữ liệu kẻ tấn công kiểm soát được (hoặc bí mật thật) tới được thao tác bị báo và hậu quả của CWE xảy ra
  được. **Sai**: không xảy ra được (hằng số, danh sách cho phép, biểu thức chính quy chặt, ép kiểu số, dùng không mang
  tính bảo mật, chỉ đọc tài nguyên đóng gói).

```bash
uv run python -m pr_triage.evaluation.synthetic check --corpus demo/synthetic-java
uv run python -m pr_triage.evaluation.synthetic build --corpus demo/synthetic-java --out data/raw/synth/build
uv run python -m pr_triage.evaluation.synthetic score --corpus demo/synthetic-java --runs <thư-mục-lượt> --out <ra>
```

## Giới hạn

- Bộ mẫu chỉ chứa lỗi mà cách A báo được, nên không đo được lỗi A bỏ sót.
- Tỉ lệ cảnh báo sai nền do người thiết kế chọn (khoảng 45%), không phải tỉ lệ của mã thật. Khi suy ra lượt đọc tiết
  kiệm, dùng FP-removal và TP-loss đo được với tỉ lệ nền lấy từ nguồn khác.
- Mã và đáp án do một thành viên viết cùng Claude Code. Mỗi vị trí có lý do để người khác kiểm lại; gọi đúng tên là
  "đáp án theo thiết kế", không phải nhãn người gán.
