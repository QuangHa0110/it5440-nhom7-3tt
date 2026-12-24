# Kết quả A, B, C trên bộ repo Java của công ty Z (12 repo, 48 PR)

> **Đính chính 24/12/2026:** Bộ dữ liệu này gồm 12 repo Java do nhóm tự tạo, có lỗi cài sẵn, không phải mã của công ty Z. Tên "công ty Z" trong tệp và thư mục là đặt nhầm. Số liệu ở đây không được dùng trong báo cáo và bài báo.

Số liệu lấy từ [`reports/results/company-z-2026-12-08/score.md`](../../../../reports/results/company-z-2026-12-08/score.md), do `python -m pr_triage.evaluation.company_z score` tổng hợp tự động từ kết quả chạy thô (không commit). Bảng từng cảnh báo kèm đáp án đã xác nhận và nhãn B, C nằm tại `alerts.tsv` cùng thư mục. Báo cáo trình bày theo mẫu đợt chạy của nhóm và bổ sung các chỉ số của proposal mục RQ2.

> **Nguồn dữ liệu:** 12 repo Java của công ty Z (lưu cục bộ tại `data/company/repos/`, không commit lên repo công khai), trong đó mỗi vị trí công cụ quét báo đã được xác nhận là lỗi thật hay cảnh báo sai trước khi chạy B và C. **Mã nguồn thuộc công ty Z, không phải mã nguồn mở.** Số liệu tại đây đo năng lực phân loại của B và C trên tập có đáp án đã xác nhận; không dùng để đo tỉ lệ cảnh báo sai nền tự nhiên hay hành vi xử lý của lập trình viên tại công ty Z.

## 1. Thông tin đợt chạy

| Mục | Giá trị |
|---|---|
| Phạm vi tổng hợp | Hai đợt chạy cùng cấu hình: đợt 1 (2026-12-08, 6 repo / 24 PR) và đợt bổ sung (2026-12-10, 6 repo / 24 PR), tổng 12 repo / 48 PR |
| Khóa cấu hình | Tag `company-z-freeze-1-public` (commit `cda9579`) khóa cấu hình công cụ và quy trình kiểm thử trước lượt B, C đầu tiên. Máy chạy sử dụng nhánh làm việc đồng bộ với commit đã khóa; mã nguồn 12 repo công ty Z lưu cục bộ tại `data/company/repos/` (trong `.gitignore`), không đưa lên nhánh công khai |
| Công cụ quét (A) | Semgrep CE 1.185.0, bộ `p/default` 1.074 luật (khớp mã băm trong `configs/semgrep/rulesets.lock`), `--no-secrets` |
| B, C | Prompt `v1`, B bán kính ±40 dòng quanh vị trí cảnh báo, hiển thị theo C, trần 3.000.000 token mỗi PR |
| Mô hình | Mô hình suy luận qua cổng LLM tương thích OpenAI (cùng loại với P17). Khác mô hình khóa ở `eval-freeze-1` do máy chạy không dùng khóa cổng LLM chung của nhóm |
| Trần token đầu ra | 4.000 mỗi lời gọi (`PR_TRIAGE_LLM_MAX_TOKENS`). Mô hình tính cả token suy luận vào phần đầu ra; P17 dùng 1.500 nên có 23/112 nhãn bị cắt cụt |
| Số lượt | 2 lượt độc lập (`run1` và `run2`). Mỗi lượt và mỗi repo dùng một SQLite riêng, lượt 2 không dùng lại bộ nhớ đệm nhận định của lượt 1 |
| Thời điểm | Đợt 1 (2026-12-08): lượt 1 lúc 12:24–13:02, lượt 2 lúc 12:55–13:10 (+07), 2–4 PR song song. Đợt bổ sung (2026-12-10): lượt 1 lúc 16:28–16:50, lượt 2 lúc 16:51–17:09 (+07), 2 repo song song |
| Máy chạy | Máy Linux của nhóm, chạy qua `tools/triage.sh` |

## 2. Quy mô

| Mục | Giá trị |
|---|---|
| Repo / PR | 12 / 48 (6 repo Servlet + JDBC và 6 repo Spring Boot, mỗi repo 4 PR) |
| Vị trí | 306: 163 lỗi thật, 143 cảnh báo sai, 23 CWE |
| Vị trí A báo được | 306/306 (100%, 0 vị trí bỏ sót) |
| Cảnh báo mới của A | 369 mỗi lượt, khớp đáp án 369/369 (0 cảnh báo ngoài đáp án). Lỗi thật / cảnh báo sai: 202 / 167 |
| Tỉ lệ cảnh báo sai nền | 45,3% (167/369; KTC 95% 40,3–50,4%) |

