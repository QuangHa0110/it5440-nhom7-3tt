# P20. Số liệu A, B, C trên bộ repo Java của công ty Z — phần của sonnh

- **Status:** done
- **Người làm:** sonnh
- **Đóng:** khoảng trống "nhãn tham chiếu do AI gán" và "số liệu mỏng" trong nhận xét của giảng viên ngày 07/12/2026
- **Quyết định cho phép:** đề nghị trong nhóm ngày 07/12/2026 (mỗi người dùng vài repo Java của công ty Z, mỗi repo 3–5 PR, chạy lấy số liệu)
- **Nhánh:** `sonnh/eval/so-lieu`
- **Bắt đầu / Kết thúc:** 2026-12-08 / 2026-12-08 (bổ sung thêm 6 repo ngày 2026-12-10)
- **Kết quả (cập nhật 2026-12-10, tổng 12 repo / 48 PR):** `make check` qua. T2: `PR_TRIAGE_LLM_MAX_TOKENS` có test, mặc định 1500. T3: `pr_triage.evaluation.company_z` (`build`, `check`, `score`) có test. T4: 12 repo (6 repo đợt đầu + 6 repo bổ sung), 48 PR, 306 vị trí (163 lỗi thật, 143 cảnh báo sai), A báo 306/306 vị trí, 369 cảnh báo, 0 không khớp. T5: tag công khai `company-z-freeze-1-public` (`cda9579`); mã nguồn công ty Z lưu cục bộ tại `data/company/repos/` (trong `.gitignore`), không giữ trên nhánh công khai. T6: 48/48 PR có kết quả ở cả hai lượt, không lượt nào `failed`. T7: hồ sơ `docs/test-records/2026-12-08/`, số liệu tổng hợp ở `reports/results/company-z-2026-12-08/`. Kết quả chung 12 repo: FP-removal **B 79,0% và 79,6%**, **C 61,7% và 65,9%** (B cao hơn C có ý nghĩa thống kê với `p = 0,000121` và `p = 5,06e-05`); TP-loss B **1,0%** (2/202 ở cả hai lượt), C **0,0%** (0/202) ở lượt 1 và **1,0%** (2/202) ở lượt 2. **0/163** vị trí lỗi thật mất hết cảnh báo.
- **Khác kế hoạch ở đâu:** WAF của Cloudflare trước cổng LLM chặn lời gọi khi mã có mẫu tấn công. 19–20 cảnh báo mỗi
lượt có nhận định không có câu trả lời của mô hình. Báo cáo tính thêm chỉ số trên tập cả B và C đều có câu trả lời.
Semgrep lỗi `io_uring` khi chạy song song, xử lý bằng `EIO_BACKEND=posix`. Sau khi khóa chỉ sửa công cụ chấm (gộp
lần chạy lại, tách cảnh báo có nhận định lỗi, ngoại suy theo tỉ lệ nền, đếm theo vị trí), không sửa mã hay đáp án.
- **Ghi chú (2026-12-08):** trước khi push, lịch sử nhánh được dựng lại để bỏ tên cổng LLM nội bộ khỏi hai dòng
tài liệu và dùng email tác giả cá nhân. Tag cục bộ `company-z-freeze-1` (`256c09c`) giữ nguyên, không push. Tag công
khai `company-z-freeze-1-public` (`cda9579`) khóa cấu hình công cụ và hồ sơ.
- **Ghi chú (2026-12-10):** mã nguồn 6 repo của công ty Z được chuyển sang `data/company/repos/` (nằm trong `.gitignore`) và gỡ khỏi `demo/` để tuân thủ quy ước không commit mã công ty Z lên repo công khai; đồng thời bổ sung thêm 6 repo Java của công ty Z (nâng tổng quy mô lên 12 repo, 48 PR, 306 vị trí, 369 cảnh báo) và chạy đủ 2 lượt A, B, C trên cùng cấu hình, cập nhật số liệu tổng hợp tại `reports/results/company-z-2026-12-08/`.
- **Ghi ở:** [kết quả](../../test-records/2026-12-08/results/ket-qua-cong-ty-z.md),
[devlog WAF](../../devlog/2026-12-08-waf-cong-llm-chan-ma-co-mau-tan-cong.md),
[devlog Semgrep](../../devlog/2026-12-08-semgrep-io-uring-khi-chay-song-song.md)

---

## Bối cảnh

Nhận xét ngày 07/12/2026 chỉ ra hai điểm kéo điểm xuống liên quan tới số liệu: kết quả chính trên mã nguồn mở dựa
trên nhãn do AI gán, và tập cảnh báo còn nhỏ so với cỡ mẫu cần cho ngưỡng TP-loss ≤ 10% (cần ít nhất 35 lỗi thật).
Nhóm đề nghị mỗi người dùng vài repo Java của công ty Z, mỗi repo 3–5 PR, rồi chạy A, B, C.

