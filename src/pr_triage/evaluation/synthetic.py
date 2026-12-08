"""Bộ repo tự tạo có lỗi gieo: dựng repo Git từ thư mục mẫu, chấm A, B, C theo đáp án thiết kế.

Đáp án được quyết định lúc viết mã, trước khi chạy B và C (giống cách OWASP BenchmarkJava gắn
đáp án cho test case). Đáp án nằm ngoài repo được dựng, nên công cụ quét và LLM không thấy nó.
Cấu trúc thư mục mẫu:

    <repo>/base/...                    mã của nhánh main
    <repo>/prs/<NN>-<slug>/pr.md       dòng đầu là tiêu đề (thông điệp commit), phần sau là mô tả
    <repo>/prs/<NN>-<slug>/files/...   file thêm mới hoặc thay thế so với main
    <repo>/answer-key.yml              mỗi vị trí gieo một mục (id, pr, file, anchor, cwe, truth,
                                       reason)

`anchor` là chuỗi (hoặc danh sách chuỗi) nằm trên đúng một dòng của file ở phía head của PR;
dòng đó là dòng công cụ quét được kỳ vọng báo. Một vị trí có thể sinh vài cảnh báo ở vài dòng
(ví dụ cookie: dòng tạo và dòng gắn vào response), nên được phép có nhiều chuỗi neo.
Mỗi PR là một nhánh `pr/<NN>-<slug>` tách từ main, số PR là `NN`.

    python -m pr_triage.evaluation.synthetic build --corpus demo/synthetic-java --out data/raw/synth
    python -m pr_triage.evaluation.synthetic score --corpus demo/synthetic-java \
        --runs data/raw/synth-run1 --runs data/raw/synth-run2 --out data/raw/synth-score
"""

from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import statistics
import subprocess
import sys
from collections import Counter, defaultdict
from collections.abc import Iterable, Sequence
from dataclasses import asdict, dataclass, field
from pathlib import Path
from typing import Any

import yaml

from pr_triage.evaluation.metrics import mcnemar_exact, reads_saved_per_tp_lost, wilson

PR_DIR = re.compile(r"^(\d{2})-[a-z0-9-]+$")
LLM_VARIANTS = ("B", "C")
LABELS = ("likely_true", "likely_false", "unknown", "invalid")
NEAR_LINES = (
    2  # cảnh báo không phủ dòng neo vẫn khớp nếu dòng bắt đầu cách neo tối đa chừng này dòng
)
GIT_ID = ("Synthetic Dev", "dev@example.org")
RETRY_DIR = re.compile(r"^retry-\d+$")  # lần chạy lại một PR, nằm trong thư mục kết quả của PR đó
# Tỉ lệ cảnh báo sai nền để ngoại suy lượt đọc tiết kiệm: proposal mục RQ2 (22%, 76%, 92%) và RQ1
# của đánh giá mã nguồn mở (docs/test-records/2026-11-18/results/03-ket-qua-danh-gia-oss.md).
# Tỉ lệ nền của bộ mẫu do người thiết kế chọn, nên không dùng nó để suy ra lợi ích thực tế.
REFERENCE_BASE_FP = (
    ("22,2% — Idan và cộng sự [1]", 0.222),
    ("76% — Du và cộng sự, Tencent [6]", 0.76),
    ("88,4% — đánh giá mã nguồn mở của nhóm 2026-11-18 (99/112)", 99 / 112),
    ("92% — Sifting the Noise [5], OWASP Benchmark", 0.92),
)
TRANSPORT_ERROR = "llm_error:"  # lỗi gọi cổng LLM (mạng, 403, 429): chưa có câu trả lời của mô hình


class CorpusError(ValueError):
    """Thư mục mẫu hoặc đáp án sai cấu trúc."""


@dataclass(frozen=True)
class Spot:
    id: str
    repo: str
    pr: int
    file: str
    lines: tuple[int, ...]  # dòng của từng chuỗi neo; dòng đầu là dòng chính
    cwe: tuple[
        str, ...
    ]  # một vị trí có thể sinh vài cảnh báo khác CWE (ví dụ cookie: 614, 1004, 319)
    truth: bool
    reason: str


@dataclass(frozen=True)
class PullRequest:
    repo: str
    number: int
    slug: str
    title: str
    body: str
    files_dir: Path

    @property
    def branch(self) -> str:
        return f"pr/{self.number:02d}-{self.slug}"


# --------------------------------------------------------------------------- đọc thư mục mẫu


def repos(corpus: Path) -> list[str]:
    return sorted(p.name for p in corpus.iterdir() if (p / "base").is_dir())


