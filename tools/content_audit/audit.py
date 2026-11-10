#!/usr/bin/env python3
"""Glim 内容审计：规则检查 + golden 反例 + 复核队列页面。

用法：
    python3 tools/content_audit/audit.py            # 生成报告，不因违规退出
    python3 tools/content_audit/audit.py --check    # CI 用；有违规或 golden 失败即退出 1
    python3 tools/content_audit/audit.py --open     # 生成后用浏览器打开

审计范围：
  - shared composeResources 的中英文 strings.xml
  - androidApp 的中英文 res/values*/strings.xml
  - iOS Widget 的 *.lproj/Localizable.strings
  - DiaryTemplates / LetterGenerator 的模板字符串
  - 其余 Kotlin/Swift 源码里的用户可见字符串（进入复核队列）
"""

from __future__ import annotations

import argparse
import html
from datetime import datetime
import json
import re
import sys
import webbrowser
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Iterable

# Windows 控制台默认 cp1252：打印中文会 UnicodeEncodeError 直接退出 1
# （CI 在 ubuntu 上无感，只有本地会踩）。与 tools/check_aab_version.py 的处理一致。
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
sys.stderr.reconfigure(encoding="utf-8", errors="replace")

ROOT = Path(__file__).resolve().parents[2]
AUDIT_DIR = ROOT / "tools" / "content_audit"
OUT_DIR = ROOT / "build" / "content-audit"
RULES_PATH = AUDIT_DIR / "rules.json"
GOLDEN_PATH = AUDIT_DIR / "golden.json"


@dataclass
class Rule:
    id: str
    severity: str
    label: str
    message: str
    patterns: list[re.Pattern[str]]
    only_templates: bool = False


@dataclass
class Item:
    source: str
    key: str
    locale: str
    kind: str          # resource / template / hardcoded
    text: str
    status: str        # pass / review / violation
    rules: list[str]
    message: str

    def to_json(self) -> dict:
        return asdict(self)


def load_rules() -> list[Rule]:
    raw = json.loads(RULES_PATH.read_text(encoding="utf-8"))
    rules: list[Rule] = []
    for entry in raw["rules"]:
        rules.append(
            Rule(
                id=entry["id"],
                severity=entry["severity"],
                label=entry["label"],
                message=entry["message"],
                patterns=[re.compile(p, re.IGNORECASE) for p in entry["patterns"]],
                only_templates=bool(entry.get("only_templates", False)),
            )
        )
    return rules


def evaluate(text: str, kind: str, rules: list[Rule]) -> tuple[str, list[Rule]]:
    matched: list[Rule] = []
    for rule in rules:
        if rule.only_templates and kind != "template":
            continue
        if any(pattern.search(text) for pattern in rule.patterns):
            matched.append(rule)
    if any(r.severity == "violation" for r in matched):
        return "violation", matched
    if matched:
        return "review", matched
    return "pass", []


def unescape_kotlin(value: str) -> str:
    return (
        value.replace("\\n", "\n")
        .replace("\\t", "\t")
        .replace('\\"', '"')
        .replace("\\\\", "\\")
        .replace("\\$", "$")
    )


def unescape_strings(value: str) -> str:
    return (
        value.replace("\\n", "\n")
        .replace("\\t", "\t")
        .replace('\\"', '"')
        .replace("\\\\", "\\")
    )


def locale_for(path: Path) -> str:
    text = str(path)
    if "values-en" in text or "/en.lproj/" in text:
        return "en"
    return "zh"


def xml_strings(path: Path) -> Iterable[tuple[str, str]]:
    import xml.etree.ElementTree as ET

    root = ET.parse(path).getroot()
    for node in root.iter("string"):
        key = node.get("name")
        text = "".join(node.itertext()).strip()
        if key and text:
            yield key, text


