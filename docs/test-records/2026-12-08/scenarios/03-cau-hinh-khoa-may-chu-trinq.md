# Kịch bản 03. Chạy chính trên mô hình máy chủ và đối chiếu với lượt Qwen

**Mục tiêu.** Lặp lại phép đo trên đúng 24 PR của Trinq trong môi trường công ty Z mô phỏng. Dùng cấu hình máy chủ làm lượt chính và lượt Qwen tại chỗ làm mốc đối chiếu.

**Danh sách đầu vào.** Dùng đúng sáu repo, số PR, base SHA và head SHA đã chốt trong [kịch bản 02](02-cau-hinh-khoa-trinq.md). SHA-256 của danh sách là `bb4939df7a6a5a70a3085bfd88ea84e0166f1b99a4ae8a855f16d2079dbaa962`. Kiểm tra giá trị này và SHA-256 của bộ luật trước lượt chính.

| Mục | Cấu hình lượt máy chủ |
|---|---|
| Công cụ quét | Semgrep CE 1.185.0, `p/default` gồm 1074 luật, SHA-256 `9c76333af7c9555a45560d8398cf5fa03432d8f86ca4e458eac3686599fd8f1b`, `--no-secrets`. |
| B và C | Prompt `v1`, bán kính B 40 dòng, bộ máy `graph`, chế độ `shadow`, hiển thị theo C. Chạy tuần tự các PR, hai worker trong mỗi PR. |
| Mô hình | `v-llm-v1-tool-call` qua cổng tương thích OpenAI. Đây là mã mô hình được cấu hình cho tác vụ rà soát trên máy chủ. |
| Sinh đầu ra | Nhiệt độ 0, seed 0, trần 12.000 token mỗi lần gọi và 200.000 token mỗi PR. Yêu cầu JSON qua prompt và kiểm tra bằng schema của pipeline. |
| Mã chạy | Commit `3a8165acf2f6` của [PR #39](https://github.com/QuangHa0110/it5440-nhom7-3tt/pull/39) cung cấp `PR_TRIAGE_LLM_MAX_TOKENS`. Phần mã sản phẩm khác bản chạy Qwen ở tùy chọn trần token trong `llm/config.py`. |
| Khác biệt với lượt Qwen | Cổng máy chủ dùng chế độ JSON qua prompt và trần 12.000 token, lượt Qwen bật tham số API `response_format` và dùng trần 1.500 token. Độ trễ lượt máy chủ gồm đường gọi qua mạng. |
| Lưu trữ | Dùng SQLite và thư mục đầu ra mới cho mỗi repo. Lượt thử lưu riêng và đứng ngoài thống kê chính. |
| Khóa | Tag cục bộ `eval-freeze-4` gắn trước lượt chính. |

**Chạy thử.** Thử trên một PR có cảnh báo. Ở trần 1.500 token, cách B trả đầu ra bị cắt cụt. Tăng trần theo cấu hình rà soát của cổng máy chủ trước khi khóa lượt chính.

**Đối soát.** So từng cặp bí danh repo và số PR, kiểm tra SHA và dấu vân tay cảnh báo theo cùng một bộ luật. Báo riêng phương pháp B/C, thời gian và token cho từng cấu hình. Khi gộp quy mô của thành viên, lấy lượt máy chủ làm lượt chính và tính một lần cho mỗi PR duy nhất.