def pull_requests(corpus: Path, repo: str) -> list[PullRequest]:
    prs_root = corpus / repo / "prs"
    out: list[PullRequest] = []
    for d in sorted(p for p in prs_root.iterdir() if p.is_dir()) if prs_root.is_dir() else []:
        m = PR_DIR.match(d.name)
        if not m:
            raise CorpusError(f"{d}: tên thư mục PR phải có dạng NN-slug")
        if not (d / "files").is_dir() or not (d / "pr.md").is_file():
            raise CorpusError(f"{d}: thiếu files/ hoặc pr.md")
        title, _, body = (d / "pr.md").read_text("utf-8").strip().partition("\n")
        out.append(
            PullRequest(repo, int(m[1]), d.name[3:], title.strip(), body.strip(), d / "files")
        )
    numbers = [p.number for p in out]
    if len(numbers) != len(set(numbers)):
        raise CorpusError(f"{repo}: số PR bị trùng")
    return out


def head_file(corpus: Path, repo: str, pr: PullRequest, rel: str) -> Path:
    """File ở phía head của PR: bản trong files/ nếu PR thêm hoặc sửa, không thì bản của main."""
    for root in (pr.files_dir, corpus / repo / "base"):
        p = root / rel
        if p.is_file():
            return p
    raise CorpusError(f"{repo} PR {pr.number}: không có file {rel}")


def anchor_line(path: Path, anchor: str) -> int:
    hits = [i for i, ln in enumerate(path.read_text("utf-8").splitlines(), 1) if anchor in ln]
    if len(hits) != 1:
        raise CorpusError(f"{path}: chuỗi neo {anchor!r} xuất hiện {len(hits)} lần, cần đúng 1")
    return hits[0]


def _anchors(raw: Any) -> list[str]:
    items = raw if isinstance(raw, list) else [raw]
    out = [str(x) for x in items if str(x)]
    if not out:
        raise CorpusError("anchor không được rỗng")
    return out


def _cwes(raw: Any) -> tuple[str, ...]:
    items = raw if isinstance(raw, list) else [raw]
    out = tuple(str(x).strip() for x in items if str(x).strip())
    if not out or not all(re.fullmatch(r"CWE-\d+", x) for x in out):
        raise CorpusError(f"cwe phải có dạng CWE-<số> hoặc danh sách như vậy, nhận {raw!r}")
    return out


def load_spots(corpus: Path) -> list[Spot]:
    spots: list[Spot] = []
    for repo in repos(corpus):
        key = corpus / repo / "answer-key.yml"
        if not key.is_file():
            raise CorpusError(f"{repo}: thiếu answer-key.yml")
        try:
            doc = yaml.safe_load(key.read_text("utf-8")) or {}
        except yaml.YAMLError as exc:
            raise CorpusError(f"{key}: YAML sai cú pháp: {exc}") from None
        if doc.get("repo") != repo:
            raise CorpusError(f"{key}: trường repo phải là {repo!r}")
        prs = {p.number: p for p in pull_requests(corpus, repo)}
        for raw in doc.get("spots") or []:
            missing = {"id", "pr", "file", "anchor", "cwe", "truth", "reason"} - set(raw)
            if missing:
                raise CorpusError(f"{key}: mục {raw.get('id')} thiếu {sorted(missing)}")
            if not isinstance(raw["truth"], bool):
                raise CorpusError(f"{key}: {raw['id']}: truth phải là true hoặc false")
            pr = prs.get(raw["pr"])
            if pr is None:
                raise CorpusError(f"{key}: {raw['id']}: không có PR {raw['pr']}")
            cwes = _cwes(raw["cwe"])
            path = head_file(corpus, repo, pr, raw["file"])
            spots.append(
                Spot(
                    id=str(raw["id"]),
                    repo=repo,
                    pr=pr.number,
                    file=raw["file"],
                    lines=tuple(anchor_line(path, str(a)) for a in _anchors(raw["anchor"])),
                    cwe=cwes,
                    truth=raw["truth"],
                    reason=str(raw["reason"]).strip(),
                )
            )
    ids = [s.id for s in spots]
    dup = sorted(k for k, n in Counter(ids).items() if n > 1)
    if dup:
        raise CorpusError(f"id bị trùng trong đáp án: {dup}")
    places = Counter((s.repo, s.pr, s.file, ln) for s in spots for ln in s.lines)
    clash = [k for k, n in places.items() if n > 1]
    if clash:
        raise CorpusError(f"hai vị trí gieo cùng một dòng: {clash}")
    return spots


# --------------------------------------------------------------------------- dựng repo


