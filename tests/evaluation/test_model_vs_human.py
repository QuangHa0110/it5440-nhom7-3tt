from pathlib import Path
from typing import Any

import pytest

from pr_triage.evaluation.model_vs_human import Case, evaluate, load_cases, main, render


def _cases() -> list[Case]:
    # 4 thật, 4 sai, 1 không xác định; B và C khác nhau ở một ca
    rows = [
        ("W1", "R1", "thật", "giữ", "giữ"),
        ("W2", "R1", "thật", "giữ", "chưa rõ"),
        ("W3", "R2", "thật", "chưa rõ", "chưa rõ"),
        ("W4", "R2", "thật", "loại", "giữ"),  # B loại nhầm lỗi thật
        ("W5", "R3", "sai", "loại", "loại"),
        ("W6", "R3", "sai", "loại", "chưa rõ"),
        ("W7", "R4", "sai", "giữ", "giữ"),
        ("W8", "R4", "sai", "chưa rõ", "loại"),
        ("W9", "R4", "không xác định", "loại", "loại"),
    ]
    return [Case(*r) for r in rows]


def test_rates_and_matrix() -> None:
    r = evaluate(_cases(), rounds=50)
    assert (r["n_ca"], r["n_co_nhan_that_hoac_sai"], r["n_khong_xac_dinh"]) == (9, 8, 1)
    b = r["B"]
    assert b["ty_le_loai_canh_bao_sai"]["k"] == 2 and b["ty_le_loai_canh_bao_sai"]["n"] == 4
    assert b["ty_le_loai_nham_loi_that"]["k"] == 1 and b["ty_le_loai_nham_loi_that"]["n"] == 4
    assert b["ma_tran"]["thật"] == {"giữ": 2, "loại": 1, "chưa rõ": 1}
    assert b["precision_giu"]["k"] == 2 and b["precision_giu"]["n"] == 3  # 2 thật trong 3 giữ
    c = r["C"]
    assert c["ty_le_loai_canh_bao_sai"]["k"] == 2 and c["ty_le_loai_nham_loi_that"]["k"] == 0
    assert c["dat_tieu_chi_7_9"] == {
        "loai_it_nhat_50pt_canh_bao_sai": True,
        "loai_nham_khong_qua_10pt": True,
    }


def test_a_keeps_everything() -> None:
    a = evaluate(_cases(), rounds=20)["A"]
    assert a["ty_le_loai_canh_bao_sai"]["k"] == 0 and a["ty_le_loai_nham_loi_that"]["k"] == 0
    assert a["precision_giu"]["k"] == 4 and a["precision_giu"]["n"] == 8


def test_mcnemar_counts_correct_decisions() -> None:
    mc = evaluate(_cases(), rounds=20)["B_vs_C_mcnemar_dung_sai"]
    # W4: C đúng, B sai. W6: B đúng (loại), C sai. W8: C đúng, B sai. W2, W3 cả hai đúng.
    assert (mc["chi_B_dung"], mc["chi_C_dung"]) == (1, 2)
    assert 0 < mc["p"] <= 1


def test_render_has_sections() -> None:
    text = render(evaluate(_cases(), rounds=20))
    assert "== Cách B ==" in text and "McNemar" in text


def _tsv(path: Path, header: list[str], rows: list[list[str]]) -> None:
    path.write_text("\n".join("\t".join(r) for r in [header, *rows]) + "\n", encoding="utf-8")


