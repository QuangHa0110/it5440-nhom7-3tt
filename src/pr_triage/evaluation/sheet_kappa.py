"""Kappa giữa hai người gán nhãn từ hai bảng tính xuất ra CSV hoặc TSV (proposal 7.4).

Mỗi file có cột mã ca (`Mã ca` hoặc `ma_ca`) và cột `Nhãn`; cột `Nhóm` là tùy chọn.
Chỉ đọc nhãn, không đọc nội dung cảnh báo. Ca còn trống ở một trong hai file không được tính.

Chạy: python -m pr_triage.evaluation.sheet_kappa a.csv b.csv [--out ca-bat-dong.txt]
"""

from __future__ import annotations

import argparse
import csv
import json
import sys
import unicodedata
from dataclasses import dataclass, field
from pathlib import Path

from pr_triage.evaluation.metrics import cohen_kappa

LABELS = ("thật", "sai", "không xác định")
KAPPA_MIN = 0.6
_ID_KEYS = ("mã ca", "ma_ca")
_LABEL_KEYS = ("nhãn", "nhan")
_GROUP_KEYS = ("nhóm", "nhom")


def _norm(s: str) -> str:
    return unicodedata.normalize("NFC", s).strip().lower()


@dataclass(frozen=True)
class SheetLabels:
    labels: dict[str, str]
    groups: dict[str, str] = field(default_factory=dict)
    blank: int = 0
    ids: frozenset[str] = frozenset()


def load_sheet(path: Path) -> SheetLabels:
    delimiter = "\t" if path.suffix.lower() == ".tsv" else ","
    with path.open(encoding="utf-8-sig", newline="") as f:
        rows = list(csv.reader(f, delimiter=delimiter))
    if not rows:
        raise ValueError(f"{path.name}: file rỗng")
    header = [_norm(h) for h in rows[0]]

    def col(keys: tuple[str, ...], required: bool) -> int | None:
        for k in keys:
            if k in header:
                return header.index(k)
        if required:
            raise ValueError(f"{path.name}: thiếu cột {keys[0]!r}")
        return None

    i_id, i_lab = col(_ID_KEYS, True), col(_LABEL_KEYS, True)
    i_grp = col(_GROUP_KEYS, False)
    assert i_id is not None and i_lab is not None

    labels: dict[str, str] = {}
    groups: dict[str, str] = {}
    ids: set[str] = set()
    blank = 0
    for r in rows[1:]:
        if not r or len(r) <= i_id or not r[i_id].strip():
            continue
        cid = r[i_id].strip()
        if cid in ids:
            raise ValueError(f"{path.name}: mã ca {cid} xuất hiện hai lần")
        ids.add(cid)
        lab = _norm(r[i_lab]) if len(r) > i_lab else ""
        if i_grp is not None and len(r) > i_grp:
            groups[cid] = _norm(r[i_grp])
        if not lab:
            blank += 1
            groups.setdefault(cid, "")
            continue
        if lab not in LABELS:
            raise ValueError(f"{path.name}: nhãn lạ {r[i_lab]!r} ở {cid}; chỉ nhận {LABELS}")
        labels[cid] = lab
    return SheetLabels(labels, groups, blank, frozenset(ids))


@dataclass(frozen=True)
class KappaReport:
    n: int
    kappa: float | None
    agreement: float | None
    confusion: dict[str, dict[str, int]]
    by_group: dict[str, dict[str, float | int | None]]
    disagreements: list[str]
    unlabeled_a: int
    unlabeled_b: int
    only_in_one: int
    passes: bool | None


