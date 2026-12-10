"""Test dựng repo công ty Z và chấm theo đáp án đã xác nhận (pr_triage.evaluation.company_z)."""

from __future__ import annotations

import json
import subprocess
from pathlib import Path
from typing import Any

import pytest

from pr_triage.evaluation import company_z

DAO = """package app;

class Dao {
    String find(String name) {
        return "SELECT * FROM t WHERE name = '" + name + "'";
    }
}
"""

LOGIN = """package app;

class Login {
    String hash(String pw) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
        return new String(md.digest(pw.getBytes()));
    }
    String etag(byte[] body) throws Exception {
        return new String(java.security.MessageDigest.getInstance("MD5").digest(body));
    }
}
"""


def write(p: Path, text: str) -> None:
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text, "utf-8")


def make_corpus(root: Path, key: str | None = None) -> Path:
    corpus = root / "corpus"
    write(corpus / "shop/base/src/app/Main.java", "package app;\nclass Main {}\n")
    write(
        corpus / "shop/prs/01-search/pr.md", "feat: tìm kiếm theo tên\n\nThêm truy vấn theo tên.\n"
    )
    write(corpus / "shop/prs/01-search/files/src/app/Dao.java", DAO)
    write(corpus / "shop/prs/02-login/pr.md", "feat: đăng nhập\n")
    write(corpus / "shop/prs/02-login/files/src/app/Login.java", LOGIN)
    write(
        corpus / "shop/answer-key.yml",
        key
        or """repo: shop
spots:
  - {id: s-1, pr: 1, file: src/app/Dao.java, anchor: "WHERE name", cwe: CWE-89, truth: true,
     reason: tên từ request nối vào câu truy vấn}
  - {id: s-2, pr: 2, file: src/app/Login.java, anchor: 'getInstance("MD5");', cwe: CWE-328,
     truth: true,
     reason: MD5 băm mật khẩu}
  - {id: s-3, pr: 2, file: src/app/Login.java, anchor: ["digest(body)"], cwe: CWE-328, truth: false,
     reason: MD5 chỉ làm ETag}
""",
    )
    return corpus


def result(
    repo: str,
    pr: int,
    findings: list[tuple[str, str, int, int]],
    labels: dict[str, tuple[str, str]],
    duration: float = 10.0,
    status: str = "ok",
) -> dict[str, Any]:
    verdicts = []
    for fid, *_ in findings:
        verdicts.append(
            {
                "finding_id": fid,
                "variant": "A",
                "label": "likely_true",
                "model_id": "none",
                "tokens_in": 0,
                "tokens_out": 0,
                "cost_usd": 0.0,
                "error": None,
            }
        )
        for v, lab in zip(("B", "C"), labels[fid], strict=True):
            verdicts.append(
                {
                    "finding_id": fid,
                    "variant": v,
                    "label": lab,
                    "model_id": "m",
                    "tokens_in": 100,
                    "tokens_out": 20,
                    "cost_usd": 0.0,
                    "error": None,
                }
            )
    return {
        "schema_version": 1,
        "result": {
            "run": {"repo_alias": repo, "pr_number": pr, "status": status, "duration_s": duration},
            "findings": [
                {
                    "finding_id": fid,
                    "file": f,
                    "line_start": a,
                    "line_end": b,
                    "rule_ids": ["x.y.use-of-md5"],
                    "cwe": "CWE-89" if f.endswith("Dao.java") else "CWE-328",
                }
                for fid, f, a, b in findings
            ],
            "verdicts": verdicts,
            "displayed": [],
            "errors": [],
        },
    }


def test_load_spots_resolves_anchor_lines(tmp_path: Path) -> None:
    spots = {s.id: s for s in company_z.load_spots(make_corpus(tmp_path))}
    assert (spots["s-1"].lines, spots["s-2"].lines, spots["s-3"].lines) == ((5,), (5,), (9,))
    assert spots["s-3"].truth is False


@pytest.mark.parametrize(
    ("anchor", "message"),
    [("getInstance", "xuất hiện 2 lần"), ("không có ở đâu", "xuất hiện 0 lần")],
)
def test_anchor_must_be_unique(tmp_path: Path, anchor: str, message: str) -> None:
    key = f"""repo: shop
spots:
  - {{id: s-1, pr: 2, file: src/app/Login.java, anchor: "{anchor}", cwe: CWE-328, truth: true,
     reason: r}}
"""
    with pytest.raises(company_z.CorpusError, match=message):
        company_z.load_spots(make_corpus(tmp_path, key))


def test_key_rejects_broken_yaml(tmp_path: Path) -> None:
    key = 'repo: shop\nspots:\n  - id: a\n    reason: "mở ngoặc" rồi viết tiếp\n'
    with pytest.raises(company_z.CorpusError, match="YAML sai cú pháp"):
        company_z.load_spots(make_corpus(tmp_path, key))


