#!/usr/bin/env python3
"""从一张方形母图切出两端的图标，并把安全区算死。

起因（2026-11-01）：品牌改版的第 5 版草稿，主体最远点落在画布半边的
**71.5%**，而 Android 自适应图标的圆形遮罩只留到 66.7%
（`mipmap-anydpi-v26/ic_launcher.xml` 的注释里记着这条线）。
肉眼看不出来 —— 要到装上手机、系统给图标套圆遮罩时才发现尾巴尖被削了。

两端的判据不一样，所以不能共用一张导出：

* **iOS** 满幅方图，系统套的是 squircle，主体按原大小不缩；
* **Android** 前景层必须留出 1/3 的余量，主体缩进中心 66%。

另外导一张 **Play 商店列表图标（512×512）**：它不在安装包里，要在 Play Console
「商店设置 → 应用图标」单独上传，换图标时最容易漏。Play 自己切圆角，所以这里出的
必须是**不透明、直角**的方图 —— 带 alpha 会被拒。

把"主体"定心用的是**最小包围圆**，不是 bbox 中心 —— 尾巴在左、脸在右，
bbox 中心会偏，按它缩放要多缩 7 个点。

用法：
    python3 tools/make_app_icons.py <母图.png> [输出目录]

母图要求：正方形、≥2048、满幅背景色、无圆角、无 alpha。
"""
from __future__ import annotations

import sys
from pathlib import Path

# Windows 控制台默认 cp1252：打印中文会 UnicodeEncodeError 直接退出 1
# （CI 在 ubuntu 上无感，只有本地会踩）。与 tools/check_aab_version.py 的处理一致。
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
sys.stderr.reconfigure(encoding="utf-8", errors="replace")

try:
    import numpy as np
    from PIL import Image
except ImportError:  # pragma: no cover
    sys.exit("需要 numpy 与 Pillow：python3 -m pip install numpy pillow")

TARGET = 1024          # 两端的导出边长
STORE = 512            # Play 商店列表图标
SAFE = 0.66            # Android 前景层的安全区（遮罩 66.7%，留一点余量）
MASK = 0.667           # 圆形遮罩


def _background(a: np.ndarray) -> np.ndarray:
    """背景色取四角的中位 —— 母图是满幅平涂，四角一定是背景。"""
    corners = np.concatenate([
        a[:40, :40].reshape(-1, 3), a[:40, -40:].reshape(-1, 3),
        a[-40:, :40].reshape(-1, 3), a[-40:, -40:].reshape(-1, 3),
    ])
    return np.median(corners, 0)


def _min_enclosing_circle(pts: np.ndarray) -> tuple[np.ndarray, float]:
    """Badoiu–Clarkson 迭代。比 bbox 中心准，缩放比能省好几个点。"""
    c = pts.mean(0)
    for i in range(1, 4001):
        far = pts[np.argmax(((pts - c) ** 2).sum(1))]
        c = c + (far - c) / (i + 1)
    return c, float(np.sqrt(((pts - c) ** 2).sum(1)).max())


def main() -> int:
    if len(sys.argv) < 2:
        print(__doc__)
        return 2
    src = Path(sys.argv[1])
    out = Path(sys.argv[2]) if len(sys.argv) > 2 else src.parent / "icons"
    out.mkdir(parents=True, exist_ok=True)

    im = Image.open(src).convert("RGB")
    if im.width != im.height:
        print(f"✗ 母图不是正方形：{im.size}")
        return 1
    if im.width < 1024:
        print(f"✗ 母图太小：{im.size}，至少 1024")
        return 1

    a = np.asarray(im).astype(float)
    W = im.width
    bg = _background(a)
    print("背景 #%02X%02X%02X" % tuple(int(v) for v in bg))

    dist = np.abs(a - bg).sum(2)
    alpha = np.clip((dist - 20) / 60.0, 0, 1)      # 软边，别把抗锯齿切成锯齿
    ys, xs = np.nonzero(dist > 60)
    if len(ys) == 0:
        print("✗ 整张都是背景色，没找到主体")
        return 1
    center, radius = _min_enclosing_circle(np.stack([xs, ys], 1).astype(float))
    print("主体最小包围圆  心(%.1f%%, %.1f%%)  半径 %.1f%%"
          % (center[0] / W * 100, center[1] / W * 100, radius / (W / 2) * 100))

    # ── iOS：满幅、不缩、无 alpha
    im.resize((TARGET, TARGET), Image.LANCZOS).save(out / "app-icon-1024.png")

    # ── Play 商店列表图标：满幅、不透明、直角（Play 会自己切圆角；带 alpha 会被拒）
    im.resize((STORE, STORE), Image.LANCZOS).convert("RGB").save(
        out / "store-icon-512.png", optimize=True)

    # ── Android：主体缩进中心 66%，笔尖负形真的透空
    scale = (SAFE * TARGET / 2) / radius
    print("Android 前景层缩放 ×%.3f（%.1f%% → %.1f%%）"
          % (scale, radius / (W / 2) * 100, SAFE * 100))

    rgba = Image.fromarray(np.dstack([a, alpha * 255]).astype(np.uint8))
    nw = int(round(W * scale))
    rgba = rgba.resize((nw, nw), Image.LANCZOS)
    off = (int(round(TARGET / 2 - center[0] * scale)),
           int(round(TARGET / 2 - center[1] * scale)))

    fg = Image.new("RGBA", (TARGET, TARGET), (0, 0, 0, 0))
    fg.paste(rgba, off, rgba)
    fg.save(out / "ic_launcher_fg.png")

    Image.new("RGB", (TARGET, TARGET),
              tuple(int(v) for v in bg)).save(out / "ic_launcher_bg.png")

    # 单色层：整只猫压成纯白，项圈一并并进去（主题图标只有一个颜色）
    mono = np.zeros((W, W, 4), np.uint8)
    mono[..., :3] = 255
    mono[..., 3] = (alpha * 255).astype(np.uint8)
    m = Image.fromarray(mono).resize((nw, nw), Image.LANCZOS)
    mo = Image.new("RGBA", (TARGET, TARGET), (0, 0, 0, 0))
    mo.paste(m, off, m)
    mo.save(out / "ic_launcher_monochrome.png")

    # ── 复验：这一步才是这个脚本存在的理由
    fa = np.asarray(fg)[..., 3]
    fy, fx = np.nonzero(fa > 30)
    r2 = np.sqrt((fx - TARGET / 2) ** 2 + (fy - TARGET / 2) ** 2).max() / (TARGET / 2)
    ok = r2 <= MASK
    print("复验 前景层最远半径 %.1f%%（遮罩 %.1f%%）→ %s"
          % (r2 * 100, MASK * 100, "不被裁切" if ok else "仍会被切"))
    print("写出 " + ", ".join(sorted(p.name for p in out.glob("*.png"))))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
