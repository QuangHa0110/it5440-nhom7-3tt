# Kết quả chấm theo đáp án thiết kế

Bộ mẫu: 6 repo, 24 PR, 136 vị trí gieo (73 lỗi thật). A báo 136/136 vị trí ở lượt đầu.

## Lượt `run1`

| Chỉ số | Giá trị |
|---|---|
| Số PR đã quét | 24 |
| Số PR có cảnh báo mới | 24 |
| Tổng số cảnh báo mới | 159 (khớp đáp án 159) |
| Lỗi thật / cảnh báo sai | 87 / 72 |
| Tỉ lệ cảnh báo sai nền | 45.3% (72/159, KTC 95% 37.7–53.0%) |
| Trạng thái lượt chạy | {'ok': 15, 'degraded': 9} |
| Thời gian mỗi lượt (trung vị / lâu nhất) | 51 s / 890 s |
| Token mỗi PR có cảnh báo (trung vị / lớn nhất) | 22,342 / 37,763 |
| Token mỗi cảnh báo (B và C cộng lại) | 3,429 |

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss | Vị trí lỗi thật bị mất hết cảnh báo | Lượt đọc tiết kiệm / lỗi mất | Lỗi gọi |
|---|---|---|---|---|---|---|
| B | 83 / 52 / 24 / 0 | 70.8% (51/72, KTC 95% 59.5–80.1%) | 1.1% (1/87, KTC 95% 0.2–6.2%) | 0.0% (0/73, KTC 95% 0.0–5.0%) | 51.0 | 19 |
| C | 83 / 45 / 31 / 0 | 62.5% (45/72, KTC 95% 51.0–72.8%) | 0.0% (0/87, KTC 95% 0.0–4.2%) | 0.0% (0/73, KTC 95% 0.0–5.0%) | không mất lỗi nào | 15 |

McNemar B so với C: chỉ B đúng 14, chỉ C đúng 11, p = 0.69.

Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, ngoại suy theo tỉ lệ cảnh báo sai nền khác (FP-removal và TP-loss của lượt này):

| Tỉ lệ nền | B | C |
|---|---|---|
| 22,2% — Idan và cộng sự [1] | 17.6 | không mất lỗi nào |
| 76% — Du và cộng sự, Tencent [6] | 195.1 | không mất lỗi nào |
| 88,4% — đánh giá mã nguồn mở của nhóm 2026-11-18 (99/112) | 469.3 | không mất lỗi nào |
| 92% — Sifting the Noise [5], OWASP Benchmark | 708.7 | không mất lỗi nào |

Cảnh báo có ít nhất một nhận định lỗi (không có nhãn của mô hình, cảnh báo vẫn hiện): 19, trong đó 10 lỗi thật. Theo luật: httpservlet-path-traversal 4, httpurlconnection-http-request 3, insecure-trust-manager 2, tainted-cmd-from-http-request 1, tainted-file-path 8, weak-ssl-context 1.

Chỉ tính 140 cảnh báo cả B và C đều có câu trả lời của mô hình (77 lỗi thật):

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss |
|---|---|---|---|
| B | 83 / 52 / 5 / 0 | 81.0% (51/63, KTC 95% 69.6–88.8%) | 1.3% (1/77, KTC 95% 0.2–7.0%) |
| C | 80 / 44 / 16 / 0 | 69.8% (44/63, KTC 95% 57.6–79.8%) | 0.0% (0/77, KTC 95% 0.0–4.8%) |

McNemar trên tập này: chỉ B đúng 14, chỉ C đúng 7, p = 0.189.

## Lượt `run2`

| Chỉ số | Giá trị |
|---|---|
| Số PR đã quét | 24 |
| Số PR có cảnh báo mới | 24 |
| Tổng số cảnh báo mới | 159 (khớp đáp án 159) |
| Lỗi thật / cảnh báo sai | 87 / 72 |
| Tỉ lệ cảnh báo sai nền | 45.3% (72/159, KTC 95% 37.7–53.0%) |
| Trạng thái lượt chạy | {'ok': 14, 'degraded': 10} |
| Thời gian mỗi lượt (trung vị / lâu nhất) | 43 s / 88 s |
| Token mỗi PR có cảnh báo (trung vị / lớn nhất) | 24,054 / 35,117 |
| Token mỗi cảnh báo (B và C cộng lại) | 3,467 |

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss | Vị trí lỗi thật bị mất hết cảnh báo | Lượt đọc tiết kiệm / lỗi mất | Lỗi gọi |
|---|---|---|---|---|---|---|
| B | 81 / 54 / 24 / 0 | 73.6% (53/72, KTC 95% 62.4–82.4%) | 1.1% (1/87, KTC 95% 0.2–6.2%) | 0.0% (0/73, KTC 95% 0.0–5.0%) | 53.0 | 19 |
| C | 78 / 49 / 31 / 1 | 68.1% (49/72, KTC 95% 56.6–77.7%) | 0.0% (0/87, KTC 95% 0.0–4.2%) | 0.0% (0/73, KTC 95% 0.0–5.0%) | không mất lỗi nào | 16 |

