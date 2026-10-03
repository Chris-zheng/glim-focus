# -*- coding: utf-8 -*-
"""生成官网下载区的二维码（SVG）。

**直接指向商店**（2026-09-21 改）：
原先指向自家的 /dl，好处是上架当天只改 web/worker/index.js 的 LIVE 开关、
二维码本身不用重做；代价是扫码要先经 glim-app.online 跳一次，
而国内网络访问自家域名可能慢甚至不通 —— 那样即使商店正常也扫不出来。
下载二维码的使命就是「扫了就到商店」，所以这里改成直接编码商店地址，
把这一层依赖去掉。地址将来若变（例如换 App ID），需重跑本脚本并重新印制。

用法：
    python web/tools/gen_qr.py        # → web/public/assets/qr-{ios,android}.svg
"""
import os
import segno

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "web/public/assets")

# 与站点的墨色一致（--ink #3A3630），不用纯黑，避免在米色纸底上显得突兀
DARK = "#3A3630"

TARGETS = {
    "qr-ios.svg": "https://apps.apple.com/app/id6803034794",
    "qr-android.svg": "https://play.google.com/store/apps/details?id=com.chaozheng.glim",
}

for name, url in TARGETS.items():
    path = os.path.join(OUT, name)
    # error='m'：15% 容错，够应付印刷和屏幕拍摄；再高会让码变密
    segno.make(url, error="m").save(path, scale=8, border=2, dark=DARK, light=None)
    print("wrote %s  ->  %s" % (path, url))
