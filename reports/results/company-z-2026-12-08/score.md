# Kết quả chấm theo đáp án đã xác nhận

> **Đính chính 24/12/2026:** Bộ dữ liệu này gồm 12 repo Java do nhóm tự tạo, có lỗi cài sẵn, không phải mã của công ty Z. Tên "công ty Z" trong tệp và thư mục là đặt nhầm. Số liệu ở đây không được dùng trong báo cáo và bài báo.

Bộ dữ liệu: 12 repo, 48 PR, 306 vị trí (163 lỗi thật). A báo 306/306 vị trí ở lượt đầu.

## Lượt `run1`

| Chỉ số | Giá trị |
|---|---|
| Số PR đã quét | 48 |
| Số PR có cảnh báo mới | 48 |
| Tổng số cảnh báo mới | 369 (khớp đáp án 369) |
| Lỗi thật / cảnh báo sai | 202 / 167 |
| Tỉ lệ cảnh báo sai nền | 45.3% (167/369, KTC 95% 40.3–50.4%) |
| Trạng thái lượt chạy (sau khi chạy lại) | {'ok': 38, 'degraded': 10} |
| Thời gian mỗi lượt (trung vị / lâu nhất) | 66 s / 890 s |
| Nhận định gọi lại sau lỗi đường truyền | 8 (ở 2 PR, thời gian và token cộng cả lần chạy lại) |
| Token mỗi PR có cảnh báo (trung vị / lớn nhất) | 25,022 / 87,082 |
| Token mỗi cảnh báo (B và C cộng lại) | 3,778 |

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss | Vị trí lỗi thật bị mất hết cảnh báo | Lượt đọc tiết kiệm / lỗi mất | Lỗi gọi |
|---|---|---|---|---|---|---|
| B | 196 / 134 / 38 / 1 | 79.0% (132/167, KTC 95% 72.3–84.5%) | 1.0% (2/202, KTC 95% 0.3–3.5%) | 0.0% (0/163, KTC 95% 0.0–2.3%) | 66.0 | 20 |
| C | 193 / 103 / 73 / 0 | 61.7% (103/167, KTC 95% 54.1–68.7%) | 0.0% (0/202, KTC 95% 0.0–1.9%) | 0.0% (0/163, KTC 95% 0.0–2.3%) | không mất lỗi nào | 15 |

McNemar B so với C: chỉ B đúng 55, chỉ C đúng 21, p = 0.000121.

Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, ngoại suy theo tỉ lệ cảnh báo sai nền khác (FP-removal và TP-loss của lượt này):

| Tỉ lệ nền | B | C |
|---|---|---|
| 22,2% — Idan và cộng sự [1] | 22.8 | không mất lỗi nào |
| 76% — Du và cộng sự, Tencent [6] | 252.8 | không mất lỗi nào |
| 88,4% — đánh giá mã nguồn mở của nhóm 2026-11-18 (99/112) | 608.0 | không mất lỗi nào |
| 92% — Sifting the Noise [5], OWASP Benchmark | 918.1 | không mất lỗi nào |

Cảnh báo có ít nhất một nhận định lỗi (không có nhãn của mô hình, cảnh báo vẫn hiện): 20, trong đó 11 lỗi thật. Theo luật: httpservlet-path-traversal 4, httpurlconnection-http-request 3, insecure-trust-manager 2, tainted-cmd-from-http-request 1, tainted-file-path 8, use-of-md5 1, weak-ssl-context 1.

Chỉ tính 349 cảnh báo cả B và C đều có câu trả lời của mô hình (191 lỗi thật):

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss |
|---|---|---|---|
| B | 196 / 134 / 19 / 0 | 83.5% (132/158, KTC 95% 77.0–88.5%) | 1.0% (2/191, KTC 95% 0.3–3.7%) |
| C | 190 / 102 / 57 / 0 | 64.6% (102/158, KTC 95% 56.8–71.6%) | 0.0% (0/191, KTC 95% 0.0–2.0%) |

McNemar trên tập này: chỉ B đúng 55, chỉ C đúng 17, p = 8.14e-06.

## Lượt `run2`

