"""Tạo dữ liệu gán nhãn người từ bảng chi tiết cảnh báo.

Đầu vào: TSV chi tiết cảnh báo (cột ma, pr, luat, muc_do, cwe, file, dong_dau, dong_cuoi, B, C, c_ghi_chu).
Đầu ra (ghi vào --out-dir, nằm trong data/company/, không commit):
  phieu.tsv      để đưa lên bảng tính cho người gán: không chứa nhãn B/C, file hay đường dẫn.
  dinh-vi.tsv    mã ca -> file, dòng (và thư mục nếu có --mapping). Chỉ để người gán tìm mã ở máy có
                 repo. Không đưa lên dịch vụ ngoài.
  khoa.tsv       mã ca -> nhãn B, nhãn C, ghi chú ngữ cảnh, trọng số mẫu. Chỉ dùng khi đối chiếu,
                 sau khi gán xong.

Thứ tự được xáo bằng seed cố định để người gán không đoán được nhóm B/C.
Mặc định lấy toàn bộ cảnh báo, 30 ca đầu là mẫu hiệu chỉnh (đợt R). Với đợt có nhiều cảnh báo hơn
khả năng gán nhãn, dùng --sample N: lấy mẫu phân tầng theo (luật, B có khác C hay không), giới hạn
--max-per-repo mỗi repo, và ghi trọng số = cỡ tầng / số ca được chọn của tầng vào khoa.tsv.

Ví dụ đợt T (mã ca bắt đầu bằng X, bỏ các repo trùng đợt R, đã có tiêu chí nên không hiệu chỉnh):
  python scripts/make_label_sheets.py --tsv <chi-tiet-T.tsv> --out-dir data/company/labeling/dot-T \\
      --prefix X --calibration 0 --sample 101 --max-per-repo 12 \\
      --exclude-repo T20 --exclude-repo T25 --exclude-repo T29 --mapping <mapping-T.tsv>
"""

from __future__ import annotations

import argparse
import csv
import random
from collections import Counter
from pathlib import Path

CALIBRATION = 30


def _norm(s: str) -> str:
    return s.strip().lower()


