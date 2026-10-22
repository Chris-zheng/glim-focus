#!/usr/bin/env python3
"""直接以服务账号身份调 Google Play Developer API，确认权限到底对不对。

**为什么需要这个**：RevenueCat 的 Credentials Validation 把 Google 返回的
各种原因统一折叠成一句 `The caller does not have permission`，而真实原因至少有四种
（项目没链接 / 账号没邀请 / 权限没勾齐 / 还在 36 小时传播窗口里），
处理方式完全不同。症状一样，只能靠猜。

这个脚本绕开 RevenueCat，用同一把密钥直接打两个 androidpublisher 端点，
把 Google 的**原始错误**（含 `reason` 字段）打出来 —— 那里面才有答案。

在 **Google Cloud Shell** 里跑（`revenuecat-key.json` 就在那儿，依赖也都预装好了）：

    python3 check_play_service_account.py                      # 用默认路径与包名
    python3 check_play_service_account.py <key.json> <包名>

脚本只读密钥文件，不上传、不打印私钥内容。
"""
from __future__ import annotations

import json
import sys

KEY_DEFAULT = "revenuecat-key.json"
PACKAGE_DEFAULT = "com.chaozheng.glim"
SCOPE = "https://www.googleapis.com/auth/androidpublisher"

# 两个端点分别对应 RevenueCat 那两项检查，缺的权限也不同
ENDPOINTS = [
    (
        "inappproducts",
        "读一次性商品目录",
        'RevenueCat 的「Can read the Google Play in-app product catalog」；'
        '需要「View app information and download bulk reports (read-only)」',
        "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/{pkg}/inappproducts",
    ),
    (
        "subscriptions",
        "读订阅目录",
        'RevenueCat 的「Can read the Google Play subscription catalog and base plans」；'
        '需要「View financial data, orders, and cancellation survey responses」',
        "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/{pkg}/subscriptions",
    ),
]

# Google 的 reason → 该怎么办
VERDICTS = {
    "projectNotLinked": (
        "❗ Cloud 项目没有链接到 Play 开发者账号",
        "Play Console → Setup → API access → 链接这个 Cloud 项目。"
        "光邀请服务账号不够，项目本身也要链接。",
    ),
    "permissionDenied": (
        "❗ 账号权限不足（或邀请还没生效）",
        "Play Console → Users and permissions 查三件事："
        "① 邮箱等于 JSON 的 client_email；② App permissions 里加了这个 app；"
        "③ Account permissions 四项全勾。都确认无误才是 36 小时传播窗口。",
    ),
    "forbidden": (
        "❗ 被拒绝，原因未细分",
        "按 permissionDenied 那三件事逐项核；仍然如此就是传播窗口。",
    ),
}


def verdict_for(payload: dict) -> tuple[str, str] | None:
    err = payload.get("error", {})
    for item in err.get("errors", []) or []:
        reason = item.get("reason")
        if reason in VERDICTS:
            return VERDICTS[reason]
    status = err.get("status")
    if status == "PERMISSION_DENIED":
        return VERDICTS["permissionDenied"]
    return None


def main() -> int:
    key_path = sys.argv[1] if len(sys.argv) > 1 else KEY_DEFAULT
    package = sys.argv[2] if len(sys.argv) > 2 else PACKAGE_DEFAULT

    try:
        info = json.load(open(key_path, encoding="utf-8"))
    except FileNotFoundError:
        print(f"✗ 找不到 {key_path} —— 先按 A-3 §3.2 生成，或把路径作为第一个参数传进来")
        return 1

    # 这两个字段都不是机密：邮箱本来就要填进 Play Console
    print(f"服务账号   : {info.get('client_email')}")
    print(f"Cloud 项目 : {info.get('project_id')}")
    print(f"目标包名   : {package}")
    print()

    try:
        from google.auth.transport.requests import AuthorizedSession
        from google.oauth2 import service_account
    except ImportError:
        print("✗ 缺 google-auth。Cloud Shell 里本来就有；本机跑的话："
              "pip install google-auth requests")
        return 1

    creds = service_account.Credentials.from_service_account_file(key_path, scopes=[SCOPE])
    session = AuthorizedSession(creds)

    failures = 0
    for name, what, maps_to, url in ENDPOINTS:
        resp = session.get(url.format(pkg=package))
        print(f"── {name}（{what}）→ HTTP {resp.status_code}")
        print(f"   对应：{maps_to}")
        if resp.status_code == 200:
            print("   ✓ 通过")
        else:
            failures += 1
            try:
                payload = resp.json()
            except ValueError:
                print(f"   原始响应：{resp.text[:400]}")
                payload = {}
            message = payload.get("error", {}).get("message")
            if message:
                print(f"   Google 说：{message}")
            hit = verdict_for(payload)
            if hit:
                print(f"   {hit[0]}")
                print(f"   → {hit[1]}")
            else:
                print(f"   原始错误：{json.dumps(payload, ensure_ascii=False)[:500]}")
        print()

    if failures == 0:
        print("两个端点都通 —— 权限是对的。")
        print("RevenueCat 那边仍报 invalid，就只剩传播窗口（最多 36 小时），")
        print("**不要重新上传 JSON**：重传不重置等待，只会让你搞不清后台里是哪一份。")
    else:
        print(f"{failures}/{len(ENDPOINTS)} 个端点失败 —— 按上面的处理建议改，改完再跑本脚本。")
        print("两个端点都通了之后，再去 RevenueCat 点 Check credentials。")
    return 0


if __name__ == "__main__":
    sys.exit(main())