def compare(a: SheetLabels, b: SheetLabels, kappa_min: float = KAPPA_MIN) -> KappaReport:
    common = sorted(set(a.labels) & set(b.labels))
    la = [a.labels[c] for c in common]
    lb = [b.labels[c] for c in common]
    confusion = {x: {y: 0 for y in LABELS} for x in LABELS}
    for x, y in zip(la, lb, strict=True):
        confusion[x][y] += 1
    k = cohen_kappa(la, lb) if common else None
    agreement = sum(x == y for x, y in zip(la, lb, strict=True)) / len(common) if common else None

    by_group: dict[str, dict[str, float | int | None]] = {}
    groups = {c: a.groups.get(c) or b.groups.get(c) or "" for c in common}
    for g in sorted(set(groups.values())):
        ids = [c for c in common if groups[c] == g]
        ga, gb = [a.labels[c] for c in ids], [b.labels[c] for c in ids]
        by_group[g or "(không nhóm)"] = {
            "n": len(ids),
            "kappa": cohen_kappa(ga, gb) if ids else None,
            "agreement": sum(x == y for x, y in zip(ga, gb, strict=True)) / len(ids)
            if ids
            else None,
        }

    return KappaReport(
        n=len(common),
        kappa=k,
        agreement=agreement,
        confusion=confusion,
        by_group=by_group,
        disagreements=[c for c in common if a.labels[c] != b.labels[c]],
        unlabeled_a=a.blank,
        unlabeled_b=b.blank,
        only_in_one=len(a.ids ^ b.ids),
        passes=None if k is None else k >= kappa_min,
    )


def render(r: KappaReport, kappa_min: float = KAPPA_MIN) -> str:
    out = [f"Số ca cả hai đã gán: {r.n}"]
    out.append(
        f"Chưa gán: người A {r.unlabeled_a}, người B {r.unlabeled_b}; "
        f"mã ca chỉ có ở một file: {r.only_in_one}"
    )
    if r.kappa is None:
        out.append("Chưa có ca nào cả hai cùng gán, không tính được kappa.")
        return "\n".join(out)
    out.append(
        f"Kappa Cohen: {r.kappa:.2f} (ngưỡng {kappa_min}); đồng thuận thô: {r.agreement:.1%}"
    )
    out.append(
        "Đạt ngưỡng."
        if r.passes
        else f"DƯỚI NGƯỠNG {kappa_min}: sửa tiêu chí rồi gán lại (proposal 7.4)."
    )
    out.append("")
    out.append("Bảng chéo (hàng: người A, cột: người B)")
    out.append("\t" + "\t".join(LABELS))
    for x in LABELS:
        out.append(x + "\t" + "\t".join(str(r.confusion[x][y]) for y in LABELS))
    out.append("")
    out.append("Theo nhóm")
    for g, v in r.by_group.items():
        kk = "—" if v["kappa"] is None else f"{v['kappa']:.2f}"
        out.append(f"  {g}: n={v['n']}, kappa={kk}")
    out.append("")
    out.append(f"Ca bất đồng cần phân xử: {len(r.disagreements)}")
    return "\n".join(out)


def main(argv: list[str] | None = None) -> int:
    sys.stdout.reconfigure(encoding="utf-8")  # type: ignore[union-attr]
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0] if __doc__ else None)
    ap.add_argument("sheet_a", type=Path)
    ap.add_argument("sheet_b", type=Path)
    ap.add_argument("--min", type=float, default=KAPPA_MIN, dest="kappa_min")
    ap.add_argument("--out", type=Path, help="ghi danh sách mã ca bất đồng (mỗi dòng một mã)")
    ap.add_argument("--json", action="store_true", help="in kết quả dạng JSON")
    args = ap.parse_args(argv)

    report = compare(load_sheet(args.sheet_a), load_sheet(args.sheet_b), args.kappa_min)
    if args.out:
        args.out.write_text("\n".join(report.disagreements) + "\n", encoding="utf-8")
    if args.json:
        d = report.__dict__ | {"kappa_min": args.kappa_min}
        print(json.dumps(d, ensure_ascii=False, indent=2))
    else:
        print(render(report, args.kappa_min))
    return 0 if report.passes in (None, True) else 1


if __name__ == "__main__":
    raise SystemExit(main())
