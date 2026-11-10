#!/usr/bin/env python3
"""静态拦住「归档时才会炸」的签名配置问题。

起因（2026-10-21）：Xcode Cloud 一直发 ARCHIVE FAILED 的邮件，根因是
`GlimWidget` 的两份构建配置没有引用 `Configuration/Config.xcconfig`，
于是 `DEVELOPMENT_TEAM = "$(TEAM_ID)"` 展开成空串：

    error: Signing for "GlimWidget" requires a development team.

**CI 查不出这一类问题** —— iOS 作业用 `CODE_SIGNING_ALLOWED=NO`，
跳过的正是 GatherProvisioningInputs 这一步。所以这里用静态检查补上：
凡是会碰签名的构建配置（设了 DEVELOPMENT_TEAM 或 CODE_SIGN_ENTITLEMENTS），
都必须引用那份 xcconfig，否则团队 ID 和包名都会是空的。

这不能替代真归档（`xcodebuild archive -destination 'generic/platform=iOS'`），
只是把最容易漏的那一种挡在合并之前。
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

# Windows 控制台默认 cp1252：打印中文或 "✓" 会 UnicodeEncodeError 直接退出 1
# （CI 在 ubuntu 上无感，只有本地会踩）。与 tools/check_aab_version.py 的处理一致。
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
sys.stderr.reconfigure(encoding="utf-8", errors="replace")

ROOT = Path(__file__).resolve().parent.parent
PBXPROJ = ROOT / "iosApp" / "iosApp.xcodeproj" / "project.pbxproj"
XCCONFIG = ROOT / "iosApp" / "Configuration" / "Config.xcconfig"

# xcconfig 里必须有值的键 —— 空值的症状与「没引用 xcconfig」一模一样
REQUIRED_KEYS = ("TEAM_ID", "BUNDLE_ID")

# 一个 XCBuildConfiguration 块：从 id 行到 `name = X;` 之后的 `};`
BLOCK = re.compile(
    r"\t\t(?P<id>[A-F0-9]{24}) /\* (?P<label>[^*]+) \*/ = \{\n"
    r"\t\t\tisa = XCBuildConfiguration;\n"
    r"(?P<body>.*?)"
    r"\t\t\tname = (?P<name>[^;]+);\n\t\t\};\n",
    re.S,
)

SIGNING_KEYS = ("DEVELOPMENT_TEAM", "CODE_SIGN_ENTITLEMENTS", "CODE_SIGN_IDENTITY")


def main() -> int:
    problems: list[str] = []

    if not PBXPROJ.is_file():
        print(f"✗ 找不到 {PBXPROJ.relative_to(ROOT)}")
        return 1
    if not XCCONFIG.is_file():
        print(f"✗ 找不到 {XCCONFIG.relative_to(ROOT)} —— 团队 ID 与包名都来自这里")
        return 1

    xcconfig = XCCONFIG.read_text(encoding="utf-8")
    for key in REQUIRED_KEYS:
        m = re.search(rf"^{key}\s*=\s*(\S.*)$", xcconfig, re.M)
        if not m or not m.group(1).strip():
            problems.append(f"{XCCONFIG.relative_to(ROOT)} 里 {key} 缺失或为空")

    text = PBXPROJ.read_text(encoding="utf-8")
    blocks = list(BLOCK.finditer(text))
    if not blocks:
        print("✗ 没能从 project.pbxproj 解析出任何 XCBuildConfiguration —— 检查脚本是否过期")
        return 1

    checked = 0
    for b in blocks:
        body = b.group("body")
        touches_signing = any(f"{k} = " in body for k in SIGNING_KEYS)
        if not touches_signing:
            continue
        checked += 1
        if "baseConfigurationReference" not in body:
            problems.append(
                f"构建配置 {b.group('id')} /* {b.group('label')} */ 设了签名相关的键，"
                f"却没有 baseConfigurationReference —— $(TEAM_ID) 会展开成空串，"
                f"归档时报「requires a development team」"
            )

    if problems:
        for p in problems:
            print(f"✗ {p}")
        print("\nXcode 签名配置检查未通过。")
        return 1

    print(f"✓ Xcode 签名配置一致：{checked} 份涉及签名的构建配置都引用了 Config.xcconfig")
    return 0


if __name__ == "__main__":
    sys.exit(main())