def test_load_cases_and_cli(tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    ids = ["W1", "W2", "W3", "W4"]
    _tsv(tmp_path / "nhan-cuoi.tsv", ["ma_ca", "nhan_cuoi"],
         [[i, h] for i, h in zip(ids, ["Thật", "Thật", "Sai", "Sai"], strict=True)])  # fmt: skip
    khoa = [["W1", "giữ", "giữ"], ["W2", "loại", "giữ"], ["W3", "loại", "loại"]]
    khoa.append(["W4", "giữ", "chưa rõ"])
    _tsv(tmp_path / "khoa.tsv", ["ma_ca", "B", "C"], khoa)
    _tsv(tmp_path / "phieu.tsv", ["ma_ca", "repo"], [[i, f"R{n}"] for n, i in enumerate(ids)])
    cases = load_cases(tmp_path / "nhan-cuoi.tsv", tmp_path / "khoa.tsv", tmp_path / "phieu.tsv")
    assert len(cases) == 4 and cases[0].human == "thật"
    assert main(["--dir", str(tmp_path), "--rounds", "20"]) == 0
    assert "== Cách C ==" in capsys.readouterr().out


def test_mismatched_ids_rejected(tmp_path: Path) -> None:
    _tsv(tmp_path / "nhan-cuoi.tsv", ["ma_ca", "nhan_cuoi"], [["W1", "Thật"]])
    _tsv(tmp_path / "khoa.tsv", ["ma_ca", "B", "C"], [["W2", "giữ", "giữ"]])
    _tsv(tmp_path / "phieu.tsv", ["ma_ca", "repo"], [["W1", "R1"]])
    with pytest.raises(ValueError, match="cùng tập"):
        load_cases(tmp_path / "nhan-cuoi.tsv", tmp_path / "khoa.tsv", tmp_path / "phieu.tsv")


def test_unit_weights_give_no_weighted_section() -> None:
    assert evaluate(_cases(), rounds=20)["theo_trong_so"] is None


def test_weights_change_estimates() -> None:
    # Mẫu: 2 sai (1 bị B loại), 2 thật (không bị loại). Ca sai bị loại đại diện 9 ca, ca kia 1 ca.
    rows = [
        Case("W1", "R1", "sai", "loại", "giữ", 9.0),
        Case("W2", "R2", "sai", "giữ", "giữ", 1.0),
        Case("W3", "R3", "thật", "giữ", "giữ", 5.0),
        Case("W4", "R4", "thật", "giữ", "giữ", 5.0),
    ]
    w: Any = evaluate(rows, rounds=30)["theo_trong_so"]
    assert w["tong_trong_so"] == 20.0
    assert w["B"]["loai_canh_bao_sai"]["value"] == pytest.approx(0.9)  # 9/10, thô là 1/2
    assert w["B"]["ty_le_nen_sai"]["value"] == pytest.approx(0.5)
    assert w["C"]["loai_canh_bao_sai"]["value"] == 0.0
    assert w["B"]["loai_nham_loi_that"]["value"] == 0.0
    assert w["B_tru_C_ty_le_quyet_dinh_dung"]["value"] == pytest.approx(0.45)


def test_two_dirs_and_weights_column(tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    for name, ids, repos, w in (
        ("a", ["W1", "W2"], ["R1", "R2"], None),
        ("b", ["X1", "X2"], ["T1", "T2"], "4"),
    ):
        d = tmp_path / name
        d.mkdir()
        _tsv(d / "nhan-cuoi.tsv", ["ma_ca", "nhan_cuoi"], [[ids[0], "Thật"], [ids[1], "Sai"]])
        header = ["ma_ca", "B", "C"] + (["trong_so"] if w else [])
        _tsv(d / "khoa.tsv", header, [[i, "giữ", "loại"] + ([w] if w else []) for i in ids])
        _tsv(d / "phieu.tsv", ["ma_ca", "repo"], [[i, r] for i, r in zip(ids, repos, strict=True)])
    assert main(["--dir", str(tmp_path / "a"), "--dir", str(tmp_path / "b"), "--rounds", "20"]) == 0
    out = capsys.readouterr().out
    assert "4 ca (4 repo)" in out and "theo trọng số mẫu" in out
    with pytest.raises(ValueError, match="trùng"):
        main(["--dir", str(tmp_path / "a"), "--dir", str(tmp_path / "a")])


def _wave(d: Path, ids: list[str], repos: list[str], w: str = "") -> None:
    d.mkdir()
    _tsv(d / "nhan-cuoi.tsv", ["ma_ca", "nhan_cuoi"], [[i, "Sai"] for i in ids])
    header = ["ma_ca", "B", "C"] + (["trong_so"] if w else [])
    _tsv(d / "khoa.tsv", header, [[i, "giữ", "giữ"] + ([w] if w else []) for i in ids])
    _tsv(d / "phieu.tsv", ["ma_ca", "repo"], [[i, r] for i, r in zip(ids, repos, strict=True)])


def test_duplicate_case_id_in_file_rejected(tmp_path: Path) -> None:
    _wave(tmp_path / "a", ["W1", "W1"], ["R1", "R2"])
    with pytest.raises(ValueError, match="mã ca trùng trong"):
        load_cases(tmp_path / "a/nhan-cuoi.tsv", tmp_path / "a/khoa.tsv", tmp_path / "a/phieu.tsv")


def test_non_finite_weight_rejected(tmp_path: Path) -> None:
    _wave(tmp_path / "a", ["W1"], ["R1"], "nan")
    with pytest.raises(ValueError, match="trọng số"):
        load_cases(tmp_path / "a/nhan-cuoi.tsv", tmp_path / "a/khoa.tsv", tmp_path / "a/phieu.tsv")


def test_repo_shared_between_waves_rejected(tmp_path: Path) -> None:
    _wave(tmp_path / "a", ["W1"], ["R1"])
    _wave(tmp_path / "b", ["X1"], ["R1"])
    with pytest.raises(ValueError, match="repo trùng"):
        main(["--dir", str(tmp_path / "a"), "--dir", str(tmp_path / "b")])


def test_no_true_cases_leaves_tp_criterion_undetermined() -> None:
    rows = [Case("W1", "R1", "sai", "loại", "giữ"), Case("W2", "R2", "sai", "giữ", "giữ")]
    r = evaluate(rows, rounds=20)
    assert r["B"]["dat_tieu_chi_7_9"]["loai_nham_khong_qua_10pt"] is None
    assert "không xác định (không có ca thật)" in render(r)


def test_mcnemar_flagged_when_weighted() -> None:
    rows = [Case("W1", "R1", "sai", "loại", "giữ", 3.0), Case("W2", "R2", "thật", "giữ", "giữ")]
    r = evaluate(rows, rounds=20)
    assert r["B_vs_C_mcnemar_dung_sai"]["khong_trong_so"] is True
    assert "không dùng trọng số" in render(r)
