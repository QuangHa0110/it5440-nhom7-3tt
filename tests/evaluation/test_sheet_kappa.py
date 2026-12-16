from pathlib import Path

import pytest

from pr_triage.evaluation.sheet_kappa import compare, load_sheet, main


def _write(path: Path, rows: list[tuple[str, str, str]], sep: str = ",") -> Path:
    lines = [sep.join(["Mã ca", "Nhóm", "Nhãn"])]
    lines += [sep.join(r) for r in rows]
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return path


def test_kappa_perfect_and_confusion(tmp_path: Path) -> None:
    rows = [
        ("W001", "chính", "Thật"),
        ("W002", "chính", "Sai"),
        ("W003", "hiệu chỉnh", "Không xác định"),
    ]
    a, b = _write(tmp_path / "a.csv", rows), _write(tmp_path / "b.csv", rows)
    r = compare(load_sheet(a), load_sheet(b))
    assert r.n == 3 and r.kappa == 1.0 and r.agreement == 1.0
    assert r.confusion["thật"]["thật"] == 1 and r.disagreements == []
    assert set(r.by_group) == {"chính", "hiệu chỉnh"}


def test_disagreement_and_blank_ignored(tmp_path: Path) -> None:
    a = _write(
        tmp_path / "a.csv",
        [("W001", "chính", "Thật"), ("W002", "chính", "Sai"), ("W003", "chính", "")],
    )
    b = _write(
        tmp_path / "b.csv",
        [("W001", "chính", "thật"), ("W002", "chính", "Thật"), ("W003", "chính", "Sai")],
    )
    r = compare(load_sheet(a), load_sheet(b))
    assert r.n == 2 and r.disagreements == ["W002"]
    assert r.unlabeled_a == 1 and r.unlabeled_b == 0 and r.only_in_one == 0
    assert r.kappa is not None and r.kappa < 0.6 and r.passes is False


def test_nothing_in_common(tmp_path: Path) -> None:
    a = _write(tmp_path / "a.csv", [("W001", "chính", "Thật")])
    b = _write(tmp_path / "b.csv", [("W002", "chính", "Thật")])
    r = compare(load_sheet(a), load_sheet(b))
    assert r.n == 0 and r.kappa is None and r.passes is None and r.only_in_one == 2


def test_bad_label_and_duplicate_rejected(tmp_path: Path) -> None:
    with pytest.raises(ValueError, match="nhãn lạ"):
        load_sheet(_write(tmp_path / "x.csv", [("W001", "chính", "Có thể")]))
    with pytest.raises(ValueError, match="hai lần"):
        load_sheet(
            _write(tmp_path / "y.csv", [("W001", "chính", "Thật"), ("W001", "chính", "Sai")])
        )


def test_tsv_and_cli_exit_code(tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    rows = [
        ("W001", "chính", "Thật"),
        ("W002", "chính", "Sai"),
        ("W003", "chính", "Thật"),
        ("W004", "chính", "Sai"),
    ]
    flipped = [(c, g, "Sai" if lab == "Thật" else "Thật") for c, g, lab in rows]
    a = _write(tmp_path / "a.tsv", rows, "\t")
    b = _write(tmp_path / "b.tsv", flipped, "\t")
    out = tmp_path / "bat-dong.txt"
    assert main([str(a), str(b), "--out", str(out)]) == 1
    assert "DƯỚI NGƯỠNG" in capsys.readouterr().out
    assert out.read_text(encoding="utf-8").split() == ["W001", "W002", "W003", "W004"]
    assert main([str(a), str(a)]) == 0