def _git(cwd: Path, *args: str, date: str) -> str:
    env = {
        **os.environ,
        "GIT_AUTHOR_NAME": GIT_ID[0],
        "GIT_AUTHOR_EMAIL": GIT_ID[1],
        "GIT_COMMITTER_NAME": GIT_ID[0],
        "GIT_COMMITTER_EMAIL": GIT_ID[1],
        "GIT_AUTHOR_DATE": date,
        "GIT_COMMITTER_DATE": date,
    }
    proc = subprocess.run(
        ["git", "-c", "commit.gpgsign=false", "-c", "core.autocrlf=false", *args],
        cwd=cwd,
        env=env,
        capture_output=True,
        text=True,
        check=True,
    )
    return proc.stdout.strip()


def build(corpus: Path, out: Path, date: str = "2026-12-08T09:00:00+07:00") -> list[dict[str, Any]]:
    """Dựng mỗi repo một kho Git: main từ base/, mỗi PR một nhánh tách từ main.

    Ngày commit cố định nên SHA tái lập được. Trả về bảng đăng ký (repo, pr, base, head, branch,
    title) và ghi nó ra `registry.tsv`.
    """
    load_spots(corpus)  # đáp án hỏng thì dừng trước khi dựng
    if out.exists() and any(out.iterdir()):
        raise CorpusError(f"{out} không trống, chọn thư mục khác")
    out.mkdir(parents=True, exist_ok=True)
    registry: list[dict[str, Any]] = []
    for repo in repos(corpus):
        work = out / repo
        work.mkdir()
        _git(work, "init", "-q", "-b", "main", date=date)
        shutil.copytree(corpus / repo / "base", work, dirs_exist_ok=True)
        _git(work, "add", "-A", date=date)
        _git(work, "commit", "-qm", "chore: khởi tạo dự án", date=date)
        base_sha = _git(work, "rev-parse", "HEAD", date=date)
        for pr in pull_requests(corpus, repo):
            _git(work, "switch", "-q", "-c", pr.branch, "main", date=date)
            shutil.copytree(pr.files_dir, work, dirs_exist_ok=True)
            _git(work, "add", "-A", date=date)
            message = pr.title + (f"\n\n{pr.body}" if pr.body else "")
            _git(work, "commit", "-qm", message, date=date)
            head_sha = _git(work, "rev-parse", "HEAD", date=date)
            registry.append(
                {
                    "repo": repo,
                    "pr": pr.number,
                    "base": base_sha,
                    "head": head_sha,
                    "branch": pr.branch,
                    "title": pr.title,
                }
            )
            _git(work, "switch", "-q", "main", date=date)
    cols = ["repo", "pr", "base", "head", "branch", "title"]
    lines = ["\t".join(cols)] + ["\t".join(str(r[c]) for c in cols) for r in registry]
    (out / "registry.tsv").write_text("\n".join(lines) + "\n", "utf-8")
    return registry


# --------------------------------------------------------------------------- chấm


@dataclass
class Alert:
    """Một cảnh báo mới của A trong một lượt chạy, kèm đáp án (nếu khớp) và nhãn của B, C."""

    run: str
    repo: str
    pr: int
    finding_id: str
    file: str
    line_start: int
    line_end: int
    rules: list[str]
    cwe: str
    spot: str | None
    truth: bool | None
    labels: dict[str, str] = field(default_factory=dict)
    errors: dict[str, str] = field(default_factory=dict)


@dataclass
class RunInfo:
    run: str
    repo: str
    pr: int
    status: str
    duration_s: float
    tokens: int
    cost_usd: float
    model: str
    finish_errors: int
    attempts: int = 1
    retried: int = 0  # nhận định lỗi đường truyền ở lần đầu, có nhãn sau khi chạy lại


def _gap(spot: Spot, line: int) -> int:
    return min(abs(ln - line) for ln in spot.lines)


def match_spot(
    spots: Sequence[Spot], file: str, line_start: int, line_end: int, cwe: str = ""
) -> Spot | None:
    """Vị trí gieo của một cảnh báo: cùng file, cùng CWE (nếu cảnh báo có CWE), dòng neo nằm trong
    khoảng dòng của cảnh báo, hoặc cách dòng bắt đầu tối đa `NEAR_LINES` dòng."""
    same = [s for s in spots if s.file == file and (not cwe or cwe in s.cwe)]
    inside = [s for s in same if any(line_start <= ln <= line_end for ln in s.lines)]
    pool = inside or [s for s in same if _gap(s, line_start) <= NEAR_LINES]
    if not pool:
        return None
    pool.sort(key=lambda s: _gap(s, line_start))
    if len(pool) > 1 and _gap(pool[0], line_start) == _gap(pool[1], line_start):
        raise CorpusError(f"{file}:{line_start}: khớp nhiều vị trí gieo {[s.id for s in pool]}")
    return pool[0]


