#!/usr/bin/env python3
"""iOS 小组件文案的一致性守卫。

小组件的文案活在三个地方：`GlimWidget.swift` 里的取值、`en.lproj` 与
`zh-Hans.lproj` 两份资源。它们之间的漂移**不会编译失败** —— 症状是用户桌面上
露出 `widget.medium.open` 这样的键名本身，或者英文第一天显示「1 days together」。

而这类问题平时拦不住：PR 阶段的 CI 不跑 xcodebuild（见 ci.yml 里「资源打包要到
合并后才暴露」那段注释），小组件根本不会被构建，更不会被渲染。

本脚本检查六件事：
  1. 两种语言的 .strings 键完全对齐
  2. 两种语言的 .stringsdict 键完全对齐
  3. 同一个键不同时出现在 .strings 与 .stringsdict（后者会悄悄赢）
  4. Swift 里用到的键都有定义，且定义了的键都有人用
  5. 取值方式与键的类型匹配 —— 带 % 占位符的键必须走 count()，
     不带的必须走 text()（用错不会报错，只会把 "%lld" 原样显示出来）
  6. Swift 里不再出现写死的中文字面量（这正是 #97 修掉的那个 bug，
     防止它以「就加一句」的方式回来）

退出码非零即失败，CI 会红。
"""
import plistlib
import re
import sys
from pathlib import Path

# Windows 控制台默认 cp1252：打印中文或 "✓" 会 UnicodeEncodeError 直接退出 1
# （CI 在 ubuntu 上无感，只有本地会踩）。与 tools/check_aab_version.py 的处理一致。
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
sys.stderr.reconfigure(encoding="utf-8", errors="replace")

ROOT = Path(__file__).resolve().parent.parent
WIDGET = ROOT / "iosApp/GlimWidget"
SWIFT = WIDGET / "GlimWidget.swift"
# en 是开发语言（兜底），zh-Hans 是原文。两者都必须完整。
LANGS = ("en", "zh-Hans")

FAILED = False


def fail(msg: str) -> None:
    print(f"✗ {msg}", file=sys.stderr)
    globals()["FAILED"] = True


# ─────────────────────────────────────────────── 解析

# 刻意不用 plutil：它只在 macOS 上有，而本脚本应当在任何 runner 上都能跑。
_COMMENT = re.compile(r"/\*.*?\*/", re.S)
_ENTRY = re.compile(r'"((?:[^"\\]|\\.)*)"\s*=\s*"((?:[^"\\]|\\.)*)"\s*;')


def read_strings(lang: str) -> dict:
    path = WIDGET / f"{lang}.lproj/Localizable.strings"
    if not path.exists():
        fail(f"缺少 {path.relative_to(ROOT)}")
        return {}
    text = _COMMENT.sub("", path.read_text(encoding="utf-8"))
    return {m.group(1): m.group(2) for m in _ENTRY.finditer(text)}


def read_stringsdict(lang: str) -> dict:
    path = WIDGET / f"{lang}.lproj/Localizable.stringsdict"
    if not path.exists():
        fail(f"缺少 {path.relative_to(ROOT)}")
        return {}
    with open(path, "rb") as f:
        return plistlib.load(f)


# ─────────────────────────────────────────────── 检查

def check_key_parity(per_lang: dict, label: str) -> None:
    """两种语言的键必须一一对应：缺键不会编译失败，只会露出键名。"""
    base = set(per_lang[LANGS[0]])
    for lang in LANGS[1:]:
        other = set(per_lang[lang])
        only_base = sorted(base - other)
        only_other = sorted(other - base)
        if only_base:
            fail(f"{label}: {only_base} 只有 {LANGS[0]} 有，{lang} 缺")
        if only_other:
            fail(f"{label}: {only_other} 只有 {lang} 有，{LANGS[0]} 缺")


def check_no_overlap(strings: dict, dicts: dict) -> None:
    """同一个键同时出现在两种文件里时，.stringsdict 会赢 —— 另一份成了看不见的死文案。"""
    for lang in LANGS:
        both = sorted(set(strings[lang]) & set(dicts[lang]))
        if both:
            fail(f"{lang}: {both} 同时出现在 .strings 与 .stringsdict 里，删掉 .strings 那份")


