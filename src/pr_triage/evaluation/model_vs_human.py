"""Đối chiếu nhãn người với nhãn giữ/loại/chưa rõ của B và C (proposal 7.6, 7.7, 7.9).

Đầu vào là ba file TSV cục bộ của đợt gán nhãn:
  nhan-cuoi.tsv  ma_ca, nhan_cuoi (Thật / Sai / Không xác định): đáp án sau phân xử
  khoa.tsv       ma_ca, B, C (giữ / loại / chưa rõ); tùy chọn trong_so (trọng số mẫu phân tầng)
  phieu.tsv      ma_ca, repo (để bootstrap theo cụm repo)

Quy ước: cảnh báo "hiển thị" là giữ hoặc chưa rõ (chỉ "loại" bị thu gọn). Ca người gán
"Không xác định" không vào mẫu số của các tỉ lệ theo nhãn người nhưng được đếm riêng.
Đầu ra chỉ là số liệu tổng hợp; số liệu của Z vẫn phải được Z duyệt trước khi đưa vào báo cáo.

Mẫu phân tầng (ví dụ đợt T) lệch khỏi tổng thể, nên ngoài tỉ lệ thô còn có ước tính theo trọng số
`trong_so` (số cảnh báo của tổng thể mà ca đó đại diện), kèm khoảng bootstrap theo cụm repo. Đợt lấy
đủ toàn bộ (đợt R) không có cột này, mỗi ca tính trọng số 1.

Chạy: python -m pr_triage.evaluation.model_vs_human --dir data/company/labeling/dot-R-99
Gộp nhiều đợt: lặp --dir (mã ca và mã repo không được trùng giữa các đợt).
"""

from __future__ import annotations

import argparse
import csv
import json
import math
import sys
import unicodedata
from collections.abc import Callable, Sequence
from dataclasses import dataclass
from pathlib import Path
from typing import Any

from pr_triage.evaluation.metrics import (
    Proportion,
    bootstrap_by_group,
    mcnemar_exact,
    reads_saved_per_tp_lost,
    wilson,
)

HUMAN = ("thật", "sai", "không xác định")
MODEL = ("giữ", "loại", "chưa rõ")
BASE_RATES = (0.22, 0.76, 0.92)  # mốc từ các nghiên cứu trước (proposal mục 2)
MIN_FP_REMOVED = 0.5  # proposal 7.9
MAX_TP_LOST = 0.10


def _n(s: str) -> str:
    return unicodedata.normalize("NFC", s).strip().lower()


@dataclass(frozen=True)
class Case:
    id: str
    repo: str
    human: str
    b: str
    c: str
    w: float = 1.0

    def model(self, method: str) -> str:
        return {"A": "giữ", "B": self.b, "C": self.c}[method]


def _read(path: Path) -> dict[str, dict[str, str]]:
    rows: dict[str, dict[str, str]] = {}
    with path.open(encoding="utf-8-sig", newline="") as f:
        for r in csv.DictReader(f, delimiter="\t"):
            if r["ma_ca"] in rows:
                raise ValueError(f"mã ca trùng trong {path.name}: {r['ma_ca']}")
            rows[r["ma_ca"]] = r
    return rows


def load_cases(final: Path, khoa: Path, phieu: Path) -> list[Case]:
    fin, kh, ph = _read(final), _read(khoa), _read(phieu)
    if set(fin) != set(kh) or set(fin) != set(ph):
        raise ValueError("ba file không cùng tập mã ca")
    cases = []
    for cid in sorted(fin):
        human, b, c = _n(fin[cid]["nhan_cuoi"]), _n(kh[cid]["B"]), _n(kh[cid]["C"])
        if human not in HUMAN or b not in MODEL or c not in MODEL:
            raise ValueError(f"nhãn lạ ở {cid}: {human!r}, {b!r}, {c!r}")
        w = float(kh[cid].get("trong_so") or 1.0)
        if not math.isfinite(w) or w <= 0:
            raise ValueError(f"trọng số không dương ở {cid}")
        cases.append(Case(cid, ph[cid]["repo"], human, b, c, w))
    return cases


Pred = Callable[[Case, str], bool]


def _prop(cases: Sequence[Case], method: str, num: Pred, den: Pred) -> Proportion:
    d = [c for c in cases if den(c, method)]
    return wilson(sum(1 for c in d if num(c, method)), len(d))


def _is_true(c: Case, _m: str) -> bool:
    return c.human == "thật"


