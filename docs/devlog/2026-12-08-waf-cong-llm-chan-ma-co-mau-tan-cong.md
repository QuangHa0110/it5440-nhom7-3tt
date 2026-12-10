# 2026-12-08 — WAF trước cổng LLM chặn lời gọi khi mã có mẫu tấn công

**Gặp khi:** chạy B, C lượt 1 trên bộ repo công ty Z (P20), qua cổng LLM tương thích OpenAI ghi trong kế hoạch P20.

**Triệu chứng:** một số nhận định có lỗi `llm_error: HTTP 403: <html>…403 Forbidden…`, trang HTML của Cloudflare.
Thử lại 7 lần trong khoảng 7 phút vẫn 403, trong khi lời gọi khác cùng lúc vẫn qua. Mọi nhận định bị chặn thuộc
cảnh báo path traversal (CWE-22, CWE-23), HttpURLConnection tới `http://localhost` hoặc máy nội bộ (CWE-319) và
command injection (CWE-78).

**Nguyên nhân:** WAF của Cloudflare chặn theo nội dung thân request, không phải giới hạn tốc độ hay lỗi mạng. Gửi
thẳng một câu hỏi ngắn tới cổng (2026-12-08, 12:51 +07):

| Nội dung có | Kết quả |
|---|---|
| mã Java thường | 200 |
| `new File(dir, "../../etc/passwd")` | 403, lặp lại 4/4 lần |
| `new URL("http://localhost:8081/health")` | 403, 4/4 |
| `Runtime.getRuntime().exec("lpr -P " + printer)` | 403, 4/4 |
| `new File(EXPORT_DIR, requested)`, `http://payroll.corp.internal`, `ProcessBuilder("/bin/sh", ...)` | 200 |

B và C gửi ngữ cảnh khác nhau, nên cùng một cảnh báo có thể bị chặn ở B mà qua ở C.

**Hệ quả và cách xử lý:**

- Nhận định bị chặn rơi về "chưa rõ", cảnh báo vẫn hiện: đúng thiết kế an toàn (không loại cảnh báo khi không có
  câu trả lời). Báo cáo P20 ghi số cảnh báo bị chặn và tính thêm FP-removal, TP-loss trên tập cảnh báo mà cả B và C
  đều có câu trả lời của mô hình.
- Không lách WAF (nén thân request, mã hóa mã nguồn): đó là vượt kiểm soát của bên cung cấp cổng, và đổi nội dung
  mô hình thấy.
- Hook trên máy chạy nhóm chỉ thử lại 403 một lần (trước là 7 lần, mất khoảng 7 phút mỗi PR mà không đổi kết quả).
- Khi triển khai thật, cổng LLM đặt sau WAF dùng chung sẽ chặn đúng những cảnh báo bảo mật cần xem nhất. Cần cổng
  riêng hoặc tắt luật WAF cho đường dẫn API của LLM.
- Chưa kiểm: lỗi 403 ở các lượt chạy trước với cùng cổng (P17, PR #23) có phải cùng nguyên nhân không. Comment trong
  hook cũ gọi đó là "trang thử thách đôi khi xuất hiện".