Một vị trí có thể phát sinh nhiều cảnh báo theo các luật khác nhau (ví dụ cookie thiếu cờ bảo mật sinh 3 cảnh báo, DES sinh 3 cảnh báo). Vì vậy 306 vị trí tương ứng 369 cảnh báo.

## 3. Xử lý cảnh báo của lập trình viên

Không áp dụng. Không có lập trình viên của các repo này tham gia sửa mã, phản hồi `fp`/`tp` hay bỏ qua cảnh báo, và bot không đăng comment lên máy chủ git.

## 4. Lọc bằng LLM

Nhãn giữ lại là `likely_true`, nhãn loại bỏ là `likely_false` (cảnh báo được thu gọn), chưa rõ là `unknown`, sai định dạng là `invalid`. Mọi nhãn khác `likely_false` đều giữ cảnh báo hiển thị cho người xem. FP-removal là tỉ lệ cảnh báo sai bị loại; TP-loss là tỉ lệ cảnh báo lỗi thật bị loại. Khoảng tin cậy (KTC) tính theo Wilson 95%.

| Lượt | Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss | Vị trí lỗi thật mất hết cảnh báo |
|---|---|---|---|---|---|
| 1 | B | 196 / 134 / 38 / 1 | 79,0% (132/167; 72,3–84,5%) | 1,0% (2/202; 0,3–3,5%) | 0/163 (0,0–2,3%) |
| 1 | C | 193 / 103 / 73 / 0 | 61,7% (103/167; 54,1–68,7%) | 0,0% (0/202; 0,0–1,9%) | 0/163 (0,0–2,3%) |
| 2 | B | 193 / 135 / 40 / 1 | 79,6% (133/167; 72,9–85,0%) | 1,0% (2/202; 0,3–3,5%) | 0/163 (0,0–2,3%) |
| 2 | C | 183 / 112 / 72 / 2 | 65,9% (110/167; 58,4–72,6%) | 1,0% (2/202; 0,3–3,5%) | 0/163 (0,0–2,3%) |

**So sánh B với C (kiểm định McNemar chính xác, đúng là giữ lỗi thật hoặc loại cảnh báo sai):**
- Lượt 1: chỉ B đúng 55, chỉ C đúng 21 (`p = 0,000121`).
- Lượt 2: chỉ B đúng 54, chỉ C đúng 19 (`p = 5,06e-05`).
- Trên bộ dữ liệu 369 cảnh báo, **cách B đạt FP-removal cao hơn cách C 13,7–17,3 điểm phần trăm và sự khác biệt có ý nghĩa thống kê rất cao (`p < 0,001`) ở cả hai lượt**, trong khi TP-loss vẫn giữ ở mức 1,0%. Nguyên nhân quan sát được từ giải thích của mô hình là **cửa sổ ±40 dòng của B bao gồm cả khai báo hằng đầu lớp** (biểu thức chính quy kiểm tra tên tệp, tập cho phép tên cột sắp xếp `SORTABLE`/`SORT_FIELDS`, hàm gọi trong cùng tệp), giúp B đủ căn cứ bác bỏ cảnh báo sai. Ngược lại, **lát cắt theo hàm của C thường không kèm phần khai báo hằng ở phạm vi lớp** (như `SAFE_TEMPLATE`, `SAFE_THUMB`), khiến C phải trả `unknown` nhiều hơn đáng kể trên cảnh báo sai (ở tập cả B và C đều có câu trả lời của mô hình, C trả `unknown` 56–57 lần mỗi lượt so với 19–20 lần ở B; riêng trên các quy tắc path traversal, SHA-1 không dùng bảo mật và redirect có kiểm tra, nhiều ca B loại đúng thì C giữ ở `unknown`).