def test_key_rejects_bad_cwe(tmp_path: Path) -> None:
    item = "{id: a, pr: 1, file: f, anchor: x, cwe: SQLi, truth: true, reason: r}"
    key = "repo: shop\nspots:\n  - " + item + "\n"
    with pytest.raises(company_z.CorpusError, match="cwe phải có dạng"):
        company_z.load_spots(make_corpus(tmp_path, key))


def test_key_rejects_unknown_pr_and_non_bool_truth(tmp_path: Path) -> None:
    item = "{id: a, pr: %s, file: f, anchor: x, cwe: c, truth: %s, reason: r}"
    bad_pr = "repo: shop\nspots:\n  - " + item % (9, "true") + "\n"
    with pytest.raises(company_z.CorpusError, match="không có PR 9"):
        company_z.load_spots(make_corpus(tmp_path / "a", bad_pr))
    bad_truth = "repo: shop\nspots:\n  - " + item % (1, "'yes'") + "\n"
    with pytest.raises(company_z.CorpusError, match="truth phải là"):
        company_z.load_spots(make_corpus(tmp_path / "b", bad_truth))


def test_build_makes_branch_per_pr_and_reproducible_shas(tmp_path: Path) -> None:
    corpus = make_corpus(tmp_path)
    reg1 = company_z.build(corpus, tmp_path / "out1")
    reg2 = company_z.build(corpus, tmp_path / "out2")
    assert [(r["pr"], r["branch"]) for r in reg1] == [(1, "pr/01-search"), (2, "pr/02-login")]
    assert [r["head"] for r in reg1] == [r["head"] for r in reg2]
    repo = tmp_path / "out1" / "shop"
    files = subprocess.run(
        ["git", "ls-tree", "-r", "--name-only", "pr/02-login"],
        cwd=repo,
        capture_output=True,
        text=True,
        check=True,
    ).stdout.split()
    assert files == ["src/app/Login.java", "src/app/Main.java"]  # nhánh PR 2 không có file của PR 1
    assert not (repo / "answer-key.yml").exists()
    assert (
        (tmp_path / "out1" / "registry.tsv").read_text("utf-8").startswith("repo\tpr\tbase\thead")
    )
    with pytest.raises(company_z.CorpusError, match="không trống"):
        company_z.build(corpus, tmp_path / "out1")


def test_match_spot_inside_near_and_ambiguous() -> None:
    a = company_z.Spot("a", "r", 1, "F.java", (10,), ("CWE-89",), True, "")
    b = company_z.Spot("b", "r", 1, "F.java", (14,), ("CWE-89",), False, "")
    cookie = company_z.Spot("c", "r", 1, "F.java", (30, 26), ("CWE-614", "CWE-1004"), False, "")
    assert company_z.match_spot([a, cookie], "F.java", 26, 26, "CWE-614") is cookie  # dòng neo phụ
    assert company_z.match_spot([a, cookie], "F.java", 30, 30, "CWE-1004") is cookie
    assert (
        company_z.match_spot([a, cookie], "F.java", 9, 9, "CWE-113") is None
    )  # gần a nhưng khác CWE
    assert (
        company_z.match_spot([a], "F.java", 10, 10, "") is a
    )  # cảnh báo không có CWE: chỉ xét vị trí
    assert company_z.match_spot([a, b], "F.java", 9, 11) is a
    assert company_z.match_spot([a, b], "F.java", 15, 15) is b
    assert company_z.match_spot([a, b], "G.java", 10, 10) is None
    with pytest.raises(company_z.CorpusError, match="nhiều vị trí"):
        company_z.match_spot([a, b], "F.java", 12, 12)


def test_score_rates_mcnemar_and_stability(tmp_path: Path) -> None:
    corpus = make_corpus(tmp_path)
    run1, run2 = tmp_path / "run1", tmp_path / "run2"
    f1 = [("f1", "src/app/Dao.java", 5, 5)]
    f2 = [
        ("f2", "src/app/Login.java", 5, 5),
        ("f3", "src/app/Login.java", 9, 9),
        ("f4", "src/app/Login.java", 2, 2),
    ]
    lab1 = {
        "f1": ("likely_true", "likely_true"),
        "f2": ("likely_false", "likely_true"),
        "f3": ("likely_false", "unknown"),
        "f4": ("unknown", "unknown"),
    }
    lab2 = {**lab1, "f3": ("likely_false", "likely_false")}
    for run, labels in ((run1, lab1), (run2, lab2)):
        write(run / "1/triage-result.json", json.dumps(result("shop", 1, f1, labels, 4.0)))
        write(run / "2/triage-result.json", json.dumps(result("shop", 2, f2, labels, 12.0)))
    report = company_z.score(corpus, [run1, run2])
    r = report["runs"]["run1"]
    assert (r["alerts"], r["unmatched"], r["true"], r["false"]) == (4, 1, 2, 1)
    b, c = r["variants"]["B"], r["variants"]["C"]
    assert (b["fp_removal"]["k"], b["fp_removal"]["n"], b["tp_loss"]["k"], b["tp_loss"]["n"]) == (
        1,
        1,
        1,
        2,
    )
    assert (c["fp_removal"]["k"], c["tp_loss"]["k"]) == (0, 0)
    assert (b["tp_spots_lost"]["k"], b["tp_spots_lost"]["n"]) == (1, 2)  # s-2 chỉ có một cảnh báo
    assert b["labels"] == {
        "likely_true": 1,
        "likely_false": 2,
        "unknown": 0,
        "invalid": 0,
        "missing": 0,
    }
    assert r["mcnemar_b_c"]["only_b"] == 1 and r["mcnemar_b_c"]["only_c"] == 1
    assert r["duration_s"] == {"median": 8.0, "max": 12.0}
    assert r["tokens_per_pr_with_alerts"]["total"] == 4 * 2 * 120
    st = report["stability"]
    assert st["common_alerts"] == 4
    assert (st["C"]["label_changed"]["k"], st["C"]["decision_changed"]["k"]) == (1, 1)
    assert st["B"]["label_changed"]["k"] == 0
    assert report["corpus"]["spots_missed_by_a"] == []
    assert [a["finding_id"] for a in report["unmatched_alerts"]] == ["f4", "f4"]
    out = tmp_path / "score"
    company_z.write_outputs(report, out)
    md = (out / "score.md").read_text("utf-8")
    assert "FP-removal" in md and "Cảnh báo không khớp đáp án" in md
    assert len((out / "alerts.tsv").read_text("utf-8").splitlines()) == 1 + 8