def check_plural_categories(dicts: dict) -> None:
    """英文必须分 one / other，否则第一天会显示「1 days together」。"""
    required = {"en": {"one", "other"}, "zh-Hans": {"other"}}
    for lang in LANGS:
        for key, entry in dicts[lang].items():
            fmt = entry.get("NSStringLocalizedFormatKey", "")
            names = re.findall(r"%#@(\w+)@", fmt)
            if not names:
                fail(f"{lang} / {key}: NSStringLocalizedFormatKey 里没有 %#@…@ 变量")
                continue
            for name in names:
                spec = entry.get(name)
                if not isinstance(spec, dict):
                    fail(f"{lang} / {key}: 缺少变量 {name} 的定义")
                    continue
                missing = required[lang] - set(spec)
                if missing:
                    fail(f"{lang} / {key} / {name}: 缺少复数档位 {sorted(missing)}")


def check_swift_usage(strings: dict, defined_plural: set) -> None:
    """Swift 取值与资源两边都不许有孤儿，且取值方式要和键的类型对得上。"""
    source = SWIFT.read_text(encoding="utf-8")
    used_text = set(re.findall(r'WidgetCopy\.text\("([^"]+)"\)', source))
    used_count = set(re.findall(r'WidgetCopy\.count\("([^"]+)"', source))

    defined_text = set(strings)
    defined = defined_text | defined_plural
    used = used_text | used_count

    missing = sorted(used - defined)
    if missing:
        fail(f"Swift 里用到但资源里没定义的键：{missing}")
    unused = sorted(defined - used)
    if unused:
        fail(f"资源里定义了但 Swift 没用到的键：{unused}")

    # count() 会做一次格式化，text() 原样返回。用错不报错，只是显示出错：
    # 该带数字的地方显示 "%lld"，或者该填的数字根本没填进去。
    for key in sorted(used_count & defined_text):
        if "%" not in strings[key]:
            fail(f"{key} 走的是 count()，但文案里没有占位符 —— 该用 text()")
    for key in sorted(used_text & defined_text):
        if "%" in strings[key]:
            fail(f"{key} 走的是 text()，但文案里有占位符 {strings[key]!r} —— 该用 count()")
    for key in sorted(used_text & defined_plural):
        fail(f"{key} 走的是 text()，但它是 .stringsdict 的复数条目 —— 该用 count()")


_BLOCK = re.compile(r"/\*.*?\*/", re.S)
_LINE = re.compile(r"^\s*//.*$", re.M)
_CJK = re.compile(r"[一-鿿]")


def check_no_hardcoded_cjk() -> None:
    """注释里的中文随便写，字面量里的不行 —— 那正是 #97 修掉的 bug。"""
    code = _LINE.sub("", _BLOCK.sub("", SWIFT.read_text(encoding="utf-8")))
    for lineno, line in enumerate(code.splitlines(), 1):
        for literal in re.findall(r'"((?:[^"\\]|\\.)*)"', line):
            if _CJK.search(literal):
                fail(
                    f"GlimWidget.swift 里出现写死的中文字面量 \"{literal}\" —— "
                    f"文案请进 .lproj，用 WidgetCopy 取"
                )


# ─────────────────────────────────────────────── main

def main() -> int:
    if not SWIFT.exists():
        fail(f"找不到 {SWIFT.relative_to(ROOT)}")
        return 1

    strings = {lang: read_strings(lang) for lang in LANGS}
    dicts = {lang: read_stringsdict(lang) for lang in LANGS}

    check_key_parity(strings, ".strings")
    check_key_parity(dicts, ".stringsdict")
    check_no_overlap(strings, dicts)
    check_plural_categories(dicts)
    check_swift_usage(strings[LANGS[0]], set(dicts[LANGS[0]]))
    check_no_hardcoded_cjk()

    if FAILED:
        return 1
    total = len(strings[LANGS[0]]) + len(dicts[LANGS[0]])
    print(
        f"✓ 小组件文案一致："
        f"{len(strings[LANGS[0]])} 条 strings + {len(dicts[LANGS[0]])} 条 plurals，"
        f"{'/'.join(LANGS)} 两份对齐，Swift 侧 {total} 个键取值方式正确"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