def stratified_sample(
    rows: list[dict[str, str]], n: int, max_per_repo: int
) -> tuple[list[dict[str, str]], dict[tuple[str, str], int], dict[tuple[str, str], int]]:
    """Lấy n dòng theo vòng tròn giữa các tầng, tầng nhỏ trước. Trả về (mẫu, cỡ tầng, số chọn)."""
    strata: dict[tuple[str, str], list[dict[str, str]]] = {}
    for r in rows:  # rows đã xáo bằng seed nên thứ tự trong tầng là ngẫu nhiên
        key = (r["luat"], "bat-dong" if _norm(r["B"]) != _norm(r["C"]) else "dong-thuan")
        strata.setdefault(key, []).append(r)
    sizes = {k: len(v) for k, v in strata.items()}
    order = sorted(strata, key=lambda k: (sizes[k], k))
    cursor = dict.fromkeys(order, 0)
    per_repo: Counter[str] = Counter()
    picked: list[dict[str, str]] = []
    chosen: Counter[tuple[str, str]] = Counter()
    progress = True
    while len(picked) < n and progress:
        progress = False
        for k in order:
            if len(picked) >= n:
                break
            items = strata[k]
            while cursor[k] < len(items):
                r = items[cursor[k]]
                cursor[k] += 1
                if per_repo[r["ma"]] < max_per_repo:
                    per_repo[r["ma"]] += 1
                    picked.append(r)
                    chosen[k] += 1
                    progress = True
                    break
    return picked, sizes, dict(chosen)


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawTextHelpFormatter)
    ap.add_argument("--tsv", required=True, type=Path)
    ap.add_argument("--out-dir", required=True, type=Path)
    ap.add_argument("--seed", type=int, default=20261215)
    ap.add_argument("--prefix", default="W", help="tiền tố mã ca (đợt R dùng W, đợt T nên dùng X)")
    ap.add_argument(
        "--calibration", type=int, default=CALIBRATION, help="số ca hiệu chỉnh đầu tiên"
    )
    ap.add_argument("--sample", type=int, default=0, help="0 = lấy tất cả")
    ap.add_argument("--max-per-repo", type=int, default=10**9)
    ap.add_argument("--exclude-repo", action="append", default=[], help="mã repo bỏ (lặp được)")
    ap.add_argument("--mapping", type=Path, help="TSV hai cột: ma, thu_muc (thêm vào dinh-vi.tsv)")
    args = ap.parse_args()

    with args.tsv.open(encoding="utf-8", newline="") as f:
        rows = list(csv.DictReader(f, delimiter="\t"))

    # Cảnh báo duy nhất theo (ma, pr, luat, file, dong_dau)
    seen: set[tuple[str, ...]] = set()
    for r in rows:
        key = (r["ma"], r["pr"], r["luat"], r["file"], r["dong_dau"])
        if key in seen:
            raise SystemExit(f"Trùng khóa: {key}")
        seen.add(key)

    excluded = set(args.exclude_repo)
    rows = [r for r in rows if r["ma"] not in excluded]
    random.Random(args.seed).shuffle(rows)

    weights: dict[int, float] = {}
    if args.sample and args.sample < len(rows):
        picked, sizes, chosen = stratified_sample(rows, args.sample, args.max_per_repo)
        for r in picked:
            k = (r["luat"], "bat-dong" if _norm(r["B"]) != _norm(r["C"]) else "dong-thuan")
            weights[id(r)] = sizes[k] / chosen[k]
        random.Random(args.seed + 1).shuffle(picked)
        rows = picked
    thu_muc: dict[str, str] = {}
    if args.mapping:
        with args.mapping.open(encoding="utf-8", newline="") as f:
            thu_muc = {r["ma"]: r["thu_muc"] for r in csv.DictReader(f, delimiter="\t")}

    args.out_dir.mkdir(parents=True, exist_ok=True)

    def write(name: str, header: list[str], lines: list[list[str]]) -> None:
        with (args.out_dir / name).open("w", encoding="utf-8", newline="") as f:
            w = csv.writer(f, delimiter="\t")
            w.writerow(header)
            w.writerows(lines)

    phieu, dinh_vi, khoa = [], [], []
    for i, r in enumerate(rows, start=1):
        wid = f"{args.prefix}{i:03d}"
        nhom = "hiệu chỉnh" if i <= args.calibration else "chính"
        phieu.append([wid, nhom, r["ma"], r["luat"], r["cwe"], r["muc_do"], "", ""])
        loc = [wid, r["ma"], r["file"], r["dong_dau"], r["dong_cuoi"]]
        dinh_vi.append(loc + ([thu_muc.get(r["ma"], "")] if thu_muc else []))
        w = weights.get(id(r), 1.0)
        khoa.append([wid, r["pr"], r["B"], r["C"], r["c_ghi_chu"], f"{w:.4f}"])

    write(
        "phieu.tsv",
        ["ma_ca", "nhom", "repo", "luat_semgrep", "cwe", "muc_do", "nhan", "ly_do"],
        phieu,
    )
    loc_header = ["ma_ca", "repo", "file", "dong_dau", "dong_cuoi"] + (
        ["thu_muc"] if thu_muc else []
    )
    write("dinh-vi.tsv", loc_header, dinh_vi)
    write("khoa.tsv", ["ma_ca", "pr", "B", "C", "c_ghi_chu", "trong_so"], khoa)
    print(
        f"{len(rows)} alerts, seed {args.seed}, {min(args.calibration, len(rows))} calibration, "
        f"{len(excluded)} repos excluded, sampled={bool(weights)} -> {args.out_dir}"
    )


if __name__ == "__main__":
    main()