Bộ repo công ty Z có một lợi thế mà mã nguồn mở không có: đáp án được xác nhận trước khi chạy B và C,
giống cách OWASP BenchmarkJava gắn đáp án cho từng test case. Như vậy có số liệu FP-removal và TP-loss không cần
nhãn AI, và chủ động được số lỗi thật để đủ cỡ mẫu.

Máy chạy không có khóa cổng LLM nhóm, nên B và C chạy bằng mô hình suy luận qua cổng LLM tương thích OpenAI như P17.

## Nguyên tắc

- Đáp án gồm: vị trí (file, chuỗi neo trên dòng bị báo), CWE, thật/sai, lý do một câu. Tiêu chí: **thật** khi dữ liệu
kẻ tấn công kiểm soát được (hoặc bí mật thật) tới được thao tác bị báo trên đường chạy thật và hậu quả của CWE xảy ra
được; **sai** khi không xảy ra được (hằng số, đã kiểm tra theo danh sách cho phép, ép kiểu số, dùng không mang tính
bảo mật, chỉ có trong mã test).
- Mã và chú thích trong repo được quét không chứa gợi ý về đáp án. Đáp án nằm ngoài repo được quét.
- Đáp án và mã được khóa bằng commit và tag trước khi chạy B, C. Sau khi chạy không sửa đáp án; ca nào thấy sai thì
ghi ở mục đính chính, giữ cả hai số.
- Cảnh báo của A ngoài phạm vi đáp án được rà soát xử lý trước khi khóa, không gán nhãn hậu kiểm.

## Ngoài phạm vi

- Gán nhãn người cho dữ liệu công ty hay mã nguồn mở.
- Đổi prompt, bán kính, cách hiển thị so với P17.
- Hành vi của lập trình viên (sửa, trả lời fp/tp): các PR này không có dữ liệu sửa lỗi và phản hồi của người phát triển, mục này ghi "không áp dụng".

---

## Task


| #   | Task                                                                                                    | Xong khi                                                                                                                                            | Phụ thuộc |
| --- | ------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- | --------- |
| T1  | Kế hoạch này                                                                                            | File nằm ở `docs/plans/`                                                                                                                            | —         |
| T2  | Biến môi trường `PR_TRIAGE_LLM_MAX_TOKENS` cho trần token đầu ra (P17 có 23/112 nhãn bị cắt cụt ở 1500) | Có test; mặc định giữ 1500                                                                                                                          | T1        |
| T3  | Công cụ dựng repo và chấm theo đáp án: `pr_triage.evaluation.company_z` (`build`, `score`)              | Có test; `build` dựng main và mỗi PR một nhánh, báo lỗi khi chuỗi neo không có hoặc trùng                                                           | T1        |
| T4  | Bộ mã 6 repo × 4 PR và đáp án trong `data/company/repos/` (không commit công khai)                        | Lượt A trên 24 PR: mọi cảnh báo mới khớp một vị trí trong đáp án; tổng ≥ 100 cảnh báo, ≥ 35 lỗi thật                                                | T3        |
| T5  | Khóa mã và đáp án                                                                                       | Commit và tag cục bộ `company-z-freeze-1` trước lượt B, C đầu tiên                                                                                      | T4        |
| T6  | Chạy A, B, C hai lượt trên 24 PR                                                                        | Mọi PR có `triage-result.json` ở cả hai lượt, không lượt nào `failed`                                                                               | T5        |
| T7  | Chấm, hồ sơ test, báo cáo theo mẫu của nhóm                                                             | `docs/test-records/2026-12-08/` có kết quả theo mẫu 6 mục của nhóm, FP-removal, TP-loss, Wilson, McNemar, độ ổn định giữa hai lượt, chi phí đo thật | T6        |
| T8  | Đóng kế hoạch                                                                                           | File chuyển sang `done/` bằng `git mv`, có mục Kết quả                                                                                              | T7        |


## Cổng

```bash
make check
uv run python -m pr_triage.evaluation.company_z build --corpus data/company/repos --out data/raw/company-z
```

## Rủi ro

- Mô hình khớp mã với mẫu đã biết và đoán theo khuôn: giảm bằng cách chọn nhiều repo/lĩnh vực, nhiều kiểu luồng dữ liệu, không gắn chú thích gợi ý đáp án trong bản dựng đem quét. Ghi trong phần giới hạn.
- Đáp án được xác nhận theo tiêu chí ghi ở trên, mỗi vị trí có lý do để người khác kiểm lại.
Báo cáo gọi đúng tên là "đáp án của công ty Z".