def _is_false(c: Case, _m: str) -> bool:
    return c.human == "sai"


def _removed(c: Case, m: str) -> bool:
    return c.model(m) == "loại"


def _shown(c: Case, m: str) -> bool:
    return c.model(m) != "loại"


def _kept(c: Case, m: str) -> bool:
    return c.model(m) == "giữ"


def _correct(c: Case, m: str) -> bool:
    """Quyết định đúng: loại cảnh báo sai, hoặc không loại lỗi thật."""
    return _removed(c, m) if c.human == "sai" else _shown(c, m)


def _fp_removed_rate(items: Sequence[Case], m: str) -> float | None:
    fp = [c for c in items if c.human == "sai"]
    return sum(_removed(c, m) for c in fp) / len(fp) if fp else None


def _tp_lost_rate(items: Sequence[Case], m: str) -> float | None:
    tp = [c for c in items if c.human == "thật"]
    return sum(_removed(c, m) for c in tp) / len(tp) if tp else None


def _wratio(
    items: Sequence[Case], num: Callable[[Case], bool], den: Callable[[Case], bool]
) -> float | None:
    d = sum(c.w for c in items if den(c))
    return sum(c.w for c in items if den(c) and num(c)) / d if d else None


def _weighted_stats(items: Sequence[Case], m: str) -> dict[str, float | None]:
    fp_removed = _wratio(items, lambda c: _removed(c, m), lambda c: c.human == "sai")
    tp_lost = _wratio(items, lambda c: _removed(c, m), lambda c: c.human == "thật")
    base = _wratio(items, lambda c: c.human == "sai", lambda c: c.human in ("thật", "sai"))
    saved = None
    if base is not None and fp_removed is not None and tp_lost is not None:
        saved = reads_saved_per_tp_lost(base, fp_removed, tp_lost)
    return {
        "ty_le_nen_sai": base,
        "loai_canh_bao_sai": fp_removed,
        "loai_nham_loi_that": tp_lost,
        "precision_hien_thi": _wratio(
            items,
            lambda c: c.human == "thật",
            lambda c: _shown(c, m) and c.human != "không xác định",
        ),
        "chua_ro": _wratio(items, lambda c: c.model(m) == "chưa rõ", lambda c: True),
        "luot_doc_tiet_kiem": saved,
    }


def _stat_ci(labeled: Sequence[Case], m: str, key: str, rounds: int) -> tuple[float, float] | None:
    def stat(items: Sequence[Case]) -> float | None:
        return _weighted_stats(items, m)[key]

    return bootstrap_by_group(labeled, lambda c: c.repo, stat, rounds)


def evaluate_weighted(cases: Sequence[Case], rounds: int = 1000) -> dict[str, Any]:
    """Ước tính theo trọng số mẫu, khoảng 95% bootstrap theo cụm repo (giữ trọng số)."""
    labeled = [c for c in cases if c.human in ("thật", "sai")]
    out: dict[str, Any] = {"tong_trong_so": sum(c.w for c in labeled)}
    for m in ("A", "B", "C"):
        point = _weighted_stats(labeled, m)
        out[m] = {k: {"value": v, "ci": _stat_ci(labeled, m, k, rounds)} for k, v in point.items()}
    diff = bootstrap_by_group(labeled, lambda c: c.repo, _correct_diff, rounds)
    out["B_tru_C_ty_le_quyet_dinh_dung"] = {"value": _correct_diff(labeled), "ci": diff}
    return out


def _correct_diff(items: Sequence[Case]) -> float | None:
    b = _wratio(items, lambda c: _correct(c, "B"), lambda c: True)
    c_ = _wratio(items, lambda c: _correct(c, "C"), lambda c: True)
    return None if b is None or c_ is None else b - c_


def _p(x: Proportion) -> dict[str, float | int | None]:
    return {"k": x.k, "n": x.n, "value": x.value, "low": x.low, "high": x.high}


