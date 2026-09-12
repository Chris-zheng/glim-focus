# -*- coding: utf-8 -*-
"""生成官网下载区的二维码（SVG）。

二维码指向**自家的 /dl**，不是商店链接 —— 这样图只需要生成一次：
上架当天只改 web/worker/index.js 里的 LIVE 开关，二维码本身永远不用重做，
印进小红书配图、海报、名片都不怕。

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
    "qr-ios.svg": "https://glim-app.online/dl/ios",
    "qr-android.svg": "https://glim-app.online/dl/android",
}

for name, url in TARGETS.items():
    path = os.path.join(OUT, name)
    # error='m'：15% 容错，够应付印刷和屏幕拍摄；再高会让码变密
    segno.make(url, error="m").save(path, scale=8, border=2, dark=DARK, light=None)
    print("wrote %s  →  %s" % (path, url))
