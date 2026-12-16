"""Kiểm thử scripts/make_label_sheets.py: lấy mẫu phân tầng và trọng số."""

import csv
import importlib.util
import sys
from collections import Counter
from pathlib import Path
from types import ModuleType

import pytest

SCRIPT = Path(__file__).resolve().parents[2] / "scripts" / "make_label_sheets.py"


def _load() -> ModuleType:
    spec = importlib.util.spec_from_file_location("make_label_sheets", SCRIPT)
    assert spec and spec.loader
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


mls = _load()


def _row(repo: str, rule: str, i: int, b: str = "giữ", c: str = "giữ") -> dict[str, str]:
    return {
        "ma": repo,
        "pr": "1",
        "luat": rule,
        "muc_do": "WARNING",
        "cwe": "CWE-1",
        "file": f"{repo}/f{i}.java",
        "dong_dau": str(i),
        "dong_cuoi": str(i),
        "B": b,
        "C": c,
        "c_ghi_chu": "",
    }


def _stratum(r: dict[str, str]) -> tuple[str, str]:
    return (r["luat"], "bat-dong" if r["B"] != r["C"] else "dong-thuan")


def test_weights_sum_to_stratum_size() -> None:
    rows = [_row(f"R{i % 5}", "x", i) for i in range(20)]
    rows += [_row(f"R{i % 5}", "y", 100 + i, b="loại") for i in range(6)]
    picked, sizes, chosen = mls.stratified_sample(rows, 10, 100)
    assert len(picked) == 10
    assert sizes == {("x", "dong-thuan"): 20, ("y", "bat-dong"): 6}
    for k, size in sizes.items():
        assert chosen[k] * (size / chosen[k]) == pytest.approx(size)
    assert Counter(_stratum(r) for r in picked) == Counter(chosen)


def test_small_strata_are_taken_first() -> None:
    rows = [_row("R1", "big", i) for i in range(30)]
    rows += [_row("R1", "small", 100 + i) for i in range(2)]
    _, _, chosen = mls.stratified_sample(rows, 6, 100)
    assert chosen[("small", "dong-thuan")] == 2


def test_cap_per_repo_respected() -> None:
    rows = [_row("R1", "x", i) for i in range(30)] + [_row("R2", "x", 100 + i) for i in range(5)]
    picked, _, _ = mls.stratified_sample(rows, 20, 4)
    per_repo = Counter(r["ma"] for r in picked)
    assert per_repo["R1"] == 4 and per_repo["R2"] == 4
    assert len(picked) == 8  # hết chỗ trước khi đủ n


def test_cap_binding_keeps_weights_consistent_but_shifts_repo_mix() -> None:
    """Khi hạn mức chạm trần, trọng số vẫn cộng đúng cỡ tầng, nhưng kho lớn bị đại diện thiếu."""
    rows = [_row("R1", "x", i) for i in range(30)] + [_row("R2", "x", 100 + i) for i in range(5)]
    picked, sizes, chosen = mls.stratified_sample(rows, 20, 4)
    key = ("x", "dong-thuan")
    assert chosen[key] * (sizes[key] / chosen[key]) == pytest.approx(35)
    share = Counter(r["ma"] for r in picked)
    assert share["R1"] / len(picked) < 30 / 35  # lệch so với tỉ lệ thật


def test_cli_end_to_end(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    rows = [_row(f"R{i % 3}", "x", i) for i in range(18)]
    rows += [_row(f"R{i % 3}", "y", 100 + i, b="loại") for i in range(6)]
    src = tmp_path / "chi-tiet.tsv"
    with src.open("w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=list(rows[0]), delimiter="\t")
        w.writeheader()
        w.writerows(rows)
    out = tmp_path / "out"
    monkeypatch.setattr(
        sys,
        "argv",
        ["x", "--tsv", str(src), "--out-dir", str(out), "--prefix", "X", "--calibration", "0",
         "--sample", "9", "--max-per-repo", "12", "--exclude-repo", "R2"],
    )  # fmt: skip
    mls.main()

    def read(name: str) -> list[dict[str, str]]:
        with (out / name).open(encoding="utf-8", newline="") as f:
            return list(csv.DictReader(f, delimiter="\t"))

    khoa, phieu, vitri = read("khoa.tsv"), read("phieu.tsv"), read("dinh-vi.tsv")
    assert len(khoa) == len(phieu) == len(vitri) == 9
    assert sum(float(r["trong_so"]) for r in khoa) == pytest.approx(16)  # 24 ca - 8 ca của R2
    assert all(r["repo"] != "R2" for r in phieu)
    assert not {"B", "C", "file"} & set(phieu[0])
    assert {r["ma_ca"] for r in khoa} == {r["ma_ca"] for r in phieu}


def test_duplicate_key_rejected(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    r = _row("R1", "x", 1)
    src = tmp_path / "d.tsv"
    with src.open("w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=list(r), delimiter="\t")
        w.writeheader()
        w.writerows([r, r])
    monkeypatch.setattr(sys, "argv", ["x", "--tsv", str(src), "--out-dir", str(tmp_path / "o")])
    with pytest.raises(SystemExit, match="Trùng khóa"):
        mls.main()