def _attempt_paths(run_dir: Path) -> list[list[Path]]:
    """Mỗi PR một danh sách: file kết quả lần đầu, rồi các lần chạy lại `retry-N/` theo thứ tự N."""
    groups = []
    for path in sorted(run_dir.rglob("triage-result.json")):
        if RETRY_DIR.match(path.parent.name):
            continue
        found = path.parent.glob("retry-*/triage-result.json")
        retries = [p for p in found if RETRY_DIR.match(p.parent.name)]
        retries.sort(key=lambda p: int(p.parent.name.split("-")[1]))
        groups.append([path, *retries])
    return groups


def _transport_error(v: dict[str, Any]) -> bool:
    return str(v.get("error") or "").startswith(TRANSPORT_ERROR)


def merge_attempts(paths: Sequence[Path]) -> tuple[dict[str, Any], RunInfo]:
    """Gộp các lần chạy của một PR thành một kết quả.

    Lần chạy lại dùng chung cơ sở dữ liệu với lần đầu, nên nhận định đã thành công được lấy lại từ
    cache (0 token) và chỉ nhận định lỗi được gọi lại. Chỉ nhận định lỗi đường truyền (`llm_error:`)
    được thay bằng kết quả lần sau; nhận định `invalid` (đầu ra mô hình sai dạng) và nhận định đã có
    nhãn được giữ nguyên. Token, chi phí và thời gian cộng mọi lần, vì đều là chi phí thực.
    """
    results = [json.loads(p.read_text("utf-8"))["result"] for p in paths]
    first = results[0]
    ids = {f["finding_id"] for f in first["findings"]}
    merged = {(v["finding_id"], v["variant"]): v for v in first["verdicts"]}
    for path, res in zip(paths[1:], results[1:], strict=True):
        if {f["finding_id"] for f in res["findings"]} != ids:
            raise CorpusError(f"{path}: lần chạy lại có tập cảnh báo khác lần đầu")
        for v in res["verdicts"]:
            k = (v["finding_id"], v["variant"])
            cur = merged.get(k)
            if cur is None or _transport_error(cur):
                merged[k] = v
            elif (
                v["variant"] in LLM_VARIANTS and not cur.get("error") and v["label"] != cur["label"]
            ):
                raise CorpusError(
                    f"{path}: {k} có nhãn {v['label']} khác lần trước ({cur['label']}); "
                    "lần chạy lại phải dùng chung cache với lần đầu"
                )
    verdicts = list(merged.values())
    llm_all = [v for res in results for v in res["verdicts"] if v["variant"] in LLM_VARIANTS]
    llm = [v for v in verdicts if v["variant"] in LLM_VARIANTS]
    left = sum(1 for v in llm if v.get("error"))
    last_status = results[-1]["run"]["status"]
    if len(results) == 1:
        status = first["run"]["status"]
    elif last_status == "failed":
        status = "failed"
    else:
        status = "ok" if not left and last_status == "ok" else "degraded"
    run = first["run"]
    info = RunInfo(
        run="",
        repo=run["repo_alias"],
        pr=int(run["pr_number"]),
        status=status,
        duration_s=sum(float(r["run"]["duration_s"]) for r in results),
        tokens=sum(int(v["tokens_in"]) + int(v["tokens_out"]) for v in llm_all),
        cost_usd=sum(float(v["cost_usd"]) for v in llm_all),
        model=",".join(sorted({v["model_id"] for v in llm if v.get("model_id")})),
        finish_errors=left,
        attempts=len(results),
        retried=sum(
            1
            for v in first["verdicts"]
            if v["variant"] in LLM_VARIANTS
            and _transport_error(v)
            and not merged[(v["finding_id"], v["variant"])].get("error")
        ),
    )
    return {**first, "verdicts": verdicts}, info


def load_run(run_dir: Path, spots: Sequence[Spot]) -> tuple[list[Alert], list[RunInfo]]:
    by_pr: dict[tuple[str, int], list[Spot]] = defaultdict(list)
    for s in spots:
        by_pr[(s.repo, s.pr)].append(s)
    alerts: list[Alert] = []
    infos: list[RunInfo] = []
    for paths in _attempt_paths(run_dir):
        res, info = merge_attempts(paths)
        info.run = run_dir.name
        repo, pr = info.repo, info.pr
        verdicts: dict[str, dict[str, Any]] = defaultdict(dict)
        for v in res["verdicts"]:
            verdicts[v["finding_id"]][v["variant"]] = v
        infos.append(info)
        for f in res["findings"]:
            spot = match_spot(
                by_pr[(repo, pr)], f["file"], f["line_start"], f["line_end"], f.get("cwe") or ""
            )
            vs = verdicts.get(f["finding_id"], {})
            alerts.append(
                Alert(
                    run=run_dir.name,
                    repo=repo,
                    pr=pr,
                    finding_id=f["finding_id"],
                    file=f["file"],
                    line_start=f["line_start"],
                    line_end=f["line_end"],
                    rules=[r.rsplit(".", 1)[-1] for r in f["rule_ids"]],
                    cwe=f.get("cwe") or "",
                    spot=spot.id if spot else None,
                    truth=spot.truth if spot else None,
                    labels={k: v["label"] for k, v in vs.items() if k in LLM_VARIANTS},
                    errors={k: str(v["error"]) for k, v in vs.items() if v.get("error")},
                )
            )
    return alerts, infos