def _set(res: dict[str, Any], fid: str, variant: str, **kw: object) -> None:
    for v in res["result"]["verdicts"]:
        if (v["finding_id"], v["variant"]) == (fid, variant):
            v.update(kw)


def test_retry_replaces_only_transport_errors(tmp_path: Path) -> None:
    corpus = make_corpus(tmp_path)
    run = tmp_path / "run1"
    f2 = [("f2", "src/app/Login.java", 5, 5), ("f3", "src/app/Login.java", 9, 9)]
    labels = {"f2": ("likely_true", "likely_true"), "f3": ("likely_false", "likely_false")}
    first = result("shop", 2, f2, labels, duration=300.0, status="degraded")
    _set(first, "f2", "C", label="unknown", error="llm_error: HTTP 403: <html>", tokens_in=0)
    _set(first, "f3", "B", label="invalid", error="đầu ra bị cắt cụt (finish_reason=length)")
    write(run / "shop-2/triage-result.json", json.dumps(first))
    # Lần chạy lại: nhận định đã có nhãn lấy từ cache (0 token), hai nhận định lỗi được gọi lại.
    retry = result("shop", 2, f2, labels, duration=20.0)
    for fid, v in (("f2", "B"), ("f3", "C")):
        _set(retry, fid, v, tokens_in=0, tokens_out=0)
    _set(retry, "f2", "C", label="likely_false")
    _set(retry, "f3", "B", label="likely_true")
    write(run / "shop-2/retry-1/triage-result.json", json.dumps(retry))

    alerts, infos = company_z.load_run(run, company_z.load_spots(corpus))
    assert len(infos) == 1 and len(alerts) == 2  # thư mục retry không bị tính thành PR khác
    by = {a.finding_id: a for a in alerts}
    assert by["f2"].labels == {"B": "likely_true", "C": "likely_false"}  # lỗi đường truyền: thay
    assert by["f3"].labels["B"] == "invalid" and "B" in by["f3"].errors  # invalid: giữ lần đầu
    i = infos[0]
    assert (i.attempts, i.retried, i.finish_errors, i.status) == (2, 1, 1, "degraded")
    assert i.duration_s == 320.0
    # Token: lần đầu 3 lời gọi có token (lời gọi lỗi 403 tính 20 token ra) + lần sau 2 lời gọi mới.
    assert i.tokens == (3 * 120 + 20) + 2 * 120
    st = company_z.run_stats(alerts, infos)
    assert (st["retried_verdicts"], st["prs_retried"]) == (1, 1)
    assert st["with_error"] == {"alerts": 1, "true": 0, "by_rule": {"use-of-md5": 1}}
    assert (st["answered"]["alerts"], st["answered"]["true"]) == (1, 1)  # chỉ còn f2
    assert st["variants"]["B"]["labels"]["invalid"] == 1
    assert st["variants"]["C"]["transport_errors"] == 0  # lỗi 403 đã được chạy lại

    _set(retry, "f3", "C", label="likely_true")  # nhãn đã có mà đổi: không dùng chung cache
    write(run / "shop-2/retry-1/triage-result.json", json.dumps(retry))
    with pytest.raises(company_z.CorpusError, match="dùng chung cache"):
        company_z.load_run(run, company_z.load_spots(corpus))


def test_cli_check_reports_errors(tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    corpus = make_corpus(tmp_path)
    assert company_z.main(["check", "--corpus", str(corpus)]) == 0
    assert "3 vị trí, 2 lỗi thật" in capsys.readouterr().out
    (corpus / "shop/answer-key.yml").write_text("repo: other\n", "utf-8")
    assert company_z.main(["check", "--corpus", str(corpus)]) == 2
    assert "trường repo" in capsys.readouterr().err
