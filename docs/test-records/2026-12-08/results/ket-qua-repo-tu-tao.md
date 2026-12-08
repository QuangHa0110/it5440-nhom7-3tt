# Kết quả A, B, C trên bộ repo Java tự tạo có lỗi gieo — 2026-12-08

Số liệu lấy từ [`reports/results/synthetic-java-2026-12-08/score.md`](../../../../reports/results/synthetic-java-2026-12-08/score.md),
do `python -m pr_triage.evaluation.synthetic score` tạo từ kết quả chạy thô (không commit). Bảng từng cảnh báo kèm
đáp án và nhãn B, C: `alerts.tsv` cùng thư mục. Trình bày theo mẫu báo cáo đợt chạy của nhóm, thêm các chỉ số của
proposal mục RQ2.

> **Nguồn dữ liệu:** 6 repo Java nhỏ do nhóm tự viết ([`demo/synthetic-java/`](../../../../demo/synthetic-java/README.md)),
> mỗi vị trí công cụ quét báo đã được quyết định là lỗi thật hay cảnh báo sai lúc viết mã. **Không phải mã của công
> ty Z, không phải mã nguồn mở, không có lập trình viên thật.** Số liệu đo khả năng phân loại của B và C trên tập có
> đáp án biết trước; không đo tỉ lệ cảnh báo sai hay hành vi lập trình viên ở Z.

## 1. Thông tin đợt chạy

| Mục | Giá trị |
|---|---|
| Khóa cấu hình | Tag `synth-freeze-1-public` (commit `cda9579`). Máy chạy đã checkout commit `256c09c` qua tag cục bộ `synth-freeze-1`, gắn trước lượt B, C đầu tiên. Hai commit có cùng cây `demo/`, `src/`, `tests/`, `configs/` (cây `demo/synthetic-java` là `dad2c20f`), chỉ khác hai dòng tài liệu đã bỏ tên cổng LLM nội bộ. `256c09c` không đưa lên repo công khai |
| Công cụ quét (A) | Semgrep CE 1.185.0, bộ `p/default` 1074 luật, `--no-secrets` |
| B, C | Prompt `v1`, B bán kính 40 dòng, hiển thị theo C, trần 3.000.000 token mỗi PR |
| Mô hình | Mô hình suy luận qua cổng LLM tương thích OpenAI, giống P17. Khác mô hình đã khóa ở `eval-freeze-1` vì máy chạy không có khóa cổng LLM của nhóm |
| Trần token đầu ra | 4000 mỗi lời gọi (`PR_TRIAGE_LLM_MAX_TOKENS`). Mô hình tính token suy luận vào phần đầu ra; P17 dùng 1500 và có 23/112 nhãn bị cắt cụt |
| Số lượt | 2 lượt độc lập. Mỗi lượt và mỗi repo một SQLite riêng, lượt 2 không dùng lại nhận định của lượt 1 |
| Thời điểm | Lượt 1 bắt đầu 12:24, lượt 2 bắt đầu 12:55, xong 13:10 (+07), 2–4 PR chạy song song |
| Máy chạy | Máy Linux của nhóm, trong container `tools/triage.sh` |

## 2. Quy mô

| Mục | Giá trị |
|---|---|
| Repo / PR | 6 / 24 (mỗi repo 4 PR) |
| Vị trí gieo | 136: 73 lỗi thật, 63 cảnh báo sai theo thiết kế, 23 CWE |
| Vị trí A báo được | 136/136 |
| Cảnh báo mới của A | 159 mỗi lượt, khớp đáp án 159/159. Lỗi thật / sai: 87 / 72 |
| Tỉ lệ cảnh báo sai nền | 45,3% (72/159, KTC 95% 37,7–53,0%). Do người thiết kế chọn, không phải tỉ lệ thực tế |

Một vị trí có thể sinh vài cảnh báo khác luật, ví dụ cookie sinh 3 cảnh báo, DES sinh 3. Vì vậy 136 vị trí cho 159
cảnh báo.

## 3. Xử lý cảnh báo của lập trình viên