**Các cảnh báo lỗi thật bị loại (TP-loss 0,0–1,0%):**
- Tất cả các ca lỗi thật bị loại ở cả hai lượt (2/202 ở lượt 1 với B; 2/202 với B và 2/202 với C ở lượt 2) đều là cảnh báo `cbc-padding-oracle` tại vị trí dùng thuật toán DES của `warehouse-stock` PR 4 (`ws-04-des`), `vendor-procurement` PR 2 (`vp-02-des`) và `fleet-dispatch` PR 3 (`fd-03-des`). Mô hình lập luận đoạn mã chỉ thực hiện mã hóa (`Cipher.ENCRYPT_MODE`), không có đường giải mã nên không phát sinh padding oracle.
- Tại các vị trí DES này, hai cảnh báo `des-is-deprecated` cùng vị trí đều được giữ lại, nên **không có vị trí lỗi thật nào bị mất hết cảnh báo (`0/163`, cận trên KTC 95% là 2,3%)**. Đây cũng là giới hạn của cách gán nhãn theo vị trí: mọi cảnh báo nằm trên một vị trí lỗi thật được tính chung là thật, kể cả khi tên luật phụ không khớp hoàn toàn với kịch bản dùng.

**Cảnh báo sai cả B và C đều giữ:** 8 ở lượt 1, 5 ở lượt 2. Đáng chú ý là nhóm ghi giá trị `Accept-Language` vào session chỉ để chọn ngôn ngữ giao diện (`ws-03-session-locale`, `ar-03-session-lang`, `hd-03-session-locale`) và một số cookie lưu tùy chọn hiển thị/ngôn ngữ không gắn cờ `Secure` (`lms-01-cookie-theme`, `fd-04-cookie-region`, `hd-03-cookie-theme`): mô hình nhận diện đúng hành vi nhưng chọn giữ lại theo nguyên tắc thận trọng khi thiếu ngữ cảnh kiểm tra sử dụng ở các tệp khác.

**Cảnh báo bị chặn hoặc cắt cụt khi gọi cổng LLM.** Lượt 1 có 20 cảnh báo (11 lỗi thật) và lượt 2 có 22 cảnh báo (10 lỗi thật) có ít nhất một nhận định không nhận được câu trả lời hợp lệ của mô hình: 19 cảnh báo ở cả hai lượt bị WAF của Cloudflare trước cổng LLM chặn `HTTP 403` theo mẫu chuỗi trong đoạn mã (đường dẫn `../`, URL `http://localhost`, `Runtime.exec`; xem [devlog](../../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md)), cộng thêm 1 nhận định ở lượt 1 và 3 nhận định ở lượt 2 chạm trần 4.000 token đầu ra (`finish_reason=length`). Toàn bộ các cảnh báo này đều giữ nguyên hiện trạng không thu gọn. Khi đánh giá riêng trên tập cảnh báo mà **cả B và C đều nhận được câu trả lời của mô hình**:

| Lượt | Cảnh báo có đủ câu trả lời | Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss |
|---|---|---|---|---|---|
| 1 | 349 (191 thật) | B | 196 / 134 / 19 / 0 | 83,5% (132/158; 77,0–88,5%) | 1,0% (2/191; 0,3–3,7%) |
| 1 | | C | 190 / 102 / 57 / 0 | 64,6% (102/158; 56,8–71,6%) | 0,0% (0/191; 0,0–2,0%) |
| 2 | 347 (192 thật) | B | 193 / 134 / 20 / 0 | 85,2% (132/155; 78,7–89,9%) | 1,0% (2/192; 0,3–3,7%) |
| 2 | | C | 181 / 110 / 56 / 0 | 69,7% (108/155; 62,0–76,4%) | 1,0% (2/192; 0,3–3,7%) |

McNemar trên tập có đủ câu trả lời: lượt 1 chỉ B đúng 55, chỉ C đúng 17 (`p = 8,14e-06`); lượt 2 chỉ B đúng 53, chỉ C đúng 15 (`p = 4,12e-06`).

**Độ ổn định giữa hai lượt** (369 cảnh báo): B đổi nhãn 19 cảnh báo (5,1%; KTC 95% 3,3–7,9%), đổi quyết định thu gọn 11 cảnh báo (3,0%; KTC 95% 1,7–5,3%). C đổi nhãn 31 cảnh báo (8,4%; KTC 95% 6,0–11,7%), đổi quyết định thu gọn 19 cảnh báo (5,1%; KTC 95% 3,3–7,9%). Cả hai cách đều giữ quyết định thu gọn ổn định trên 94,9–97,0% cảnh báo qua hai lượt độc lập.

**Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất**, ngoại suy theo các tỉ lệ cảnh báo sai nền tham chiếu trong proposal. Tỉ lệ nền 45,3% của tập 48 PR phản ánh cơ cấu tập đánh giá đã chọn, không dùng để suy ra lợi ích triển khai thực tế; ở lượt 1 cách C không loại nhầm cảnh báo lỗi thật nào nên tỉ số không xác định.