McNemar B so với C: chỉ B đúng 15, chỉ C đúng 11, p = 0.557.

Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, ngoại suy theo tỉ lệ cảnh báo sai nền khác (FP-removal và TP-loss của lượt này):

| Tỉ lệ nền | B | C |
|---|---|---|
| 22,2% — Idan và cộng sự [1] | 18.3 | không mất lỗi nào |
| 76% — Du và cộng sự, Tencent [6] | 202.8 | không mất lỗi nào |
| 88,4% — đánh giá mã nguồn mở của nhóm 2026-11-18 (99/112) | 487.7 | không mất lỗi nào |
| 92% — Sifting the Noise [5], OWASP Benchmark | 736.5 | không mất lỗi nào |

Cảnh báo có ít nhất một nhận định lỗi (không có nhãn của mô hình, cảnh báo vẫn hiện): 20, trong đó 10 lỗi thật. Theo luật: httpservlet-path-traversal 4, httpurlconnection-http-request 3, insecure-trust-manager 2, tainted-cmd-from-http-request 1, tainted-file-path 8, use-of-sha1 1, weak-ssl-context 1.

Chỉ tính 139 cảnh báo cả B và C đều có câu trả lời của mô hình (77 lỗi thật):

| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss |
|---|---|---|---|
| B | 81 / 53 / 5 / 0 | 83.9% (52/62, KTC 95% 72.8–91.0%) | 1.3% (1/77, KTC 95% 0.2–7.0%) |
| C | 76 / 48 / 15 / 0 | 77.4% (48/62, KTC 95% 65.6–86.0%) | 0.0% (0/77, KTC 95% 0.0–4.8%) |

McNemar trên tập này: chỉ B đúng 14, chỉ C đúng 8, p = 0.286.

## Độ ổn định giữa hai lượt

Cảnh báo có ở cả hai lượt: 159.

| Cách | Đổi nhãn bất kỳ | Đổi quyết định thu gọn |
|---|---|---|
| B | 3.1% (5/159, KTC 95% 1.4–7.1%) | 2.5% (4/159, KTC 95% 1.0–6.3%) |
| C | 7.5% (12/159, KTC 95% 4.4–12.7%) | 5.0% (8/159, KTC 95% 2.6–9.6%) |

## Theo CWE (lượt đầu)

| CWE | Gieo thật | Gieo sai | A báo thật | A báo sai |
|---|---|---|---|---|
| CWE-1004 | 2 | 3 | 2 | 3 |
| CWE-183 | 2 | 2 | 2 | 2 |
| CWE-22 | 3 | 3 | 3 | 3 |
| CWE-23 | 2 | 2 | 2 | 2 |
| CWE-276 | 1 | 1 | 1 | 1 |
| CWE-295 | 5 | 0 | 5 | 0 |
| CWE-319 | 4 | 4 | 4 | 4 |
| CWE-326 | 2 | 4 | 2 | 4 |
| CWE-327 | 1 | 0 | 1 | 0 |
| CWE-328 | 5 | 5 | 5 | 5 |
| CWE-330 | 5 | 5 | 5 | 5 |
| CWE-352 | 3 | 5 | 3 | 5 |
| CWE-470 | 1 | 2 | 1 | 2 |
| CWE-501 | 1 | 2 | 1 | 2 |
| CWE-502 | 4 | 3 | 4 | 3 |
| CWE-601 | 4 | 3 | 4 | 3 |
| CWE-611 | 4 | 3 | 4 | 3 |
| CWE-78 | 3 | 2 | 3 | 2 |
| CWE-79 | 2 | 1 | 2 | 1 |
| CWE-798 | 3 | 0 | 3 | 0 |
| CWE-89 | 10 | 8 | 10 | 8 |
| CWE-918 | 3 | 3 | 3 | 3 |
| CWE-93 | 3 | 2 | 3 | 2 |

Vị trí A không báo (0): không có.