| Chỉ số | Giá trị |
|---|---|
| Số PR đã quét | 48 |
| Số PR có cảnh báo mới | 48 |
| Tổng số cảnh báo mới | 369 (khớp đáp án 369) |
| Lỗi thật / cảnh báo sai | 202 / 167 |
| Tỉ lệ cảnh báo sai nền | 45.3% (167/369, KTC 95% 40.3–50.4%) |
| Trạng thái lượt chạy | {'ok': 36, 'degraded': 12} |
| Thời gian mỗi lượt (trung vị / lâu nhất) | 59 s / 137 s |
| Token mỗi PR có cảnh báo (trung vị / lớn nhất) | 27,416 / 47,749 |
| Token mỗi cảnh báo (B và C cộng lại) | 3,686 |

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss | Vị trí lỗi thật bị mất hết cảnh báo | Lượt đọc tiết kiệm / lỗi mất | Lỗi gọi |
|---|---|---|---|---|---|---|
| B | 193 / 135 / 40 / 1 | 79.6% (133/167, KTC 95% 72.9–85.0%) | 1.0% (2/202, KTC 95% 0.3–3.5%) | 0.0% (0/163, KTC 95% 0.0–2.3%) | 66.5 | 20 |
| C | 183 / 112 / 72 / 2 | 65.9% (110/167, KTC 95% 58.4–72.6%) | 1.0% (2/202, KTC 95% 0.3–3.5%) | 0.0% (0/163, KTC 95% 0.0–2.3%) | 55.0 | 17 |

McNemar B so với C: chỉ B đúng 54, chỉ C đúng 19, p = 5.06e-05.

Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, ngoại suy theo tỉ lệ cảnh báo sai nền khác (FP-removal và TP-loss của lượt này):

| Tỉ lệ nền | B | C |
|---|---|---|
| 22,2% — Idan và cộng sự [1] | 23.0 | 19.0 |
| 76% — Du và cộng sự, Tencent [6] | 254.7 | 210.7 |
| 88,4% — đánh giá mã nguồn mở của nhóm 2026-11-18 (99/112) | 612.6 | 506.6 |
| 92% — Sifting the Noise [5], OWASP Benchmark | 925.0 | 765.1 |

Cảnh báo có ít nhất một nhận định lỗi (không có nhãn của mô hình, cảnh báo vẫn hiện): 22, trong đó 10 lỗi thật. Theo luật: httpservlet-path-traversal 4, httpurlconnection-http-request 3, insecure-trust-manager 2, tainted-cmd-from-http-request 1, tainted-file-path 8, use-of-sha1 2, weak-ssl-context 2.

Chỉ tính 347 cảnh báo cả B và C đều có câu trả lời của mô hình (192 lỗi thật):

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss |
|---|---|---|---|
| B | 193 / 134 / 20 / 0 | 85.2% (132/155, KTC 95% 78.7–89.9%) | 1.0% (2/192, KTC 95% 0.3–3.7%) |
| C | 181 / 110 / 56 / 0 | 69.7% (108/155, KTC 95% 62.0–76.4%) | 1.0% (2/192, KTC 95% 0.3–3.7%) |

McNemar trên tập này: chỉ B đúng 53, chỉ C đúng 15, p = 4.12e-06.

## Độ ổn định giữa hai lượt

Cảnh báo có ở cả hai lượt: 369.

| Cách | Đổi nhãn bất kỳ | Đổi quyết định thu gọn |
|---|---|---|
| B | 5.1% (19/369, KTC 95% 3.3–7.9%) | 3.0% (11/369, KTC 95% 1.7–5.3%) |
| C | 8.4% (31/369, KTC 95% 6.0–11.7%) | 5.1% (19/369, KTC 95% 3.3–7.9%) |

## Theo CWE (lượt đầu)

| CWE | Thật | Sai | A báo thật | A báo sai |
|---|---|---|---|---|
| CWE-1004 | 2 | 3 | 2 | 3 |
| CWE-183 | 4 | 4 | 4 | 4 |
| CWE-22 | 9 | 9 | 9 | 9 |
| CWE-23 | 2 | 2 | 2 | 2 |
| CWE-276 | 3 | 3 | 3 | 3 |
| CWE-295 | 11 | 0 | 11 | 0 |
| CWE-319 | 12 | 12 | 12 | 12 |
| CWE-326 | 6 | 10 | 6 | 10 |
| CWE-327 | 3 | 0 | 3 | 0 |
| CWE-328 | 10 | 10 | 10 | 10 |
| CWE-330 | 11 | 11 | 11 | 11 |
| CWE-352 | 9 | 11 | 9 | 11 |
| CWE-470 | 3 | 4 | 3 | 4 |
| CWE-501 | 3 | 4 | 3 | 4 |
| CWE-502 | 9 | 8 | 9 | 8 |
| CWE-601 | 9 | 8 | 9 | 8 |
| CWE-611 | 10 | 9 | 10 | 9 |
| CWE-78 | 8 | 7 | 8 | 7 |
| CWE-79 | 4 | 3 | 4 | 3 |
| CWE-798 | 7 | 0 | 7 | 0 |
| CWE-89 | 16 | 14 | 16 | 14 |
| CWE-918 | 6 | 6 | 6 | 6 |
| CWE-93 | 6 | 5 | 6 | 5 |

Vị trí A không báo (0): không có.
