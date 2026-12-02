# P19. Khóa cấu hình eval-freeze-2 và thu dữ liệu A, B, C trên repo mã nguồn mở, phần của hadvq

- **Status:** active
- **Người làm:** hadvq (với Claude Code)
- **Quyết định cho phép:** hadvq, 2026-11-25: cả nhóm dùng Claude Sonnet 5.5 (`claude-sonnet-5-5`) gọi qua
  `claude -p` (thay quyết định trước đó trong ngày là `ds/deepseek-v4.1-flash` qua 9router); giữ `p/default`
  (ADR 0019); chọn PR theo cửa sổ commit bằng lọc hai tầng của sonnh (PR #23), không dùng `git blame`
- **Nhánh:** `hadvq/eval/chon-pr-hadvq`, tách từ `origin/dev` @ `f31331f`
- **Đánh số:** P17 đã dùng cho kế hoạch của sonnh (PR #23); P18 để dành cho kế hoạch sàng lọc repo trên nhánh
  `hadvq/eval/chon-repo-p-default`

---

## Bối cảnh

Hai lượt chạy thử (PR #23 của sonnh, PR #24 của KienTranDSAI) không gộp được vì mỗi người một mô hình, và lượt của
KienTranDSAI chọn PR bằng `git blame`. Cần một cấu hình chung đã khóa trước khi ai chạy B/C tiếp, và phần dữ liệu của
hadvq (ít nhất 5 PR, ít nhất 20 cảnh báo mới, nên đạt 30).

## Không được làm

- Chọn PR theo kết quả B hoặc C, chọn bằng `git blame`, chọn theo CWE.
- Chạy B/C trước khi bảng đăng ký được commit.
- Commit gì dưới `data/`, hay khóa LLM.

## Task

| # | Task | Xong khi | Phụ thuộc |
|---|---|---|---|
| T1 | Giữ LF cho `configs/` | `.gitattributes` có `configs/** text eol=lf`; mã băm manifest giống nhau trên Windows và Linux | — |
| T2 | Khóa cấu hình | `run.yml` ghi `p/default`, `claude-sonnet-5-5` qua `claude -p`, cửa sổ 600 commit; cầu nối `claude -p` commit vào `scripts/`; `manifest.json` freeze lại; PR vào `dev`, merge, tag `eval-freeze-2` | T1 |
| T3 | Lọc A | `scripts/filter_prs.py` (chép từ PR #23) chạy trong container không mạng trên qihang-erp-open, ikaros, datashare theo bảng xếp hạng; giữ mọi commit có cảnh báo mới trong 600 commit gần nhất | — |
| T4 | Chốt bảng đăng ký | Bảng ≥ 5 PR, ≥ 20 cảnh báo, commit trong `docs/test-records/` trước lượt B/C đầu tiên | T3 |
| T5 | Chạy B, C | cầu nối `claude -p`, `manifest_hash` khớp `eval-freeze-2`, không lượt nào `failed`, tỉ lệ `invalid` ghi lại | T2, T4 |
| T6 | Hồ sơ và gói nộp | Kết quả tổng (giữ mù) trong `docs/test-records/`, gói thô ngoài Git | T5 |

## Rủi ro đã biết

- `max_tokens` của client cố định 1.500, chưa có cờ để đổi. Nếu `ds/deepseek-v4.1-flash` suy luận dài thì có nhãn bị
  cắt như lượt của sonnh. Ghi tỉ lệ `invalid`, không đổi tham số sau khi thấy kết quả.
- `claude -p` không đặt được `temperature` và `seed`, nên kết quả kém tái lập hơn gọi API. Ghi ngày chạy và phiên
  bản Claude Code vào hồ sơ; nếu có thời gian, chạy lặp trên một mẫu con để đo dao động.
- Token vào có thêm phần nền của Claude Code (khoảng 900 token mỗi lời gọi, theo lượt của vudinhminh08), nên số
  token và chi phí không đại diện cho cách bot gọi API khi chạy ở công ty.
- Cầu nối hiện chỉ có trên máy vudinhminh08; cả nhóm phải dùng cùng một bản đã commit.
