"""Kiểm thử scripts/scan_projects.py: một project lỗi không làm mất cả đợt."""

import importlib.util
import sys
from pathlib import Path
from types import ModuleType
from typing import Any

import pytest

from pr_triage.core.errors import ScanError

SCRIPT = Path(__file__).resolve().parents[2] / "scripts" / "scan_projects.py"


def _load() -> ModuleType:
    spec = importlib.util.spec_from_file_location("scan_projects", SCRIPT)
    assert spec and spec.loader
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


sp = _load()


def _setup(tmp_path: Path) -> list[str]:
    (tmp_path / "rules.yml").write_text("rules: []\n", encoding="utf-8")
    (tmp_path / "map.tsv").write_text(
        "ma\tthu_muc\nT01\ta\nT02\tb\nT03\tc\nT04\td\n", encoding="utf-8"
    )
    return [
        "x", "--root", str(tmp_path), "--mapping", str(tmp_path / "map.tsv"),
        "--rules", str(tmp_path / "rules.yml"), "--out", str(tmp_path / "out" / "ct.tsv"),
    ]  # fmt: skip


@pytest.mark.parametrize("exc", [ScanError("hết giờ"), OSError("không đọc được"), ValueError("lạ")])
def test_one_failing_project_does_not_lose_the_rest(
    tmp_path: Path,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    exc: Exception,
) -> None:
    def fake_scan_one(code: str, project: Path, adapter: Any) -> list[list[str]]:
        if code == "T02":
            raise exc
        return [[code, "1", "r", "WARNING", "", "f.java", "1", "1", "", "", ""]]

    monkeypatch.setattr(sp, "scan_one", fake_scan_one)
    monkeypatch.setattr(sp, "SemgrepAdapter", lambda *a, **k: object())
    monkeypatch.setattr(sys, "argv", _setup(tmp_path) + ["--exclude", "T04"])

    assert sp.main() == 1  # có project lỗi
    lines = (tmp_path / "out" / "ct.tsv").read_text(encoding="utf-8").splitlines()
    assert [ln.split("\t")[0] for ln in lines[1:]] == ["T01", "T03"]
    log = capsys.readouterr().out
    assert "T02: LOI" in log and "1 project loi" in log
