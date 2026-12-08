# Kịch bản 02. Cấu hình khóa cho đợt quét chính thức của Trinq

Tag cục bộ `eval-freeze-3` gắn trên nhánh đánh giá tách từ `dev` trước lượt chính thức. Hồ sơ này là cấu hình của bộ mẫu Trinq. Cấu hình chung của nhóm nằm trong `configs/eval/`.

| Mục | Giá trị |
|---|---|
| Danh sách đầu vào | 24 cặp base/head của sáu repo, kiểm tra lại qua GitHub. SHA-256 của danh sách bí danh, số PR và hai SHA theo thứ tự cố định là `bb4939df7a6a5a70a3085bfd88ea84e0166f1b99a4ae8a855f16d2079dbaa962`. |
| A | Semgrep CE 1.185.0, `p/default` (1074 luật, SHA-256 `9c76333af7c9555a45560d8398cf5fa03432d8f86ca4e458eac3686599fd8f1b`), `--no-secrets`. |
| B và C | Prompt `v1`, bộ máy `graph`, bán kính B 40 dòng, hiển thị C, chế độ `shadow`, 2 worker, một PR chạy tại một thời điểm. |
| Mô hình | Qwen2.5-Coder-3B-Instruct, lượng tử hóa Q4_K_M, bản `f74adce6aa16316c625447af059dbebe4983757c`, SHA-256 tệp `724fb256bec1ff062b2f65e4569e871ad2e95ab2a3989723d1769c54294730b7`. |
| Phục vụ | llama.cpp bản dựng 13043 trên CPU (10 luồng, 8192 token ngữ cảnh chia cho 2 ô), ảnh khóa bằng digest `sha256:fd349ea1bebb5b2eb1e31987260d955261d6c9f2d72bf7768d7922e76f0dcb1a`. Mô hình được gọi qua máy cục bộ, chế độ JSON bật. |
| Sinh đầu ra | Nhiệt độ 0, seed 0, trần 1500 token mỗi lời gọi và 200.000 token mỗi PR. |
| Lưu trữ | SQLite mới cho từng repo trong lượt chính thức. Kết quả chạy thử và kết quả thô của lượt chính thức lưu riêng trong `data/raw/`. |

Trong lượt chính thức, mỗi PR chạy đúng một lần. Lượt chạy thử chỉ kiểm đường gọi scanner và chất lượng định dạng đầu ra. Các lượt thử không tính vào bảng kết quả. Bộ mẫu gồm các tiện ích Java 17 chạy dòng lệnh với đầu vào tự tạo.