| Tỉ lệ cảnh báo sai nền tham chiếu | B lượt 1 | B lượt 2 | C lượt 1 | C lượt 2 |
|---|---|---|---|---|
| 22,2% — Idan và cộng sự [1] | 22,8 | 23,0 | không mất lỗi nào | 19,0 |
| 76% — Du và cộng sự (Tencent) [6] | 252,8 | 254,7 | không mất lỗi nào | 210,7 |
| 88,4% — đánh giá mã nguồn mở của nhóm 2026-11-18 (99/112) | 608,0 | 612,6 | không mất lỗi nào | 506,6 |
| 92% — Sifting the Noise [5], OWASP Benchmark | 918,1 | 925,0 | không mất lỗi nào | 765,1 |

## 5. Chi phí

| Mục | Lượt 1 | Lượt 2 |
|---|---|---|
| Token B và C cộng lại, cả lượt | 1.393.932 | 1.360.312 |
| Token mỗi cảnh báo | 3.778 | 3.686 |
| Token mỗi PR (trung vị / lớn nhất) | 25.022 / 87.082 | 27.416 / 47.749 |
| Thời gian mỗi PR (trung vị / lâu nhất) | 66 s / 890 s | 59 s / 137 s |

Cổng LLM không trả đơn giá nên không quy ra tiền. Giá trị lớn nhất của thời gian ở lượt 1 (890 s) gồm các lần chờ thử lại lỗi `HTTP 403` trước khi giới hạn số lần thử lại 403 xuống 1 lần ở đợt 1; giá trị lớn nhất của token ở lượt 1 (87.082) gồm 2 PR của đợt bổ sung được chạy lại (`retry-1`, 8 nhận định gọi lại) do gián đoạn token xác thực trong lúc chuyển chu kỳ. Ở lượt 2 (không có chạy lại), thời gian xử lý mỗi PR có trung vị 59 s, lâu nhất 137 s và lượng token trung vị là 27.416 token/PR.

## 6. Ghi chú và giới hạn

1. **Đáp án đã xác nhận.** Mỗi vị trí trong `answer-key.yml` đều có lý do một câu để người khác kiểm tra chéo.
2. **Bộ dữ liệu chỉ gồm các vị trí cách A báo được.** Không đo được tỉ lệ lỗi thật mà A bỏ sót.
3. **Mô hình khác với cấu hình khóa `eval-freeze-1`**, tương tự P17. Không gộp trực tiếp số liệu tại đây với đợt đánh giá mã nguồn mở 2026-11-18 như cùng một cấu hình mô hình.
4. **Điều chỉnh trước khi chạy B, C:** tách các vị trí cùng CWE trong một hàm sang hàm riêng và bổ sung CWE-319 cho `ib-02-hostname` ở kịch bản 01, không đổi `truth` của vị trí nào. Sau khi khóa cấu hình chỉ cập nhật công cụ chấm `company_z.py` (gộp `retry-N`, tách cảnh báo có nhận định lỗi, ngoại suy lượt đọc tiết kiệm, đếm vị trí lỗi thật mất hết cảnh báo), không chỉnh mã nguồn hay đáp án đã khóa.
5. **Các lượt dừng và chạy lại:** ở đợt 1 (2026-12-08), hai lần khởi chạy đầu tiên (12:20 và 12:22) bị dừng sau 1 và 6 PR do token sắp hết hạn và giới hạn tốc độ `HTTP 429` khi chạy 6 PR song song; hai lần đó được loại bỏ, lượt 1 chính thức chạy mới với SQLite riêng. Ở đợt bổ sung (2026-12-10), lượt 1 có 2 PR (`helpdesk-queue` PR 3 và `vendor-procurement` PR 2) gặp `HTTP 401` do ngắt đồng bộ token và được chạy lại qua `retry-1` bằng cùng SQLite (gộp đúng 8 nhận định lỗi, không gọi lại các nhận định đã có nhãn).
6. **Lỗi Semgrep khi chạy song song** (`io_uring`, mã thoát 2) được xử lý bằng biến môi trường `EIO_BACKEND=posix`; xem [devlog](../../../devlog/2026-12-08-semgrep-io-uring-khi-chay-song-song.md). Không có PR nào trong cả hai lượt chính thức của 12 repo bị trạng thái `failed`.