def strings_file(path: Path) -> Iterable[tuple[str, str]]:
    text = path.read_text(encoding="utf-8")
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    text = re.sub(r"//[^\n]*", "", text)
    pattern = re.compile(r'"((?:\\.|[^"\\])*)"\s*=\s*"((?:\\.|[^"\\])*)";', re.S)
    for key, value in pattern.findall(text):
        value = unescape_strings(value).strip()
        if value:
            yield key, value


def code_strings(path: Path) -> Iterable[tuple[int, str, str]]:
    """返回 (行号, 原始字符串, 反转义后的字符串)。

    只做轻量词法：跳过注释与字符字面量，支持 Kotlin/Swift 的普通字符串与三引号字符串。
    这不是编译器，但足够把注释里的禁词排除掉。
    """
    text = path.read_text(encoding="utf-8")
    i = 0
    line = 1
    n = len(text)
    while i < n:
        ch = text[i]
        if ch == "\n":
            line += 1
            i += 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "/":
            i = text.find("\n", i)
            if i == -1:
                break
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "*":
            end = text.find("*/", i + 2)
            if end == -1:
                break
            line += text.count("\n", i, end + 2)
            i = end + 2
            continue
        if text.startswith('"""', i):
            end = text.find('"""', i + 3)
            if end == -1:
                break
            raw = text[i + 3 : end]
            yield line, raw, raw
            line += raw.count("\n")
            i = end + 3
            continue
        if ch == '"':
            start_line = line
            i += 1
            buf: list[str] = []
            while i < n:
                c = text[i]
                if c == "\\" and i + 1 < n:
                    buf.append(c)
                    buf.append(text[i + 1])
                    i += 2
                    continue
                if c == '"':
                    i += 1
                    break
                if c == "\n":
                    line += 1
                buf.append(c)
                i += 1
            yield start_line, "".join(buf), unescape_kotlin("".join(buf))
            continue
        if ch == "'":
            i += 1
            while i < n:
                if text[i] == "\\":
                    i += 2
                    continue
                if text[i] == "'":
                    i += 1
                    break
                if text[i] == "\n":
                    line += 1
                i += 1
            continue
        i += 1


def looks_user_facing(text: str, kind: str) -> bool:
    stripped = text.strip()
    if not stripped:
        return False
    if kind == "template":
        return len(stripped) >= 4 and (stripped.startswith("{") or any("\u4e00" <= c <= "\u9fff" for c in stripped) or " " in stripped)
    if any("\u4e00" <= c <= "\u9fff" for c in stripped):
        return len(stripped) >= 4
    if len(stripped) < 14 or " " not in stripped:
        return False
    if stripped.startswith(("http://", "https://", "content://", "file://", "android.", "com.", "io.", "org.", "kotlin.", "java.")):
        return False
    if re.search(r"\b(SELECT|INSERT|UPDATE|DELETE|CREATE|DROP|ALTER)\b", stripped):
        return False
    if re.fullmatch(r"[a-z0-9_.\-/]+", stripped):
        return False
    if not re.search(r"[A-Za-z]{3,}", stripped):
        return False
    if stripped.isupper():
        return False
    return True


