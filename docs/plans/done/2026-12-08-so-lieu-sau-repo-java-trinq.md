# Đánh giá A, B, C trên sáu repo Java tự tạo của Trinq

- **Status:** done
- **Người làm:** Trinq
- **Đóng:** đóng góp số liệu cho đợt quét mô phỏng của nhóm.
- **Quyết định cho phép:** phân công đợt quét mô phỏng ngày 07/12/2026. Tham chiếu quy trình ở [PR #39](https://github.com/QuangHa0110/it5440-nhom7-3tt/pull/39).
- **Nhánh:** `trinq/eval/sau-repo-java`
- **Bắt đầu / Kết thúc:** 2026-12-08 / 2026-12-08

## Bối cảnh

Đóng góp một ngày quét mô phỏng gồm sáu repo Java riêng tư, mỗi repo bốn PR. Các repo là ứng dụng dòng lệnh nhỏ tự tạo. Đối chiếu chủ đề với bộ dữ liệu công khai của các thành viên trước khi dựng. PR #28 của Trinq dùng mã nguồn mở và là một đợt đánh giá riêng.

## Phạm vi đo

Đếm cảnh báo mới của A, nhận định B và C, thời gian và token mỗi PR. Chạy ở chế độ `shadow`, nên mục phản hồi của tác giả PR ghi không áp dụng. Không suy ra độ chính xác, FP-removal hay TP-loss khi chưa có nhãn tham chiếu độc lập.

## Công việc

| # | Công việc | Điều kiện hoàn thành |
|---|---|---|
| T1 | Viết kịch bản và lên danh mục mẫu | Kịch bản có đơn vị đếm, tiêu chí thành công và cách giữ kết quả thô. |
| T2 | Dựng sáu repo và 24 PR | Kiểm tra Java trên nhánh gốc và từng nhánh PR, sau đó kiểm tra lại quyền riêng tư và SHA qua GitHub. |
| T3 | Kiểm tra cổng LLM, khóa cấu hình, chạy A/B/C | Gắn tag khóa trước đợt chính thức, lưu một kết quả cho mỗi PR và ghi các lượt lỗi. |
| T4 | Nộp số liệu và kiểm tra | Hồ sơ tiếng Việt đủ sáu mục, chạy `make check` và mở PR vào `dev`. |

## Cổng kiểm tra

```bash
make check
```

## Rủi ro

Mô hình tại chỗ hoặc bộ luật có thể khác đợt của thành viên khác. Ghi phiên bản, giá trị băm và cấu hình thực tế. Nếu không tải được bộ luật đã khóa, đánh giá với cấu hình được khóa riêng và ghi rõ khác biệt. Nếu B/C gặp lỗi, lưu số liệu A còn hợp lệ và tách lỗi khỏi nhãn bình thường.

## Kết quả

- Sáu repo riêng tư có 24 PR tiếng Việt, đã kiểm lại số PR và SHA trên GitHub. Java 17 qua `make check` ở cả 30 nhánh.
- Lượt khóa tại commit `9d50950` hoàn thành 24/24 PR, 6 PR có 6 cảnh báo mới. B và C đều giữ cả 6 cảnh báo, không có lượt lỗi.
- Đợt này dùng Qwen2.5-Coder-3B-Instruct tại chỗ. Mục phản hồi của tác giả không áp dụng do chế độ `shadow`.
- Số liệu chi tiết ở [hồ sơ ngày 08/12/2026 của Trinq](../../test-records/2026-12-08/README-trinq.md).
