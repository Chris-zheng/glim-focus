#!/usr/bin/env python3
"""App Store creative assets（产品页 header / 搜索结果 / Universal）。

iOS 27 起 App Store Connect 收一组「creative assets」，投在三个位置上。规格与
**精确到像素的艺术安全区**出自 Apple 的规格页，不是估的：
https://developer.apple.com/help/app-store-connect/reference/app-information/creative-assets-specifications/

    产品页 header  21:9  3840×1646   安全区 1646×661  @ (1097, 493)   .png
    搜索结果       3:2   1920×1280 ~ 3840×2560
                                    安全区 2168×1030 @ (836, 765)    .png/.jpg
    Universal      16:9  5244×2950   安全区 1402×962  @ (1921, 660)   .png
                   （一张顶两个位用）

Apple 把画面分成两层，这是本脚本排版的全部依据：

    Art Safe Area —— 关键角色必须整个落在里面，小屏和横竖屏切换都不会被裁
    Auxiliary Art Area —— 氛围与背景铺满整张画布，给上下文、不抢主体

**安全区比直觉小得多**：Universal 那张只有画布的 27% 宽 × 33% 高，而且偏上
（上留 660、下留 1328）。所以主体是「一只猫占三分之一画高」，不是「三只猫顶满画面」——
后者在小尺寸上会把两边的猫直接切掉。Apple 对 header 的说法也是
「focus on a single, clear idea，视觉拥挤会稀释效果」，所以这里只放一只。

其它硬性约束：
* 不能带 alpha 通道（规格页明写）
* header 与 Universal 只收 .png
* 不放价格、折扣、网址、版权符号，不放别家平台的 logo，不放 Apple 的奖项标识
* 素材要满足 4+ 分级
* 真机效果以 ASC 的 Preview 为准 —— 它能按机型和横竖屏预览

没做但可以做的：Apple 允许放一句短文案（必须给所有支持的语言都本地化）。
这里一个字都没放 —— 本来就是走安静路线的 app，而且少一处要跟着改的东西。

用法：
    python3 compose_promo_art.py [输出目录]            # 默认 artwork/store/promo
    python3 compose_promo_art.py [输出目录] --guides   # 另出一套画着安全区的校对图
"""

from __future__ import annotations

import os
import sys

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageOps

# ── 品牌色（取自 shared/.../design/Tokens.kt 的 LightColors）────────────────────
PAPER = (0xF2, 0xEA, 0xDF)
PAPER_DEEP = (0xE8, 0xDD, 0xCD)
GLOW = (0xFF, 0xC9, 0x78)
ACCENT = (0xD9, 0x95, 0x5F)

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.normpath(os.path.join(HERE, "..", ".."))  # 仓库根

# 主角。只用一只 —— 见文件头：安全区放不下三只，Apple 也要「一个清楚的点子」。
HERO = "artwork/50-scholar.jpg"
# 背景那间房。用的是原画，不是游戏内渲染 —— 它只负责虚焦的色块与明暗
ROOM = "artwork/rooms/room_sunlit_day.jpg"
# 这张原画里地板大约从 72% 高处开始。对齐用，改房间就要重新量
ROOM_HORIZON = 0.72

# 画布与安全区，逐项抄自 Apple 规格页：(画布宽, 画布高, 安全区宽, 安全区高, 安全区左, 安全区上)
PLACEMENTS = {
    "universal_5244x2950": (5244, 2950, 1402, 962, 1921, 660),
    "header_3840x1646": (3840, 1646, 1646, 661, 1097, 493),
    "search_3840x2560": (3840, 2560, 2168, 1030, 836, 765),
    # 搜索位的下限尺寸。安全区按比例缩一半 —— Apple 只给了上限那一组数
    "search_1920x1280": (1920, 1280, 1084, 515, 418, 382),
}


# ── 背景 ───────────────────────────────────────────────────────────────────────
def paper_canvas(w: int, h: int) -> Image.Image:
    """最底层：一张宣纸。上浅下深，像被侧光照着。"""
    yy = np.mgrid[0:h, 0:w][0].astype(np.float32) / h
    base = np.zeros((h, w, 3), np.float32)
    for c in range(3):
        base[..., c] = PAPER[c] + (PAPER_DEEP[c] - PAPER[c]) * (yy ** 1.4)
    return Image.fromarray(base.astype(np.uint8), "RGB").convert("RGBA")


