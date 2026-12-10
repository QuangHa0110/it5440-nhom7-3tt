# 2026-12-08 — Semgrep lỗi io_uring khi chạy nhiều lượt cùng lúc

**Gặp khi:** kiểm cách A trên bộ repo công ty Z (P20), 6 repo chạy song song trên máy chạy nhóm (16 lõi, 91 GB RAM).

**Triệu chứng:** vài lượt `pr-triage run` ra `status: failed`, lỗi `quét lỗi: semgrep lỗi (2): ` với stderr trống
(do `--quiet`). Chạy lại một mình thì qua.

**Nguyên nhân:** bỏ `--quiet` thì thấy `semgrep-core` (OCaml Eio) chết với `Unix_error: Cannot allocate memory
io_uring_queue_init`. Máy có `ulimit -l` 8192 KB; nhiều tiến trình cùng mở io_uring thì hết. Không liên quan tới thư mục
`~/.semgrep` dùng chung: tách `HOME` riêng vẫn lỗi 2/8 lượt.

**Cách xử lý:** đặt `EIO_BACKEND=posix` cho tiến trình Semgrep. 10 lượt song song đều qua. Chưa đổi mã của
`SemgrepAdapter`; nếu job Jenkins trung tâm quét nhiều PR song song trên máy có `ulimit -l` thấp thì cần đặt biến này trong
môi trường của job.
