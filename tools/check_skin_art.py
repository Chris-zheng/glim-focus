#!/usr/bin/env python3
"""猫咪美术映射的一致性守卫。

同一只猫在 `SkinArt.kt` 里被写了两遍：

  * `catDisplayImageRes` / `formImageRes` / `skinImageRes`
      → `DrawableResource`，给应用内 Compose 用
  * `catDisplayImageName` / `formImageName` / `skinImageName`
      → 文件名字符串，给小组件用（图要写进 App Group，只能走 `Res.readBytes(path)`）

为什么不能只留一份：`DrawableResource` 取不到自己的文件名（`items` 是 internal
API），而 `Res.readBytes` 只认路径。所以只能并排写两份。

两份漂移**不会编译失败**。症状是桌面上的猫和应用里的那只不是同一只 —— 换了装
的用户尤其明显：应用里是凤凰，小组件里还是幼猫。而这类问题平时拦不住：小组件
在 PR 阶段的 CI 里根本不会被构建，更不会被渲染。

本脚本检查五件事：
  1. 两份皮肤表的 SkinIds 键与图名逐条相同
  2. 两份形态表的分支条件与图名逐条相同、顺序相同
  3. 两份总入口的「幼猫未睁眼」特例一致
  4. 所有引用到的图名在 composeResources/drawable 里真的有文件
  5. drawable 里每张 skin_*.jpg 都被两份表接上了（新加美术忘了接线会红）

退出码非零即失败，CI 会红。
"""
import re
import sys
from pathlib import Path

# Windows 控制台默认 cp1252：打印中文或 "✓" 会 UnicodeEncodeError 直接退出 1
# （CI 在 ubuntu 上无感，只有本地会踩）。与 tools/check_aab_version.py 的处理一致。
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
sys.stderr.reconfigure(encoding="utf-8", errors="replace")

ROOT = Path(__file__).resolve().parent.parent
SKIN_ART = ROOT / "shared/src/commonMain/kotlin/com/chaozheng/glim/ui/skins/SkinArt.kt"
DRAWABLE = ROOT / "shared/src/commonMain/composeResources/drawable"

FAILED = False


def fail(msg: str) -> None:
    print(f"✗ {msg}", file=sys.stderr)
    globals()["FAILED"] = True


# ─────────────────────────────────────────────── 解析

# 一个函数体：从它的 `fun 名字` 开始，到下一个顶层声明（注释块 / 注解 / fun）为止。
def body_of(src: str, name: str) -> str:
    start = re.search(rf"^(?:private )?fun {re.escape(name)}\b", src, re.M)
    if not start:
        fail(f"SkinArt.kt 里找不到 {name}()")
        return ""
    rest = src[start.end():]
    end = re.search(r"^(?:/\*\*|@OptIn|(?:private )?fun )", rest, re.M)
    return rest[: end.start()] if end else rest


def skin_pairs_res(body: str) -> dict:
    """SkinIds.X -> Res.drawable.name"""
    return dict(re.findall(r"SkinIds\.(\w+)\s*->\s*Res\.drawable\.(\w+)", body))


def skin_pairs_name(body: str) -> dict:
    """SkinIds.X -> "name" """
    return dict(re.findall(r'SkinIds\.(\w+)\s*->\s*"(\w+)"', body))


def form_branches_res(body: str) -> list:
    """[(条件, 图名), …]，保留顺序 —— 顺序错了最高形态会掉回幼猫。"""
    return [
        (c.strip(), n)
        for c, n in re.findall(r"^\s*(.+?)\s*->\s*Res\.drawable\.(\w+)", body, re.M)
    ]


def form_branches_name(body: str) -> list:
    return [
        (c.strip(), n)
        for c, n in re.findall(r'^\s*(.+?)\s*->\s*"(\w+)"', body, re.M)
    ]


# ─────────────────────────────────────────────── 检查