def light_and_floor(
    canvas: Image.Image, glow_at: float, glow_y: float, floor_y: float
) -> None:
    """房间铺完之后再打光、压地面。

    顺序很要紧：先打光再铺房间，光会被房间盖掉 —— 第一版就是这么画的，
    结果是一张平均亮度均匀的糊图。
    """
    w, h = canvas.size
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    nx, ny = xx / w, yy / h
    base = np.asarray(canvas.convert("RGB"), np.float32)

    # 主体背后的一团暖光
    d = ((nx - glow_at) / 0.40) ** 2 + ((ny - glow_y) / 0.28) ** 2
    halo = np.exp(-d * 1.7)[..., None]
    base = base * (1 - halo * 0.40) + np.array(GLOW, np.float32) * halo * 0.40

    # 地面：不铺色块，只往下压一点明度做纵深。房间原画自己带地板，
    # 盖掉它等于把唯一的环境信息抹平
    base *= (1 - np.clip((ny - floor_y) * 0.34, 0, 0.14))[..., None]

    # 纸纹 + 暗角
    rng = np.random.default_rng(31)
    small = rng.normal(0, 1, (max(h // 8, 2), max(w // 8, 2))).astype(np.float32)
    grain = np.asarray(Image.fromarray(small, "F").resize((w, h), Image.BICUBIC))[..., None]
    base += grain * 3.0
    vig = 1 - 0.16 * (((nx - 0.5) * 2) ** 2 + ((ny - 0.5) * 2) ** 2)
    base *= np.clip(vig, 0, 1)[..., None]

    canvas.paste(
        Image.fromarray(np.clip(base, 0, 255).astype(np.uint8), "RGB").convert("RGBA"),
        (0, 0),
    )


def room_wash(
    canvas: Image.Image,
    room: str,
    strength: float = 0.58,
    src_horizon: float = ROOM_HORIZON,
    dst_horizon: float = 0.55,
) -> None:
    """把一间房的水彩原画化成背景虚焦。

    安全区只占三成，剩下七成若只有一张渐变纸，画面会空得像出错。Apple 要的恰恰是
    「氛围与背景铺满整张画布」。房间原画只有 756×1344，直接拉到 5244 宽会糊 ——
    所以**故意**把它当虚焦背景用：先按画布比例裁，再高斯模糊到认不出笔触，
    只留下色块与明暗。糊过之后，放大带来的软，反而成了景深。
    """
    w, h = canvas.size
    src = Image.open(os.path.join(ART, room)).convert("RGB")

    scale = max(w / src.width, h / src.height)
    src = src.resize((int(src.width * scale) + 1, int(src.height * scale) + 1), Image.LANCZOS)
    # 关键：把房间自己的地平线对到安全区下沿，猫才真的站在这间屋的地板上。
    # 不对齐的话，只能在下半张画一块奶油色的「桌面」把房间盖掉 —— 试过，
    # 那是一大片平的米色，比空着还难看
    x0 = (src.width - w) // 2
    y0 = int(src.height * src_horizon - h * dst_horizon)
    y0 = max(0, min(y0, src.height - h))
    src = src.crop((x0, y0, x0 + w, y0 + h)).filter(
        ImageFilter.GaussianBlur(max(w * 0.006, 6))
    )

    base = np.asarray(canvas.convert("RGB"), np.float32)
    over = np.asarray(src, np.float32)
    # 往宣纸色上提一提，别让房间的灰压住主体
    over = over * 0.78 + np.array(PAPER, np.float32) * 0.22
    out = base * (1 - strength) + over * strength
    canvas.paste(Image.fromarray(out.astype(np.uint8), "RGB").convert("RGBA"), (0, 0))


def ground_shadow(canvas: Image.Image, cx: int, cy: int, width: int) -> None:
    """主体脚下往观者方向拖一道长软影，把它钉在台面上。"""
    w, h = canvas.size
    rx, ry = width * 0.62, width * 0.10
    x0, x1 = int(max(cx - rx * 2.4, 0)), int(min(cx + rx * 2.4, w))
    y0, y1 = int(max(cy - ry * 2.4, 0)), int(min(cy + ry * 3.4, h))
    if x1 <= x0 or y1 <= y0:
        return
    yy, xx = np.mgrid[y0:y1, x0:x1].astype(np.float32)
    g = np.exp(-(((xx - cx) / rx) ** 2 + ((yy - cy) / ry) ** 2)) * 0.34
    patch = np.asarray(canvas.crop((x0, y0, x1, y1)).convert("RGB"), np.float32)
    shade = np.array((0x8C, 0x6B, 0x47), np.float32)
    out = patch * (1 - g[..., None]) + shade * g[..., None]
    canvas.paste(Image.fromarray(out.astype(np.uint8), "RGB").convert("RGBA"), (x0, y0))


def sparkles(canvas: Image.Image, seed: int, count: int, band=(0.18, 0.82),
             spread: float = 0.34, center: float = 0.5) -> None:
    """撒一小把暖金光点 —— 是蒲公英绒毛的意思（app 图标就是猫伸爪够蒲公英），
    不是雪。数量压到十几颗：多了就从「有光」变成「有噪点」。
    只落在中央横带里，21:9 裁切后不会只剩半颗。"""
    w, h = canvas.size
    rng = np.random.default_rng(seed)
    px = np.zeros((h, w, 3), np.float32)
    for _ in range(count):
        cx = np.clip(rng.normal(center, spread), 0.04, 0.96) * w
        cy = rng.uniform(*band) * h
        r = rng.uniform(w * 0.0012, w * 0.0034)
        inten = rng.uniform(0.30, 0.85)
        x0, x1 = int(max(cx - r * 5, 0)), int(min(cx + r * 5, w))
        y0, y1 = int(max(cy - r * 5, 0)), int(min(cy + r * 5, h))
        if x1 <= x0 or y1 <= y0:
            continue
        yy, xx = np.mgrid[y0:y1, x0:x1].astype(np.float32)
        g = np.exp(-(((xx - cx) ** 2 + (yy - cy) ** 2) / (2 * r * r)))
        px[y0:y1, x0:x1] += g[..., None] * np.array(GLOW, np.float32) * inten
    layer = Image.fromarray(np.clip(px, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    canvas.paste(ImageChops.add(canvas.convert("RGB"), layer.convert("RGB")).convert("RGBA"), (0, 0))


# ── 主体 ───────────────────────────────────────────────────────────────────────
def _keep_big_blobs(mask: Image.Image, keep_ratio: float = 0.03) -> Image.Image:
    """只留下大块连通域。

    原画顶上常有一抹极淡的粉色晕（见任意一张 3072×5504 原画的上缘），深过纸纹、
    浅过猫毛，阈值切不干净。但它和猫不相连，按面积一筛就掉了 —— 不筛的话，
    「猫的上边界」会被它顶到纸顶，贴图时猫就浮在半空。

    门槛取 3%：大到泡泡、毛球这类小道具留得住（它们是画面里的灵气），
    小到纸上的脏点和那抹粉晕留不住。
    """
    work = mask.copy()
    sizes = []
    for marker in range(1, 200):
        rest = np.argwhere(np.asarray(work) == 255)
        if len(rest) == 0:
            break
        y, x = rest[0]
        ImageDraw.floodfill(work, (int(x), int(y)), marker)
        sizes.append((int((np.asarray(work) == marker).sum()), marker))
    if not sizes:
        return mask
    biggest = max(s for s, _ in sizes)
    keep = {mk for sz, mk in sizes if sz >= biggest * keep_ratio}
    a = np.asarray(work)
    return Image.fromarray(
        (np.isin(a, list(keep)) * 255).astype(np.uint8), "L"
    )


def subject(path: str, target_h: int) -> Image.Image:
    """从原画里取出猫，连同柔边 alpha（含它脚下那团淡影 —— 不另画影子）。

    原画是画在宣纸上的整版画。**不能按深浅直接定 alpha**：量过一张图的空白角落，
    纸纹本身的「墨量」95% 分位就有 20、最大到 107，和浅色毛的深度重叠 ——
    按阈值切会在背景里切出一地雪花，而先膨胀再洪水填充的话，那些雪花会连成一道墙，
    把填充挡在外面，于是整个 bbox 被判成实体，贴上去就是一个比宣纸更白的矩形。

    办法是按**空间尺度**分，不按深浅分：

    1. 白点归一，背景提到纯白
    2. 墨量图降到 1/8 分辨率 —— 纸纹是高频，一平均就没了；猫是大片连通区域，还在
    3. 在小图上取阈值、洪水填充补空洞（浅色毛、白肚皮不会被打成半透明），再插值放大
    4. 另取一层「中值滤波后仍然很深」的细节 alpha，把胡须这种一降采样就没的细线捞回来
    """
    im = Image.open(os.path.join(ART, path)).convert("RGB")
    a = np.asarray(im, np.float32)

    lum = a.mean(axis=2)
    white = np.percentile(lum, 99.0)
    a = np.clip(a * (255.0 / max(white, 1.0)), 0, 255)
    ink_img = Image.fromarray(
        np.clip(255.0 - a.mean(axis=2), 0, 255).astype(np.uint8), "L"
    )

    # ① 低频：缩到 1/8 找身体
    sw, sh = max(im.width // 8, 8), max(im.height // 8, 8)
    small = np.asarray(ink_img.resize((sw, sh), Image.BOX), np.float32)

    # 阈值按每张图自己的背景定，不能写死：各张原画的宣纸深浅与噪点并不一致
    # （10-orange-cat-playing 的底就比 50-scholar 脏得多）。取四边一圈当背景样本
    # —— 猫不会画到纸边上 —— 再从它的 95 分位往上抬一点。写死 12 的话，底脏的那几张
    # 会把大片背景判成身体，洪水填充一补，就贴出一个发白的方块。
    ring = np.concatenate(
        [small[:2].ravel(), small[-2:].ravel(), small[:, :2].ravel(), small[:, -2:].ravel()]
    )
    # 上限 30 是硬的：深色原画（铜褐、墨黑那几款）的 70 分位本身就很高，
    # 不封顶会把猫身上的浅色大片也判成背景 —— 洞一旦通到画外，填洞就补不回来，
    # 出来是一只被掏空的猫
    thr = min(
        max(
            float(np.median(ring)) + 18.0,
            float(np.percentile(small, 70)) + 12.0,
            22.0,
        ),
        30.0,
    )
    body = Image.fromarray(((small > thr) * 255).astype(np.uint8), "L")
    body = body.filter(ImageFilter.MinFilter(3)).filter(ImageFilter.MaxFilter(3))  # 开：去孤点
    body = body.filter(ImageFilter.MaxFilter(3)).filter(ImageFilter.MinFilter(3))  # 闭：补断口
    body = _keep_big_blobs(body)

    framed = ImageOps.expand(body, border=2, fill=0)
    ImageDraw.floodfill(framed, (0, 0), 128)
    outside = np.asarray(framed)[2:-2, 2:-2] == 128
    filled = Image.fromarray(((~outside) * 255).astype(np.uint8), "L")
    filled = filled.filter(ImageFilter.GaussianBlur(0.8))
    body_alpha = np.asarray(
        filled.resize((im.width, im.height), Image.BICUBIC), np.float32
    ) / 255.0

    # ② 高频：中值滤波杀掉纸上的孤立脏点，留下胡须这类细线。
    #    再用「身体外扩一圈」当闸门 —— 中值滤波漏网的脏点只要离猫远，就不算数。
    #    外扩取 5 个低频像素（≈原图 40px），刚好够胡须伸出去。
    gate = body.filter(ImageFilter.MaxFilter(5))
    gate_full = np.asarray(
        gate.filter(ImageFilter.GaussianBlur(1.0)).resize(
            (im.width, im.height), Image.BICUBIC
        ),
        np.float32,
    ) / 255.0
    detail = np.asarray(ink_img.filter(ImageFilter.MedianFilter(9)), np.float32)
    detail_alpha = np.clip((detail - 85.0) / 40.0, 0, 1) * (gate_full > 0.15)

    alpha = np.clip(np.maximum(body_alpha, detail_alpha), 0, 1)

    # 原画最外圈常有扫描脏点。猫不会画到纸边，整圈抹掉 —— 留着的话它们会撑大
    # 视觉边界，猫就被顶到影子上方去了
    mx, my = int(im.width * 0.02), int(im.height * 0.02)
    alpha[:my] = alpha[-my:] = 0
    alpha[:, :mx] = alpha[:, -mx:] = 0

    # 视觉边界：按行/列覆盖率裁，不用极值 —— 极值会把一两笔几乎看不见的淡痕也算进来，
    # 于是「猫底」比真实脚底低一截，贴上去就成了猫浮在影子上方
    cov = alpha > 0.25
    row, col = cov.sum(axis=1), cov.sum(axis=0)
    if row.max() == 0:
        return Image.new("RGBA", (target_h, target_h), (0, 0, 0, 0))
    ry = np.where(row > row.max() * 0.01)[0]
    rx = np.where(col > col.max() * 0.01)[0]
    pad = int(im.height * 0.004)
    box = (
        max(int(rx[0]) - pad, 0),
        max(int(ry[0]) - pad, 0),
        min(int(rx[-1]) + pad, im.width),
        min(int(ry[-1]) + pad, im.height),
    )

    rgb = Image.fromarray(a.astype(np.uint8), "RGB").crop(box)
    mask = Image.fromarray((alpha * 255).astype(np.uint8), "L").crop(box)
    cut = Image.merge("RGBA", (*rgb.split(), mask))

    w = max(int(cut.width * target_h / cut.height), 1)
    return cut.resize((w, target_h), Image.LANCZOS)


def paste_subject(canvas: Image.Image, sub: Image.Image, cx: int, cy: int) -> None:
    canvas.alpha_composite(sub, (cx - sub.width // 2, cy - sub.height // 2))


# ── 排版 ───────────────────────────────────────────────────────────────────────
def compose(name: str, spec: tuple[int, int, int, int, int, int]) -> Image.Image:
    """氛围铺满整张，关键主体严格落在安全区内。"""
    w, h, sw, sh, sx, sy = spec
    cx = sx + sw // 2
    glow_at = cx / w
    glow_y = (sy + sh * 0.55) / h

    canvas = paper_canvas(w, h)
    room_wash(canvas, ROOM, dst_horizon=(sy + sh) / h)
    light_and_floor(canvas, glow_at=glow_at, glow_y=glow_y, floor_y=(sy + sh) / h)

    # 光点属于 Auxiliary 层，可以铺出安全区；但别撒到画边，裁切时会只剩半颗
    sparkles(
        canvas,
        seed=11,
        count=22,
        band=(max(sy / h - 0.14, 0.04), (sy + sh * 0.85) / h),
        spread=sw / w * 1.25,
        center=glow_at,
    )

    # 主体：先按安全区高度缩，宽超了再按宽度缩。两边都不许越界
    sub = subject(HERO, sh)
    if sub.width > sw:
        sub = sub.resize((sw, max(int(sub.height * sw / sub.width), 1)), Image.LANCZOS)

    left = cx - sub.width // 2
    top = sy + sh - sub.height  # 底边贴安全区下沿，也就是台面线
    ground_shadow(canvas, cx, sy + sh, sub.width)
    canvas.alpha_composite(sub, (left, top))

    # 断言胜过肉眼：越界就不要出图了
    assert left >= sx and left + sub.width <= sx + sw, f"{name}: 主体横向越界"
    assert top >= sy and top + sub.height <= sy + sh, f"{name}: 主体纵向越界"

    return canvas


def with_guides(img: Image.Image, spec: tuple[int, int, int, int, int, int]) -> Image.Image:
    """校对图：把安全区画出来。只用来看，不要上传。"""
    w, h, sw, sh, sx, sy = spec
    out = img.convert("RGB").copy()
    d = ImageDraw.Draw(out)
    d.rectangle([sx, sy, sx + sw, sy + sh], outline=(0xD9, 0x33, 0x33), width=max(w // 500, 3))
    d.line([(w // 2, 0), (w // 2, h)], fill=(0x33, 0x99, 0xD9), width=max(w // 1200, 2))
    return out


def main() -> None:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    guides = "--guides" in sys.argv
    out_dir = args[0] if args else os.path.join(HERE, "promo")
    os.makedirs(out_dir, exist_ok=True)

    for name, spec in PLACEMENTS.items():
        img = compose(name, spec)
        flat = img.convert("RGB")  # 规格页明写：不能带 alpha
        flat.save(os.path.join(out_dir, f"{name}.png"), "PNG")
        print(f"  {name}.png  {spec[0]}×{spec[1]}  安全区 {spec[2]}×{spec[3]}")
        if guides:
            gdir = os.path.join(out_dir, "guides")
            os.makedirs(gdir, exist_ok=True)
            with_guides(img, spec).save(os.path.join(gdir, f"{name}_guide.png"), "PNG")

    print(f"\n输出目录：{out_dir}")
    if guides:
        print("校对图在 guides/ 子目录，红框是 Apple 的艺术安全区 —— 别上传它们")


if __name__ == "__main__":
    main()
