# paper

Khung LaTeX cho hai sản phẩm báo cáo của đề tài 3TT, theo [hướng dẫn tiểu luận](../../docs/project/huong-dan-tieu-luan.md) (mục III.1 và III.2):

| Sản phẩm | Điểm vào | Ghi chú |
|---|---|---|
| Báo cáo đầy đủ | `main.tex` | Quy cách của môn: Times New Roman 13pt, giãn 1.5, lề 3.5/3/2.5/2.5 cm, số trang giữa cuối trang |
| Báo cáo tóm tắt (dạng bài báo, hướng arXiv) | `short/main-short.tex` | Tiếng Anh, hai cột (`IEEEtran`), biên dịch bằng pdfLaTeX như arXiv: `cd short; latexmk -pdf main-short.tex`. Dùng chung `references.bib` |

## Biên dịch

Cần XeLaTeX (MiKTeX, TeX Live hoặc Overleaf, chọn compiler XeLaTeX).

```powershell
latexmk -xelatex main.tex
```

Dọn file sinh ra: `latexmk -C`. Phông dùng Times New Roman nếu máy có, không thì TeX Gyre Termes.

## Cấu trúc

```
main.tex            phần khai báo gói, định dạng, thứ tự các phần
front/              bìa, cam kết trung thực, danh mục từ viết tắt
chapters/           7 chương và phụ lục, mỗi chương một file
short/              báo cáo tóm tắt
figures/            hình vẽ (đặt file tại đây, chèn bằng \includegraphics)
references.bib      tài liệu tham khảo, kiểu IEEE
```

Mỗi chỗ cần viết hoặc bổ sung được đánh dấu bằng `\TODO{...}` (chữ đỏ). Tìm toàn bộ: `grep -rn "TODO" chapters front short`. Trước khi nộp không được còn dấu nào.
Trong mỗi chương, dòng chú thích `% Nguồn:` chỉ mục tương ứng của proposal để lấy ý.

## Quy tắc khi viết

- Repo PUBLIC: không ghi tên công ty Z, tên dự án nội bộ, đoạn mã của Z, kết quả quét thô. Công ty gọi là "công ty Z".
- Số liệu thực nghiệm chỉ lấy từ `reports/results/` (ẩn danh, đã được công ty duyệt), sinh bằng script trong `src/pr_triage/evaluation/`, không gõ tay. Số liệu chưa duyệt (ví dụ trong `slides/`) không đưa vào.
- Mọi trích dẫn phải đối chiếu bản gốc. Mục trong `references.bib` ghi theo proposal, cần kiểm tra lại tác giả, trang, năm. Chỉ giữ mục có trích dẫn trong bài.
- Bảng đặt tên phía trên, hình đặt tên phía dưới, đánh số theo chương. Công thức dùng môi trường `equation`.
- Từ nước ngoài phải Việt hóa trừ thuật ngữ chưa có từ tương đương.

## Việc cần hỏi hoặc chốt

- Hướng dẫn ghi cỡ chữ tiêu đề mục là 24, nhiều khả năng là 14. Khung đang dùng 14; muốn đổi sửa `\titleformat{\section}` trong `main.tex`.
- Trang bìa "theo mẫu": chưa có mẫu của thầy, bìa trong `front/cover.tex` bám theo trang bìa của hướng dẫn. Thay nếu có mẫu.
- Tên giảng viên, danh sách thành viên, người viết từng chương (điền vào bìa và phân công).
- Báo cáo viết tiếng Việt hay tiếng Anh (hướng dẫn cho phép cả hai).