def collect(rules: list[Rule]) -> list[Item]:
    items: list[Item] = []

    def add(source: str, key: str, locale: str, kind: str, text: str) -> None:
        status, matched = evaluate(text, kind, rules)
        message = "；".join(r.message for r in matched)
        # 源码内硬编码的用户文案不一定违规，但它绕过了 strings.xml，
        # 也没经过翻译/语气复核 —— 放进队列让人看一眼，而不是让它静默通过。
        if kind == "hardcoded" and status == "pass":
            status = "review"
            message = "源码内硬编码：确认是否应迁入 strings.xml，并复核语气。"
        items.append(
            Item(
                source=source,
                key=key,
                locale=locale,
                kind=kind,
                text=text,
                status=status,
                rules=[r.id for r in matched],
                message=message,
            )
        )

    resource_files = [
        ROOT / "shared/src/commonMain/composeResources/values/strings.xml",
        ROOT / "shared/src/commonMain/composeResources/values-en/strings.xml",
        ROOT / "androidApp/src/main/res/values/strings.xml",
        ROOT / "androidApp/src/main/res/values-en/strings.xml",
    ]
    for path in resource_files:
        if not path.exists():
            continue
        for key, text in xml_strings(path):
            add(str(path.relative_to(ROOT)), key, locale_for(path), "resource", text)

    for path in sorted((ROOT / "iosApp").glob("GlimWidget/*.lproj/Localizable.strings")):
        for key, text in strings_file(path):
            add(str(path.relative_to(ROOT)), key, locale_for(path), "resource", text)

    template_files = {
        ROOT / "shared/src/commonMain/kotlin/com/chaozheng/glim/domain/diary/DiaryTemplates.kt",
        ROOT / "shared/src/commonMain/kotlin/com/chaozheng/glim/domain/diary/LetterGenerator.kt",
    }
    code_roots = [
        ROOT / "shared/src/commonMain/kotlin",
        ROOT / "shared/src/androidMain/kotlin",
        ROOT / "shared/src/iosMain/kotlin",
        ROOT / "androidApp/src/main",
        ROOT / "iosApp",
    ]
    seen: set[tuple[str, str]] = set()
    for code_root in code_roots:
        if not code_root.exists():
            continue
        for path in sorted(code_root.rglob("*")):
            if path.suffix not in {".kt", ".swift"}:
                continue
            if "/build/" in str(path):
                continue
            kind = "template" if path in template_files else "hardcoded"
            for line_no, _raw, text in code_strings(path):
                if not looks_user_facing(text, kind):
                    continue
                key = f"L{line_no}"
                dedupe = (str(path), text)
                if dedupe in seen:
                    continue
                seen.add(dedupe)
                add(str(path.relative_to(ROOT)), key, locale_for(path), kind, text)

    return items


def run_golden(rules: list[Rule]) -> list[str]:
    cases = json.loads(GOLDEN_PATH.read_text(encoding="utf-8"))
    failures: list[str] = []
    for case in cases:
        kind = case.get("kind", "content")
        status, matched = evaluate(case["text"], kind, rules)
        ids = [r.id for r in matched]
        expected = case["expect"]
        if status != expected:
            failures.append(f'{case["id"]}: 期望 {expected}，实际 {status}（命中 {ids}）：{case["text"]}')
        elif "rule" in case and case["rule"] not in ids:
            failures.append(f'{case["id"]}: 期望命中规则 {case["rule"]}，实际 {ids}')
    return failures


STATUS_LABEL = {"violation": "违规", "review": "待复核", "pass": "通过"}
STATUS_RANK = {"violation": 0, "review": 1, "pass": 2}


def render_rows(items: list[Item]) -> str:
    rows: list[str] = []
    for item in items:
        rules = ", ".join(item.rules) if item.rules else "—"
        message = html.escape(item.message or "—")
        rows.append(
            f'<tr data-status="{item.status}" data-kind="{item.kind}">'
            f'<td><span class="badge {item.status}">{STATUS_LABEL[item.status]}</span></td>'
            f'<td class="src"><code>{html.escape(item.source)}</code><br><span class="muted">{html.escape(item.key)} · {item.locale}</span></td>'
            f'<td class="text">{html.escape(item.text)}</td>'
            f'<td class="rule"><code>{html.escape(rules)}</code><br><span class="muted">{message}</span></td>'
            "</tr>"
        )
    return "\n".join(rows)


def render_golden(rules: list[Rule]) -> str:
    cases = json.loads(GOLDEN_PATH.read_text(encoding="utf-8"))
    rows: list[str] = []
    for case in cases:
        status, matched = evaluate(case["text"], case.get("kind", "content"), rules)
        ok = status == case["expect"] and ("rule" not in case or case["rule"] in [r.id for r in matched])
        rows.append(
            f'<tr><td>{"✅" if ok else "❌"}</td><td><code>{html.escape(case["id"])}</code></td>'
            f'<td>{html.escape(case["text"])}</td><td>{html.escape(case["expect"])}</td>'
            f'<td>{html.escape(status)}</td><td><code>{html.escape(", ".join(r.id for r in matched) or "—")}</code></td></tr>'
        )
    return "\n".join(rows)