def _prop(k: int, n: int) -> dict[str, Any]:
    p = wilson(k, n)
    return {"k": k, "n": n, "value": p.value, "low": p.low, "high": p.high}


def _correct(a: Alert, v: str) -> bool:
    lab = a.labels.get(v)
    return (lab == "likely_true" and a.truth is True) or (
        lab == "likely_false" and a.truth is False
    )


def _spots_lost(tp: Sequence[Alert], v: str) -> tuple[int, int]:
    """Vị trí lỗi thật bị mất: mọi cảnh báo của vị trí bị loại, lập trình viên không còn thấy."""
    by_spot: dict[str, list[Alert]] = defaultdict(list)
    for a in tp:
        by_spot[a.spot or ""].append(a)
    lost = sum(all(a.labels.get(v) == "likely_false" for a in xs) for xs in by_spot.values())
    return lost, len(by_spot)


def variant_stats(alerts: Sequence[Alert], v: str) -> dict[str, Any]:
    labels = Counter(a.labels.get(v, "missing") for a in alerts)
    fp = [a for a in alerts if a.truth is False]
    tp = [a for a in alerts if a.truth is True]
    removed = sum(a.labels.get(v) == "likely_false" for a in fp)
    lost = sum(a.labels.get(v) == "likely_false" for a in tp)
    base_fp = len(fp) / (len(fp) + len(tp)) if fp or tp else 0.0
    fp_rate = removed / len(fp) if fp else 0.0
    tp_rate = lost / len(tp) if tp else 0.0
    return {
        "labels": {k: labels.get(k, 0) for k in (*LABELS, "missing")},
        "fp_removal": _prop(removed, len(fp)),
        "tp_loss": _prop(lost, len(tp)),
        "unknown_on_fp": _prop(sum(a.labels.get(v) == "unknown" for a in fp), len(fp)),
        "unknown_on_tp": _prop(sum(a.labels.get(v) == "unknown" for a in tp), len(tp)),
        "reads_saved_per_tp_lost": reads_saved_per_tp_lost(base_fp, fp_rate, tp_rate),
        "tp_spots_lost": _prop(*_spots_lost(tp, v)),
        "errors": sum(1 for a in alerts if v in a.errors),
        "transport_errors": sum(
            1 for a in alerts if a.errors.get(v, "").startswith(TRANSPORT_ERROR)
        ),
    }


def run_stats(alerts: Sequence[Alert], infos: Sequence[RunInfo]) -> dict[str, Any]:
    scored = [a for a in alerts if a.truth is not None]
    tp = sum(a.truth is True for a in scored)
    only_b = sum(_correct(a, "B") and not _correct(a, "C") for a in scored)
    only_c = sum(_correct(a, "C") and not _correct(a, "B") for a in scored)
    # Cảnh báo cả B và C đều có câu trả lời của mô hình: so sánh B với C không lẫn lỗi cổng LLM.
    answered = [a for a in scored if not any(v in a.errors for v in LLM_VARIANTS)]
    blocked = [a for a in scored if any(v in a.errors for v in LLM_VARIANTS)]
    durations = [i.duration_s for i in infos]
    with_alerts = {(a.repo, a.pr) for a in alerts}
    tokens_alert_prs = [i.tokens for i in infos if (i.repo, i.pr) in with_alerts]
    return {
        "prs": len(infos),
        "prs_with_alerts": len(with_alerts),
        "alerts": len(alerts),
        "unmatched": len(alerts) - len(scored),
        "true": tp,
        "false": len(scored) - tp,
        "base_fp_rate": _prop(len(scored) - tp, len(scored)),
        "status": dict(Counter(i.status for i in infos)),
        "retried_verdicts": sum(i.retried for i in infos),
        "prs_retried": sum(1 for i in infos if i.attempts > 1),
        "models": sorted({i.model for i in infos if i.model}),
        "variants": {v: variant_stats(scored, v) for v in LLM_VARIANTS},
        "mcnemar_b_c": {"only_b": only_b, "only_c": only_c, "p": mcnemar_exact(only_b, only_c)},
        "with_error": {
            "alerts": len(blocked),
            "true": sum(a.truth is True for a in blocked),
            "by_rule": dict(Counter(a.rules[0] if a.rules else "" for a in blocked)),
        },
        "answered": _answered_stats(answered),
        "duration_s": {
            "median": statistics.median(durations) if durations else None,
            "max": max(durations, default=None),
        },
        "tokens_per_pr_with_alerts": {
            "median": statistics.median(tokens_alert_prs) if tokens_alert_prs else None,
            "max": max(tokens_alert_prs, default=None),
            "total": sum(i.tokens for i in infos),
        },
        "tokens_per_alert": (sum(i.tokens for i in infos) / len(alerts)) if alerts else None,
        "cost_usd": sum(i.cost_usd for i in infos),
    }