Không áp dụng. Repo tự tạo không có tác giả thật để sửa, trả lời `fp`/`tp` hay bỏ qua cảnh báo, và bot không đăng
comment lên máy chủ git.

## 4. Lọc bằng LLM

Giữ là `likely_true`, loại là `likely_false` (cảnh báo bị thu gọn), chưa rõ là `unknown`, sai dạng là `invalid`.
Mọi nhãn khác `likely_false` đều để cảnh báo hiện. FP-removal là tỉ lệ cảnh báo sai bị loại. TP-loss là tỉ lệ cảnh
báo lỗi thật bị loại. Khoảng tin cậy Wilson 95%.

| Lượt | Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss | Vị trí lỗi thật mất hết cảnh báo |
|---|---|---|---|---|---|
| 1 | B | 83 / 52 / 24 / 0 | 70,8% (51/72; 59,5–80,1%) | 1,1% (1/87; 0,2–6,2%) | 0/73 |
| 1 | C | 83 / 45 / 31 / 0 | 62,5% (45/72; 51,0–72,8%) | 0,0% (0/87; 0,0–4,2%) | 0/73 |
| 2 | B | 81 / 54 / 24 / 0 | 73,6% (53/72; 62,4–82,4%) | 1,1% (1/87; 0,2–6,2%) | 0/73 |
| 2 | C | 78 / 49 / 31 / 1 | 68,1% (49/72; 56,6–77,7%) | 0,0% (0/87; 0,0–4,2%) | 0/73 |

**So B với C (McNemar, đúng là giữ lỗi thật hoặc loại cảnh báo sai):** lượt 1 chỉ B đúng 14, chỉ C đúng 11, p = 0,69.
Lượt 2 là 15 và 11, p = 0,557. Không có khác biệt có ý nghĩa thống kê.

**Lỗi thật duy nhất bị loại** (cả hai lượt, chỉ B): cảnh báo `cbc-padding-oracle` tại vị trí DES của
`warehouse-stock` PR 4. B lập luận đoạn mã chỉ mã hóa, không có đường giải mã nên không có padding oracle. Hai cảnh
báo DES khác cùng vị trí được B giữ, nên lập trình viên vẫn thấy lỗi này. Đây là giới hạn của đáp án gán theo vị trí:
mọi cảnh báo tại một vị trí lỗi thật đều tính là thật, kể cả khi luật của cảnh báo đó không khớp hẳn.

**Cảnh báo sai cả B và C đều giữ:** 4 ở lượt 1, 1 ở lượt 2. Riêng `ws-03-session-locale` (CWE-501) bị giữ ở cả hai
lượt. Theo đáp án, giá trị từ Accept-Language ghi vào session chỉ dùng chọn ngôn ngữ giao diện, không tham gia quyết
định phân quyền nào.

**Cảnh báo bị cổng LLM chặn.** Mỗi lượt có 19–20 cảnh báo có ít nhất một nhận định không có nhãn, 10 trong số đó là
lỗi thật. Trừ một nhãn C bị cắt cụt ở lượt 2, tất cả là HTTP 403 do WAF của Cloudflare trước cổng LLM chặn theo nội
dung (đường dẫn `../`, URL `http://localhost`, `Runtime.exec`; xem [devlog](../../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md)).
Các cảnh báo này vẫn hiện. Chỉ tính các cảnh báo mà cả B và C đều có câu trả lời của mô hình:

| Lượt | Cảnh báo | Cách | FP-removal | TP-loss |
|---|---|---|---|---|
| 1 | 140 (77 thật) | B | 81,0% (51/63; 69,6–88,8%) | 1,3% (1/77) |
| 1 | | C | 69,8% (44/63; 57,6–79,8%) | 0,0% (0/77) |
| 2 | 139 (77 thật) | B | 83,9% (52/62; 72,8–91,0%) | 1,3% (1/77) |
| 2 | | C | 77,4% (48/62; 65,6–86,0%) | 0,0% (0/77) |

McNemar trên tập này: lượt 1 p = 0,189, lượt 2 p = 0,286.