def evaluate_method(cases: Sequence[Case], m: str, rounds: int = 1000) -> dict[str, Any]:
    labeled = [c for c in cases if c.human in ("thật", "sai")]
    fp_removed = _prop(labeled, m, lambda c, m: _removed(c, m), _is_false)
    tp_lost = _prop(labeled, m, lambda c, m: _removed(c, m), _is_true)
    base = sum(c.human == "sai" for c in labeled) / len(labeled) if labeled else 0.0
    fpr, tpl = fp_removed.value or 0.0, tp_lost.value or 0.0
    saved = {
        f"nen_{round(r * 100)}": reads_saved_per_tp_lost(r, fpr, tpl) for r in (base, *BASE_RATES)
    } | {"nen_quan_sat": reads_saved_per_tp_lost(base, fpr, tpl)}
    matrix = {h: {x: sum(c.human == h and c.model(m) == x for c in cases) for x in MODEL}
              for h in HUMAN}  # fmt: skip

    def ci(f: Callable[[Sequence[Case], str], float | None]) -> tuple[float, float] | None:
        return bootstrap_by_group(
            labeled, lambda c: c.repo, lambda items: f(items, m), rounds=rounds
        )

    return {
        "ma_tran": matrix,
        "ty_le_loai_canh_bao_sai": _p(fp_removed),
        "ty_le_loai_nham_loi_that": _p(tp_lost),
        "precision_giu": _p(_prop(labeled, m, lambda c, m: _is_true(c, m), _kept)),
        "precision_hien_thi": _p(_prop(labeled, m, lambda c, m: _is_true(c, m), _shown)),
        "recall_giu": _p(_prop(labeled, m, lambda c, m: _kept(c, m), _is_true)),
        "ty_le_chua_ro": _p(wilson(sum(c.model(m) == "chưa rõ" for c in cases), len(cases))),
        "bootstrap_cum_repo": {
            "loai_canh_bao_sai": ci(_fp_removed_rate),
            "loai_nham_loi_that": ci(_tp_lost_rate),
        },
        "luot_doc_tiet_kiem_moi_loi_that_mat": saved,
        "ty_le_nen_sai": base,
        "dat_tieu_chi_7_9": {
            "loai_it_nhat_50pt_canh_bao_sai": fpr >= MIN_FP_REMOVED,
            "loai_nham_khong_qua_10pt": None if tp_lost.value is None else tpl <= MAX_TP_LOST,
        },
    }


def evaluate(cases: Sequence[Case], rounds: int = 1000) -> dict[str, Any]:
    labeled = [c for c in cases if c.human in ("thật", "sai")]
    only_b = sum(_correct(c, "B") and not _correct(c, "C") for c in labeled)
    only_c = sum(_correct(c, "C") and not _correct(c, "B") for c in labeled)
    return {
        "n_ca": len(cases),
        "n_co_nhan_that_hoac_sai": len(labeled),
        "n_khong_xac_dinh": len(cases) - len(labeled),
        "n_repo": len({c.repo for c in cases}),
        "A": evaluate_method(cases, "A", rounds),
        "B": evaluate_method(cases, "B", rounds),
        "C": evaluate_method(cases, "C", rounds),
        "B_vs_C_mcnemar_dung_sai": {
            "chi_B_dung": only_b,
            "chi_C_dung": only_c,
            "p": mcnemar_exact(only_b, only_c),
            "khong_trong_so": _has_weights(cases),
        },
        "theo_trong_so": evaluate_weighted(cases, rounds) if _has_weights(cases) else None,
    }


def _has_weights(cases: Sequence[Case]) -> bool:
    return any(c.w != 1.0 for c in cases)


def _pct(x: dict[str, float | int | None]) -> str:
    if x["value"] is None:
        return "—"
    return f"{x['k']}/{x['n']} = {x['value']:.1%} [{x['low']:.1%}; {x['high']:.1%}]"