def _answered_stats(alerts: Sequence[Alert]) -> dict[str, Any]:
    only_b = sum(_correct(a, "B") and not _correct(a, "C") for a in alerts)
    only_c = sum(_correct(a, "C") and not _correct(a, "B") for a in alerts)
    return {
        "alerts": len(alerts),
        "true": sum(a.truth is True for a in alerts),
        "variants": {v: variant_stats(alerts, v) for v in LLM_VARIANTS},
        "mcnemar_b_c": {"only_b": only_b, "only_c": only_c, "p": mcnemar_exact(only_b, only_c)},
    }


def stability(first: Sequence[Alert], second: Sequence[Alert]) -> dict[str, Any]:
    """So nhãn của cùng một cảnh báo giữa hai lượt: đổi nhãn bất kỳ, đổi quyết định thu gọn."""
    a = {(x.repo, x.pr, x.finding_id): x for x in first}
    b = {(x.repo, x.pr, x.finding_id): x for x in second}
    common = sorted(set(a) & set(b))
    out: dict[str, Any] = {"common_alerts": len(common)}
    for v in LLM_VARIANTS:
        pairs = [(a[k].labels.get(v), b[k].labels.get(v)) for k in common]
        changed = sum(x != y for x, y in pairs)
        decision = sum((x == "likely_false") != (y == "likely_false") for x, y in pairs)
        out[v] = {
            "label_changed": _prop(changed, len(pairs)),
            "decision_changed": _prop(decision, len(pairs)),
        }
    return out


def by_cwe(spots: Sequence[Spot], alerts: Sequence[Alert]) -> list[dict[str, Any]]:
    hit = {a.spot for a in alerts if a.spot}
    rows: dict[str, Counter[str]] = defaultdict(Counter)
    for s in spots:
        r = rows[s.cwe[0]]
        r["spots_true" if s.truth else "spots_false"] += 1
        if s.id in hit:
            r["reported_true" if s.truth else "reported_false"] += 1
    return [{"cwe": k, **dict(v)} for k, v in sorted(rows.items())]


def score(corpus: Path, run_dirs: Sequence[Path]) -> dict[str, Any]:
    spots = load_spots(corpus)
    per_run: dict[str, Any] = {}
    loaded: list[tuple[list[Alert], list[RunInfo]]] = []
    for d in run_dirs:
        alerts, infos = load_run(d, spots)
        loaded.append((alerts, infos))
        per_run[d.name] = run_stats(alerts, infos)
    first_alerts = loaded[0][0] if loaded else []
    hit = {a.spot for a in first_alerts if a.spot}
    report: dict[str, Any] = {
        "corpus": {
            "repos": len(repos(corpus)),
            "prs": sum(len(pull_requests(corpus, r)) for r in repos(corpus)),
            "spots": len(spots),
            "spots_true": sum(s.truth for s in spots),
            "spots_reported_by_a": len(hit),
            "spots_missed_by_a": sorted(s.id for s in spots if s.id not in hit),
        },
        "runs": per_run,
        "by_cwe": by_cwe(spots, first_alerts),
        "unmatched_alerts": [asdict(a) for alerts, _ in loaded for a in alerts if a.truth is None],
    }
    if len(loaded) >= 2:
        report["stability"] = stability(loaded[0][0], loaded[1][0])
    report["_alerts"] = [asdict(a) for alerts, _ in loaded for a in alerts]
    report["_runs"] = [asdict(i) for _, infos in loaded for i in infos]
    return report


# --------------------------------------------------------------------------- trình bày


def _pct(p: dict[str, Any]) -> str:
    if not p["n"]:
        return "— (0/0)"
    ci = f"{100 * p['low']:.1f}–{100 * p['high']:.1f}%"
    return f"{100 * p['value']:.1f}% ({p['k']}/{p['n']}, KTC 95% {ci})"