**Độ ổn định giữa hai lượt** (159 cảnh báo): B đổi nhãn 5 cảnh báo (3,1%), đổi quyết định thu gọn 4 (2,5%). C đổi nhãn
12 (7,5%), đổi quyết định 8 (5,0%).

**Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất**, ngoại suy theo tỉ lệ nền của proposal. Tỉ lệ nền 45,3% của bộ mẫu do
người thiết kế chọn nên không dùng để suy ra lợi ích. C không mất cảnh báo lỗi thật nào nên tỉ số không xác định.

| Tỉ lệ nền | B lượt 1 | B lượt 2 |
|---|---|---|
| 22,2%, Idan và cộng sự [1] | 17,6 | 18,3 |
| 76%, Du và cộng sự (Tencent) [6] | 195,1 | 202,8 |
| 88,4%, đánh giá mã nguồn mở của nhóm 2026-11-18 | 469,3 | 487,7 |
| 92%, Sifting the Noise [5] | 708,7 | 736,5 |

## 5. Chi phí

| Mục | Lượt 1 | Lượt 2 |
|---|---|---|
| Token B và C cộng lại, cả lượt | 545.162 | 551.298 |
| Token mỗi cảnh báo | 3.429 | 3.467 |
| Token mỗi PR (trung vị / lớn nhất) | 22.342 / 37.763 | 24.054 / 35.117 |
| Thời gian mỗi PR (trung vị / lâu nhất) | 51 s / 890 s | 43 s / 88 s |

Cổng không báo giá nên không quy ra tiền. Thời gian lâu nhất của lượt 1 gồm các lần chờ thử lại lỗi 403. Khi đó hook
thử lại 7 lần, tới khoảng 7 phút mỗi PR. Từ giữa lượt 1, hook chỉ thử lại một lần vì lỗi 403 lặp lại ổn định. Việc
này chỉ đổi thời gian, không đổi nhãn.

## 6. Ghi chú và giới hạn

1. **Đáp án theo thiết kế, không phải nhãn người gán.** Mã và đáp án do một thành viên viết cùng Claude Code, chưa có
   người thứ hai kiểm lại. Mỗi vị trí có lý do một câu trong `answer-key.yml` để kiểm.
2. **Mã tự viết dễ hơn mã thật.** Mỗi lỗi nằm gọn trong vài hàm, ít tầng gián tiếp, nên FP-removal ở đây nhiều khả năng
   cao hơn trên mã thật. Bộ mẫu chỉ có lỗi mà A báo được, nên không đo được lỗi A bỏ sót.
3. **Mô hình khác mô hình đã khóa** ở `eval-freeze-1`, giống P17. Không so số ở đây với đánh giá mã nguồn mở
   2026-11-18 như cùng một cấu hình.
4. **Điều chỉnh trước khi khóa** (kịch bản 01): tách vị trí cùng CWE sang hàm khác, thêm CWE-319 cho
   `ib-02-hostname`. Không đổi `truth` của vị trí nào. Sau khi khóa chỉ sửa công cụ chấm (gộp lần chạy lại, tách cảnh
   báo có nhận định lỗi, ngoại suy, đếm theo vị trí), không sửa mã mẫu hay đáp án.
5. **Lượt chạy bị hủy:** hai lần khởi chạy lượt 1 đầu tiên (12:20 và 12:22) bị dừng sau 1 và 6 PR. Lần đầu vì token
   cổng sắp hết hạn mà chưa được làm mới. Lần sau vì chạy 6 PR song song bị giới hạn tốc độ (HTTP 429). Kết quả hai lần
   đó cất riêng trên máy chạy, không dùng để chấm. Lượt 1 chính thức chạy lại từ đầu với SQLite mới.
6. **Lỗi Semgrep khi chạy song song** (`io_uring`, mã thoát 2) được xử lý bằng `EIO_BACKEND=posix` trước khi khóa; xem
   [devlog](../../../devlog/2026-12-08-semgrep-io-uring-khi-chay-song-song.md). Không lượt nào ở hai lượt chính bị
   `failed`.