def check_skin_tables(src: str) -> set:
    res = skin_pairs_res(body_of(src, "skinImageRes"))
    nam = skin_pairs_name(body_of(src, "skinImageName"))
    if not res:
        fail("skinImageRes 里一条映射都没解析到 —— 脚本的正则跟不上代码了")
    for sid in sorted(set(res) | set(nam)):
        a, b = res.get(sid), nam.get(sid)
        if a is None:
            fail(f"皮肤 {sid}: skinImageName 有 {b!r}，skinImageRes 里缺")
        elif b is None:
            fail(f"皮肤 {sid}: skinImageRes 有 {a}，skinImageName 里缺")
        elif a != b:
            fail(f"皮肤 {sid}: skinImageRes 指向 {a}，skinImageName 指向 {b}")
    return set(res.values()) | set(nam.values())


def check_form_tables(src: str) -> set:
    res = form_branches_res(body_of(src, "formImageRes"))
    nam = form_branches_name(body_of(src, "formImageName"))
    if res != nam:
        fail(
            "formImageRes 与 formImageName 的分支对不上：\n"
            f"    Res : {res}\n"
            f"    Name: {nam}"
        )
    return {n for _, n in res} | {n for _, n in nam}


def check_display_tables(src: str) -> set:
    res = form_branches_res(body_of(src, "catDisplayImageRes"))
    nam = form_branches_name(body_of(src, "catDisplayImageName"))
    # 这两个函数的尾枝一个调 formImageRes、一个调 formImageName，解析不到图名，
    # 所以只比「幼猫未睁眼」这个特例 —— 它是唯一写死图名的分支。
    r = [b for b in res if b[1] == "cat_eyes_closed"]
    n = [b for b in nam if b[1] == "cat_eyes_closed"]
    if not r or not n:
        fail("catDisplayImageRes / catDisplayImageName 里的 cat_eyes_closed 特例缺了一边")
    elif r[0][0] != n[0][0]:
        fail(f"幼猫未睁眼的条件不一致：{r[0][0]!r} vs {n[0][0]!r}")
    return {n_ for _, n_ in res + nam}


def check_files_exist(names: set) -> None:
    for name in sorted(names):
        if not (DRAWABLE / f"{name}.jpg").exists():
            fail(f"{name} 在 SkinArt.kt 里被引用，但 drawable/{name}.jpg 不存在")
        # 小组件读的是紧裁剪的透明分层图（见 SkinArt.kt 的 catWidgetImagePath）：
        # 整版 JPG 填进近乎正方的小组件卡必须裁掉大半，尾巴和前爪会一起没。
        # 名字共用同一张表，所以这里顺着同一批名字把分层图也查一遍 ——
        # 少一张的症状是桌面上那只猫直接消失（readBytes 返回空，静默不画）。
        if not (DRAWABLE / f"layer_{name}.png").exists():
            fail(f"{name} 被小组件引用，但 drawable/layer_{name}.png 不存在")


def check_all_skin_art_wired(mapped: set) -> None:
    """新加了一张 skin_*.jpg 却忘了接进映射表，美术白做了也没人发现。"""
    on_disk = {
        p.stem
        for p in DRAWABLE.glob("skin_*.jpg")
        # -focus 是专注页整幅背景，-playing 是偶遇用的姿态图，都不进展示表
        if not p.stem.endswith(("_focus", "_playing"))
    }
    orphan = sorted(on_disk - mapped)
    if orphan:
        fail(f"drawable 里有图但没接进 SkinArt 的映射表：{orphan}")


# ─────────────────────────────────────────────── main

def main() -> int:
    if not SKIN_ART.exists():
        fail(f"找不到 {SKIN_ART.relative_to(ROOT)}")
        return 1
    src = SKIN_ART.read_text(encoding="utf-8")

    names = set()
    names |= check_skin_tables(src)
    names |= check_form_tables(src)
    names |= check_display_tables(src)
    check_files_exist(names)
    check_all_skin_art_wired(names)

    if FAILED:
        return 1
    print(f"✓ 猫咪美术映射一致：{len(names)} 张展示图，Res / Name 两份表逐条对齐")
    return 0


if __name__ == "__main__":
    sys.exit(main())