def to_markdown(report: dict[str, Any]) -> str:
    c = report["corpus"]
    lines = [
        "# Kết quả chấm theo đáp án thiết kế",
        "",
        f"Bộ mẫu: {c['repos']} repo, {c['prs']} PR, {c['spots']} vị trí gieo "
        f"({c['spots_true']} lỗi thật). "
        f"A báo {c['spots_reported_by_a']}/{c['spots']} vị trí ở lượt đầu.",
        "",
    ]
    for name, r in report["runs"].items():
        lines += [
            f"## Lượt `{name}`",
            "",
            "| Chỉ số | Giá trị |",
            "|---|---|",
            f"| Số PR đã quét | {r['prs']} |",
            f"| Số PR có cảnh báo mới | {r['prs_with_alerts']} |",
            f"| Tổng số cảnh báo mới | {r['alerts']} "
            f"(khớp đáp án {r['alerts'] - r['unmatched']}) |",
            f"| Lỗi thật / cảnh báo sai | {r['true']} / {r['false']} |",
            f"| Tỉ lệ cảnh báo sai nền | {_pct(r['base_fp_rate'])} |",
            f"| Trạng thái lượt chạy{' (sau khi chạy lại)' if r['prs_retried'] else ''} "
            f"| {r['status']} |",
            f"| Thời gian mỗi lượt (trung vị / lâu nhất) | {r['duration_s']['median']:.0f} s / "
            f"{r['duration_s']['max']:.0f} s |",
        ]
        if r["prs_retried"]:
            lines.append(
                f"| Nhận định gọi lại sau lỗi đường truyền | {r['retried_verdicts']} "
                f"(ở {r['prs_retried']} PR, thời gian và token cộng cả lần chạy lại) |"
            )
        tk = r["tokens_per_pr_with_alerts"]
        if tk["median"] is not None:
            lines.append(
                f"| Token mỗi PR có cảnh báo (trung vị / lớn nhất) | "
                f"{tk['median']:,.0f} / {tk['max']:,.0f} |"
            )
            lines.append(f"| Token mỗi cảnh báo (B và C cộng lại) | {r['tokens_per_alert']:,.0f} |")
        lines += [
            "",
            "| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss "
            "| Vị trí lỗi thật bị mất hết cảnh báo | Lượt đọc tiết kiệm / lỗi mất | Lỗi gọi |",
            "|---|---|---|---|---|---|---|",
        ]
        for v in LLM_VARIANTS:
            s = r["variants"][v]
            lab = s["labels"]
            ratio = s["reads_saved_per_tp_lost"]
            lines.append(
                f"| {v} | {lab['likely_true']} / {lab['likely_false']} / {lab['unknown']} "
                f"/ {lab['invalid']} | "
                f"{_pct(s['fp_removal'])} | {_pct(s['tp_loss'])} | {_pct(s['tp_spots_lost'])} | "
                f"{'không mất lỗi nào' if ratio is None else f'{ratio:.1f}'} | {s['errors']} |"
            )
        m = r["mcnemar_b_c"]
        lines += [
            "",
            f"McNemar B so với C: chỉ B đúng {m['only_b']}, chỉ C đúng {m['only_c']}, "
            f"p = {m['p']:.3g}.",
            "",
        ]
        lines += [
            "Lượt đọc tiết kiệm trên mỗi lỗi thật bị mất, ngoại suy theo tỉ lệ cảnh báo sai nền "
            "khác (FP-removal và TP-loss của lượt này):",
            "",
            "| Tỉ lệ nền | B | C |",
            "|---|---|---|",
        ]
        for label, base in REFERENCE_BASE_FP:
            cells = []
            for v in LLM_VARIANTS:
                s = r["variants"][v]
                x = reads_saved_per_tp_lost(base, s["fp_removal"]["value"], s["tp_loss"]["value"])
                cells.append("không mất lỗi nào" if x is None else f"{x:.1f}")
            lines.append(f"| {label} | {cells[0]} | {cells[1]} |")
        lines.append("")
        we, ans = r["with_error"], r["answered"]
        if we["alerts"]:
            rules = ", ".join(f"{k} {n}" for k, n in sorted(we["by_rule"].items()))
            lines += [
                "Cảnh báo có ít nhất một nhận định lỗi "
                f"(không có nhãn của mô hình, cảnh báo vẫn hiện): "
                f"{we['alerts']}, trong đó {we['true']} lỗi thật. Theo luật: {rules}.",
                "",
                f"Chỉ tính {ans['alerts']} cảnh báo cả B và C đều có câu trả lời của mô hình "
                f"({ans['true']} lỗi thật):",
                "",
                "| Cách | Giữ / loại / chưa rõ / sai dạng | FP-removal | TP-loss |",
                "|---|---|---|---|",
            ]
            for v in LLM_VARIANTS:
                s = ans["variants"][v]
                lab = s["labels"]
                lines.append(
                    f"| {v} | {lab['likely_true']} / {lab['likely_false']} / {lab['unknown']} "
                    f"/ {lab['invalid']} | "
                    f"{_pct(s['fp_removal'])} | {_pct(s['tp_loss'])} |"
                )
            am = ans["mcnemar_b_c"]
            lines += [
                "",
                f"McNemar trên tập này: chỉ B đúng {am['only_b']}, chỉ C đúng {am['only_c']}, "
                f"p = {am['p']:.3g}.",
                "",
            ]
    if "stability" in report:
        st = report["stability"]
        lines += [
            "## Độ ổn định giữa hai lượt",
            "",
            f"Cảnh báo có ở cả hai lượt: {st['common_alerts']}.",
            "",
            "| Cách | Đổi nhãn bất kỳ | Đổi quyết định thu gọn |",
            "|---|---|---|",
        ]
        for v in LLM_VARIANTS:
            lines.append(
                f"| {v} | {_pct(st[v]['label_changed'])} | {_pct(st[v]['decision_changed'])} |"
            )
        lines.append("")
    lines += [
        "## Theo CWE (lượt đầu)",
        "",
        "| CWE | Gieo thật | Gieo sai | A báo thật | A báo sai |",
        "|---|---|---|---|---|",
    ]
    for row in report["by_cwe"]:
        lines.append(
            f"| {row['cwe']} | {row.get('spots_true', 0)} | {row.get('spots_false', 0)} | "
            f"{row.get('reported_true', 0)} | {row.get('reported_false', 0)} |"
        )
    missed = c["spots_missed_by_a"]
    lines += [
        "",
        f"Vị trí A không báo ({len(missed)}): {', '.join(missed) if missed else 'không có'}.",
        "",
    ]
    if report["unmatched_alerts"]:
        lines += ["## Cảnh báo không khớp đáp án", ""]
        for a in report["unmatched_alerts"]:
            lines.append(
                f"- `{a['run']}` {a['repo']} PR {a['pr']}: "
                f"{a['file']}:{a['line_start']} {a['rules']}"
            )
        lines.append("")
    return "\n".join(lines)


