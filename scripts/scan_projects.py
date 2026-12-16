"""Quét lại một loạt project bằng Semgrep và xuất bảng chi tiết cảnh báo (TSV) để gán nhãn người.

Dùng đúng bộ chuyển đổi, chuẩn hóa và gộp trùng của pipeline (SemgrepAdapter, to_findings,
deduplicate), nên "cảnh báo" ở đây cùng nghĩa với cảnh báo sau gộp trùng ở các đợt trước.
Không gọi LLM: cột B, C, c_ghi_chu để trống. PR được dựng theo file có cảnh báo, như hai đợt trước.

Kết quả chứa đường dẫn và tên file nội bộ: ghi vào data/company/ (gitignore), không commit.

Ví dụ:
  python scripts/scan_projects.py --root <thư mục chứa các project> --mapping mapping-T.tsv \\
      --rules data/rules/semgrep-default.yml --out data/company/labeling/dot-T/chi-tiet-T.tsv \\
      --exclude T20 --exclude T25 --exclude T29
"""

from __future__ import annotations

import argparse
import csv
import sys
import time
from pathlib import Path

from pr_triage.context.symbols import SymbolIndex
from pr_triage.core.errors import ScanError
from pr_triage.normalize.ops import deduplicate, to_findings
from pr_triage.scan.semgrep import SemgrepAdapter

HEADER = [
    "ma",
    "pr",
    "luat",
    "muc_do",
    "cwe",
    "file",
    "dong_dau",
    "dong_cuoi",
    "B",
    "C",
    "c_ghi_chu",
]


def scan_one(code: str, project: Path, adapter: SemgrepAdapter) -> list[list[str]]:
    raws = adapter.scan(project)
    findings = deduplicate(to_findings(raws, project, SymbolIndex(project).enclosing_symbol))
    findings.sort(key=lambda f: (f.file, f.line_start, f.rule_ids))
    pr_of: dict[str, int] = {}
    rows: list[list[str]] = []
    for f in findings:
        pr = pr_of.setdefault(f.file, len(pr_of) + 1)
        rule = f.rule_ids[0].rsplit(".", 1)[-1]
        rows.append(
            [code, str(pr), rule, f.severity, f.cwe or "", f.file.replace("\\", "/"),
             str(f.line_start), str(f.line_end), "", "", ""]
        )  # fmt: skip
    return rows


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawTextHelpFormatter)
    ap.add_argument("--root", required=True, type=Path)
    ap.add_argument("--mapping", required=True, type=Path, help="TSV hai cột: ma, thu_muc")
    ap.add_argument("--rules", required=True, type=Path)
    ap.add_argument("--out", required=True, type=Path)
    ap.add_argument("--exclude", action="append", default=[])
    ap.add_argument("--timeout", type=int, default=1800, help="giây mỗi project")
    args = ap.parse_args()

    if not args.rules.is_file():
        raise SystemExit(f"thiếu file luật: {args.rules}")
    with args.mapping.open(encoding="utf-8", newline="") as f:
        mapping = [(r["ma"], r["thu_muc"]) for r in csv.DictReader(f, delimiter="\t")]
    adapter = SemgrepAdapter([str(args.rules)], timeout_s=args.timeout)

    all_rows: list[list[str]] = []
    status: list[tuple[str, int | str, float]] = []
    for code, folder in mapping:
        if code in args.exclude:
            continue
        project = args.root / folder
        t0 = time.time()
        try:
            rows = scan_one(code, project, adapter)
            status.append((code, len(rows), time.time() - t0))
            all_rows += rows
        except (ScanError, OSError, ValueError) as exc:
            # Một project lỗi (hết giờ, file không đọc được, mã hóa lạ) không làm mất cả đợt.
            status.append((code, f"LOI {type(exc).__name__}: {str(exc)[:80]}", time.time() - t0))
        print(f"{code}: {status[-1][1]} ({status[-1][2]:.0f}s)", flush=True)

    args.out.parent.mkdir(parents=True, exist_ok=True)
    with args.out.open("w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, delimiter="\t")
        w.writerow(HEADER)
        w.writerows(all_rows)
    errs = [s for s in status if isinstance(s[1], str)]
    print(f"xong: {len(all_rows)} canh bao, {len(errs)} project loi -> {args.out}")
    return 1 if errs else 0


if __name__ == "__main__":
    sys.exit(main())