def render(r: dict[str, object]) -> str:
    out = [
        f"{r['n_ca']} ca ({r['n_repo']} repo); thật/sai: {r['n_co_nhan_that_hoac_sai']}, "
        f"không xác định: {r['n_khong_xac_dinh']}"
    ]
    for m in ("A", "B", "C"):
        d: dict = r[m]  # type: ignore[type-arg,assignment]
        out += ["", f"== Cách {m} =="]
        out.append("Loại cảnh báo sai:   " + _pct(d["ty_le_loai_canh_bao_sai"]))
        out.append("Loại nhầm lỗi thật:  " + _pct(d["ty_le_loai_nham_loi_that"]))
        out.append("Precision (giữ):     " + _pct(d["precision_giu"]))
        out.append("Precision (hiển thị):" + " " + _pct(d["precision_hien_thi"]))
        out.append("Recall (giữ):        " + _pct(d["recall_giu"]))
        out.append("Chưa rõ:             " + _pct(d["ty_le_chua_ro"]))
        bs = d["bootstrap_cum_repo"]
        for k, label in (("loai_canh_bao_sai", "loại sai"), ("loai_nham_loi_that", "loại nhầm")):
            v = bs[k]
            out.append(
                f"Bootstrap cụm repo, {label}: "
                + ("—" if v is None else f"[{v[0]:.1%}; {v[1]:.1%}]")
            )
        s = d["luot_doc_tiet_kiem_moi_loi_that_mat"]
        out.append(
            "Lượt đọc tiết kiệm/lỗi thật mất (nền quan sát): "
            + (
                "không xác định (không mất lỗi thật)"
                if s["nen_quan_sat"] is None
                else f"{s['nen_quan_sat']:.2f}"
            )  # fmt: skip
        )
        t = d["dat_tieu_chi_7_9"]
        out.append(
            "Tiêu chí 7.9: loại ≥50% cảnh báo sai: "
            + ("đạt" if t["loai_it_nhat_50pt_canh_bao_sai"] else "chưa đạt")
            + "; loại nhầm ≤10%: "
            + (
                "không xác định (không có ca thật)"
                if t["loai_nham_khong_qua_10pt"] is None
                else "đạt"
                if t["loai_nham_khong_qua_10pt"]
                else "chưa đạt"
            )
        )
        mx = d["ma_tran"]
        out.append("Nhãn người (hàng) × nhãn mô hình (cột giữ/loại/chưa rõ):")
        for h in HUMAN:
            out.append(f"  {h}: " + " / ".join(str(mx[h][x]) for x in MODEL))
    mc = r["B_vs_C_mcnemar_dung_sai"]
    out += ["", f"McNemar B so với C (đúng/sai): chỉ B đúng {mc['chi_B_dung']}, "  # type: ignore[index]
            f"chỉ C đúng {mc['chi_C_dung']}, p = {mc['p']:.4f}"]  # type: ignore[index]  # fmt: skip
    if mc["khong_trong_so"]:  # type: ignore[index]
        out.append("  (không dùng trọng số; mẫu lấy dư ca B khác C nên không diễn giải cho cả đợt)")
    w = r.get("theo_trong_so")
    if w:
        out += ["", f"== Ước tính theo trọng số mẫu (tổng thể ≈ {w['tong_trong_so']:.0f} ca) =="]  # type: ignore[index]
        names = (
            ("ty_le_nen_sai", "Tỉ lệ nền cảnh báo sai"),
            ("loai_canh_bao_sai", "Loại cảnh báo sai"),
            ("loai_nham_loi_that", "Loại nhầm lỗi thật"),
            ("precision_hien_thi", "Precision (hiển thị)"),
            ("chua_ro", "Chưa rõ"),
        )
        for m in ("A", "B", "C"):
            out.append(f"Cách {m}:")
            for k, label in names:
                out.append(f"  {label}: " + _wfmt(w[m][k]))  # type: ignore[index]
        out.append("B − C, tỉ lệ quyết định đúng: " + _wfmt(w["B_tru_C_ty_le_quyet_dinh_dung"]))  # type: ignore[index]
    return "\n".join(out)


def _wfmt(x: dict[str, object]) -> str:
    v, ci = x["value"], x["ci"]
    if v is None:
        return "—"
    return f"{v:.1%}" + ("" if ci is None else f" [{ci[0]:.1%}; {ci[1]:.1%}]")  # type: ignore[index]


def main(argv: list[str] | None = None) -> int:
    sys.stdout.reconfigure(encoding="utf-8")  # type: ignore[union-attr]
    ap = argparse.ArgumentParser(description="Đối chiếu nhãn người với B và C")
    ap.add_argument("--dir", type=Path, required=True, action="append")
    ap.add_argument("--final", default="nhan-cuoi.tsv")
    ap.add_argument("--rounds", type=int, default=1000)
    ap.add_argument("--json", action="store_true")
    args = ap.parse_args(argv)
    cases: list[Case] = []
    for d in args.dir:
        cases += load_cases(d / args.final, d / "khoa.tsv", d / "phieu.tsv")
    if len({c.id for c in cases}) != len(cases):
        raise ValueError("mã ca trùng giữa các đợt")
    seen: set[str] = set()
    for d in args.dir:
        repos = {c.repo for c in load_cases(d / args.final, d / "khoa.tsv", d / "phieu.tsv")}
        if repos & seen:
            raise ValueError("mã repo trùng giữa các đợt")
        seen |= repos
    result = evaluate(cases, args.rounds)
    print(json.dumps(result, ensure_ascii=False, indent=2) if args.json else render(result))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
