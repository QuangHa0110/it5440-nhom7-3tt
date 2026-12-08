# Người thực hiện — 2026-12-08

| Vai trò | Người |
|---|---|
| Thiết kế bộ repo và đáp án, chạy A/B/C, ghi hồ sơ | AI agent (Claude Code), theo yêu cầu của người dưới đây |
| Người yêu cầu, chịu trách nhiệm phần dữ liệu | `sonnh95` |
| Người kiểm lại đáp án | Chưa có. Mỗi vị trí trong `answer-key.yml` có lý do một câu để người khác trong nhóm kiểm lại |

Đáp án là "đáp án theo thiết kế": quyết định lúc viết mã, trước khi chạy B và C, không phải nhãn người gán sau khi xem
cảnh báo. Nhãn B và C là đầu ra của LLM đang được đánh giá. Không ghi khóa API, token hay đường dẫn máy cá nhân vào hồ sơ.
