#!/usr/bin/env python3
"""购买标识符的一致性守卫。

这四个字符串同时活在五个地方：RevenueCat 后台、App Store Connect、Play Console、
代码、配置文档。后台那两处只能靠人核对（见 A-3 指引），但**代码与文档**之间的漂移
可以由 CI 拦住 —— 而漂移的症状不是编译失败，是线上「买了没反应」。

本脚本检查三件事：
  1. 代码里除 BillingIds.kt 之外，没有任何文件再出现这些字面量
  2. 配置指引与 Glim+ 文案文档里写的值，与代码一致
  3. StoreKit 配置文件里的商品 ID 与代码一致（供模拟器测试用）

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
SOURCE = ROOT / "shared/src/commonMain/kotlin/com/chaozheng/glim/domain/pro/BillingIds.kt"
DOCS = [
    ROOT / "docs/06-规划与路线/A-3-RevenueCat配置操作指引.md",
    ROOT / "docs/04-发布与运维/Glim+商店与付费墙文案.md",
]
STOREKIT = ROOT / "iosApp/Glim.storekit"

CODE_GLOBS = ["shared/src/**/*.kt", "androidApp/**/*.kt", "iosApp/**/*.swift"]


def fail(msg: str) -> None:
    print(f"✗ {msg}", file=sys.stderr)
    globals()["FAILED"] = True


FAILED = False


def parse_ids() -> dict:
    text = SOURCE.read_text(encoding="utf-8")
    ids = {}
    for key in ("ENTITLEMENT", "PRODUCT_ID", "OFFERING", "PACKAGE"):
        m = re.search(rf'const val {key} = "(.+?)"', text)
        if not m:
            fail(f"BillingIds.kt 里找不到 {key}")
            continue
        ids[key] = m.group(1).replace("\\$", "$")
    return ids


def check_no_duplicates(ids: dict) -> None:
    """除唯一真源外，代码里不许再出现这些字面量。"""
    literals = {ids["ENTITLEMENT"], ids["PRODUCT_ID"]}  # offering/package 太通用，不做此检查
    for pattern in CODE_GLOBS:
        for path in ROOT.glob(pattern):
            if path == SOURCE or "/build/" in str(path):
                continue
            text = path.read_text(encoding="utf-8", errors="ignore")
            for lit in literals:
                if f'"{lit}"' in text:
                    rel = path.relative_to(ROOT)
                    fail(f"{rel} 硬编码了 \"{lit}\" —— 应引用 BillingIds")


def check_docs(ids: dict) -> None:
    for doc in DOCS:
        if not doc.exists():
            fail(f"找不到文档 {doc.relative_to(ROOT)}")
            continue
        text = doc.read_text(encoding="utf-8")
        for key in ("ENTITLEMENT", "PRODUCT_ID"):
            if ids[key] not in text:
                fail(f"{doc.name} 里没有出现 {ids[key]}（代码与文档可能已漂移）")


def check_storekit(ids: dict) -> None:
    if not STOREKIT.exists():
        return  # 可选文件
    text = STOREKIT.read_text(encoding="utf-8")
    if ids["PRODUCT_ID"] not in text:
        fail(f"Glim.storekit 里的商品 ID 与代码不一致（应为 {ids['PRODUCT_ID']}）")


def main() -> int:
    if not SOURCE.exists():
        print(f"✗ 找不到 {SOURCE}", file=sys.stderr)
        return 1
    ids = parse_ids()
    check_no_duplicates(ids)
    check_docs(ids)
    check_storekit(ids)
    if FAILED:
        print("\n购买标识符一致性检查未通过。", file=sys.stderr)
        return 1
    print("✓ 购买标识符一致：" + "  ".join(f"{k}={v}" for k, v in ids.items()))
    return 0


if __name__ == "__main__":
    sys.exit(main())