def write_report(items: list[Item], rules: list[Rule]) -> dict:
    items = sorted(items, key=lambda i: (STATUS_RANK[i.status], i.source, i.key))
    counts = {
        "total": len(items),
        "violation": sum(1 for i in items if i.status == "violation"),
        "review": sum(1 for i in items if i.status == "review"),
        "pass": sum(1 for i in items if i.status == "pass"),
    }
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    report = {
        "generatedAt": datetime.now().astimezone().isoformat(timespec="seconds"),
        "counts": counts,
        "golden": run_golden(rules),
        "items": [i.to_json() for i in items],
    }
    (OUT_DIR / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")

    rows = render_rows(items)
    golden_rows = render_golden(rules)
    generated = html.escape(report["generatedAt"])
    page = f"""<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Glim 内容复核队列</title>
<style>
  :root {{ --paper:#f2eadf; --card:#fffaf2; --ink:#2d2725; --muted:#7a6f66; --line:#ded0bf;
           --red:#a33a2b; --amber:#9a6a1e; --green:#3d6b4f; --accent:#d9955f; }}
  * {{ box-sizing:border-box; }}
  body {{ margin:0; background:var(--paper); color:var(--ink); font:15px/1.6 -apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif; }}
  header {{ padding:28px 32px 18px; border-bottom:1px solid var(--line); }}
  h1 {{ margin:0 0 6px; font-size:24px; letter-spacing:.02em; }}
  .sub {{ color:var(--muted); font-size:13px; }}
  .stats {{ display:flex; gap:10px; flex-wrap:wrap; margin-top:16px; }}
  .stat {{ background:var(--card); border:1px solid var(--line); border-radius:12px; padding:10px 14px; min-width:104px; }}
  .stat b {{ display:block; font-size:22px; }}
  .stat span {{ color:var(--muted); font-size:12px; }}
  main {{ padding:18px 32px 48px; max-width:1500px; }}
  .toolbar {{ display:flex; gap:8px; flex-wrap:wrap; align-items:center; margin:8px 0 14px; }}
  button {{ border:1px solid var(--line); background:var(--card); color:var(--ink); padding:7px 12px; border-radius:999px; cursor:pointer; }}
  button.active {{ background:var(--accent); border-color:var(--accent); color:#fff; }}
  input[type=search] {{ flex:1; min-width:220px; border:1px solid var(--line); background:var(--card); padding:8px 12px; border-radius:10px; }}
  table {{ width:100%; border-collapse:collapse; background:var(--card); border:1px solid var(--line); border-radius:12px; overflow:hidden; }}
  th,td {{ text-align:left; vertical-align:top; padding:10px 12px; border-bottom:1px solid var(--line); }}
  th {{ font-size:12px; letter-spacing:.08em; color:var(--muted); background:#f8f0e5; position:sticky; top:0; }}
  tr:last-child td {{ border-bottom:0; }}
  code {{ font:12px/1.5 ui-monospace,SFMono-Regular,Menlo,monospace; }}
  .muted {{ color:var(--muted); font-size:12px; }}
  .src {{ width:27%; }}
  .rule {{ width:23%; }}
  .text {{ white-space:pre-wrap; }}
  .badge {{ display:inline-block; border-radius:999px; padding:2px 9px; font-size:12px; white-space:nowrap; }}
  .badge.violation {{ background:#f5d9d4; color:var(--red); }}
  .badge.review {{ background:#f7e7c8; color:var(--amber); }}
  .badge.pass {{ background:#dceade; color:var(--green); }}
  .hidden {{ display:none; }}
  section {{ margin-top:34px; }}
  .notice {{ background:#fff3cd; border:1px solid #e5cf8a; border-radius:12px; padding:12px 14px; color:#6a4a11; }}
</style>
</head>
<body>
<header>
  <h1>Glim 内容复核队列</h1>
  <div class="sub">生成于 {generated} · 范围：中英文 UI 文案、日记/灯下信模板、源码内用户可见字符串</div>
  <div class="stats">
    <div class="stat"><b>{counts['total']}</b><span>全部文案</span></div>
    <div class="stat"><b>{counts['violation']}</b><span>违规（阻断 CI）</span></div>
    <div class="stat"><b>{counts['review']}</b><span>待人工复核</span></div>
    <div class="stat"><b>{counts['pass']}</b><span>通过</span></div>
  </div>
</header>
<main>
  <div class="toolbar">
    <button data-filter="queue" class="active">复核队列</button>
    <button data-filter="violation">只看违规</button>
    <button data-filter="review">只看待复核</button>
    <button data-filter="pass">只看通过</button>
    <button data-filter="all">全部</button>
    <input id="q" type="search" placeholder="搜索文案、文件或规则…">
  </div>
  <table id="items">
    <thead><tr><th>状态</th><th>来源</th><th>文案</th><th>命中规则</th></tr></thead>
    <tbody>{rows}</tbody>
  </table>

  <section>
    <h2>Golden 反例（审计规则自测）</h2>
    <div class="sub">CI 会先跑这组固定样本；规则误判/漏判时这里会红。</div>
    <table>
      <thead><tr><th></th><th>ID</th><th>文本</th><th>期望</th><th>实际</th><th>命中</th></tr></thead>
      <tbody>{golden_rows}</tbody>
    </table>
  </section>
</main>
<script>
const buttons = [...document.querySelectorAll('[data-filter]')];
const rows = [...document.querySelectorAll('#items tbody tr')];
const q = document.getElementById('q');
let filter = 'queue';
function apply() {{
  const needle = q.value.trim().toLowerCase();
  for (const row of rows) {{
    const status = row.dataset.status;
    const okFilter = filter === 'all' || (filter === 'queue' ? (status === 'violation' || status === 'review') : status === filter);
    const okText = !needle || row.textContent.toLowerCase().includes(needle);
    row.classList.toggle('hidden', !(okFilter && okText));
  }}
}}
for (const b of buttons) b.addEventListener('click', () => {{
  filter = b.dataset.filter;
  buttons.forEach(x => x.classList.toggle('active', x === b));
  apply();
}});
q.addEventListener('input', apply);
apply();
</script>
</body>
</html>
"""
    (OUT_DIR / "index.html").write_text(page, encoding="utf-8")
    return report


def main() -> int:
    parser = argparse.ArgumentParser(description="Glim content audit")
    parser.add_argument("--check", action="store_true", help="有违规或 golden 失败时退出 1")
    parser.add_argument("--open", action="store_true", help="生成后打开报告")
    args = parser.parse_args()

    rules = load_rules()
    golden_failures = run_golden(rules)
    if golden_failures:
        print("Golden 反例失败：", file=sys.stderr)
        for failure in golden_failures:
            print("  -", failure, file=sys.stderr)
        # golden 失败时仍然生成页面，便于定位
    items = collect(rules)
    report = write_report(items, rules)
    counts = report["counts"]

    print(f"内容审计：{counts['total']} 条，违规 {counts['violation']}，待复核 {counts['review']}，通过 {counts['pass']}")
    print(f"报告：{OUT_DIR / 'index.html'}")
    for item in items:
        if item.status == "violation":
            print(f"  [违规] {item.source}:{item.key} ({item.rules}) {item.text}", file=sys.stderr)

    if args.open:
        webbrowser.open((OUT_DIR / "index.html").as_uri())

    if golden_failures:
        return 1
    if args.check and counts["violation"] > 0:
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