def write_outputs(report: dict[str, Any], out: Path) -> None:
    out.mkdir(parents=True, exist_ok=True)
    alerts = report.pop("_alerts")
    runs = report.pop("_runs")
    (out / "score.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n", "utf-8"
    )
    (out / "score.md").write_text(to_markdown(report), "utf-8")
    cols = [
        "run",
        "repo",
        "pr",
        "finding_id",
        "file",
        "line_start",
        "rules",
        "spot",
        "truth",
        "B",
        "C",
    ]
    rows = ["\t".join(cols)]
    for a in alerts:
        rows.append(
            "\t".join(
                str(x)
                for x in (
                    a["run"],
                    a["repo"],
                    a["pr"],
                    a["finding_id"],
                    a["file"],
                    a["line_start"],
                    ",".join(a["rules"]),
                    a["spot"] or "",
                    "" if a["truth"] is None else str(a["truth"]).lower(),
                    a["labels"].get("B", ""),
                    a["labels"].get("C", ""),
                )
            )
        )
    (out / "alerts.tsv").write_text("\n".join(rows) + "\n", "utf-8")
    (out / "runs.json").write_text(json.dumps(runs, ensure_ascii=False, indent=2) + "\n", "utf-8")


def main(argv: Iterable[str] | None = None) -> int:
    ap = argparse.ArgumentParser(
        description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter
    )
    sub = ap.add_subparsers(dest="cmd", required=True)
    b = sub.add_parser("build", help="dựng kho Git cho mọi repo trong thư mục mẫu")
    b.add_argument("--corpus", type=Path, required=True)
    b.add_argument("--out", type=Path, required=True)
    k = sub.add_parser("check", help="kiểm tra đáp án (chuỗi neo, id, PR) mà không dựng repo")
    k.add_argument("--corpus", type=Path, required=True)
    s = sub.add_parser("score", help="chấm các lượt chạy theo đáp án")
    s.add_argument("--corpus", type=Path, required=True)
    s.add_argument(
        "--runs", type=Path, action="append", required=True, help="thư mục một lượt (lặp được)"
    )
    s.add_argument("--out", type=Path, required=True)
    args = ap.parse_args(list(argv) if argv is not None else None)
    try:
        if args.cmd == "build":
            reg = build(args.corpus, args.out)
            print(
                f"đã dựng {len({r['repo'] for r in reg})} repo, {len(reg)} PR; "
                f"bảng đăng ký: {args.out}/registry.tsv"
            )
        elif args.cmd == "check":
            spots = load_spots(args.corpus)
            print(f"đáp án hợp lệ: {len(spots)} vị trí, {sum(s.truth for s in spots)} lỗi thật")
        else:
            report = score(args.corpus, args.runs)
            write_outputs(report, args.out)
            print((args.out / "score.md").read_text("utf-8"))
    except CorpusError as exc:
        print(f"lỗi: {exc}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
