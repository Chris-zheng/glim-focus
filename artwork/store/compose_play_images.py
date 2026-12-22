# -*- coding: utf-8 -*-
"""把 Android 裸截图合成为 Google Play 商店图（Play 控制台）。

版式与 compose_store_images.py（App Store 版）一致：纸张底、暖金标题、
圆角设备卡片、投影。仅 glob 与输出命名不同，按 Play 的截图规格产出。

裸截图输入:  <SRC>/android_{zh|en}_{key}.png
输出:       <OUT>/Play_{lang}_{key}.png

说明:
- Play 接受 ≥320px 的任意截图；Pixel 10 Pro 出图 1280x2856 直接可用，
  若想要 Play 常见规格可在上传前由 Play 控制台裁剪,不必先缩放。
- 标题文案与 App Store 版共用同一份 CAPTIONS。
"""
import os, sys, re, glob
from PIL import Image, ImageDraw, ImageFont, ImageFilter

SRC  = sys.argv[1]
OUT  = sys.argv[2]
FONT = "shared/src/commonMain/composeResources/font/lxgw_wenkai_regular.ttf"

PAPER = (250, 244, 236)
INK   = (58, 50, 44)
GOLD  = (201, 139, 63)

# 与 App Store 版同文案(键名按 Android 场景)。
CAPTIONS = {
 "zh": {
  "1_home":   ("它住在你手机里",      "专注的时候，它就在旁边"),
  "6_focus":  ("时间会走，它不催你",  "双击藏起数字，边缘的爪印替你数着"),
  "4_diary":  ("它记得你来过",        "每次专注后，它会写下一句"),
  "2_stats":  ("你的专注指纹",        "热力图、连续天数，和只属于你的形状"),
  "3_skins":  ("二十款水彩皮肤，一款都不卖", "养大它，再慢慢收集"),
  "8_room":   ("它住在一个房间里",    "暖阳书房随昼夜变化，另四套随 Glim+ 解锁"),
  "9_widget": ("它也在桌面上",        "今天专注了多久，它此刻在做什么"),
  "5_setup":  ("先说说，想做什么",    "六种意图，五档时长"),
  "7_settle": ("不看它坐了多久",      "只看你有没有陪它到最后"),
 },
 "en": {
  "1_home":  ("It lives in your phone",     "While you focus, it stays beside you"),
  "6_focus": ("Time passes. It won't rush you", "Hide the numbers — the paw prints keep count"),
  "4_diary": ("It remembers you came",      "After every session, it writes a line"),
  "2_stats": ("Your focus fingerprint",     "Heatmap, streaks, and a shape that's yours"),
  "3_skins": ("Twenty watercolour coats, none for sale", "Raise it first, then collect"),
  "8_room":  ("It lives in a room",        "The study shifts with the day; four more with Glim+"),
  "9_widget": ("It's on your Home Screen too", "Today's minutes, and what it's doing right now"),
  "5_setup": ("Tell it what you're up to",  "Six intents, five durations"),
  "7_settle": ("Not how long you sat",      "Only whether you stayed till the end"),
 },
}

# 展示顺序（关键）。
#
# 首图必须是「它记得」而不是首页：商店页第一张图的转化权重最大，
# 而首页的水彩猫放在几十个猫番茄钟旁边看不出区别 ——
# 唯一别人没有的是日记那一屏。依据《市场策略 v2》§五、《提审文案》§十三 A-8。
#
# 输出文件名按这个顺序编号，上传时**照文件名顺序传**即可，不用再想。
# v1.1（2026-12-22）：与 App Store 版同序 —— 房间进第 2、小组件进第 5。
# Android 也有小组件（GlimAppWidgetProvider，2×2），所以第 5 位两端都成立。
ORDER = ["4_diary", "8_room", "1_home", "6_focus", "9_widget", "3_skins", "7_settle"]
SLUG = {
    "4_diary": "remember", "1_home": "home", "6_focus": "focus", "3_skins": "skins",
    "2_stats": "stats", "7_settle": "settle", "5_setup": "setup",
    "8_room": "room", "9_widget": "widget",
}

def rounded(im, r):
    mask = Image.new("L", im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, im.size[0]-1, im.size[1]-1], r, fill=255)
    out = im.convert("RGBA"); out.putalpha(mask); return out

def build(path, lang, key, out_path):
    shot = Image.open(path).convert("RGB")
    W, H = shot.size
    canvas = Image.new("RGB", (W, H), PAPER)
    d = ImageDraw.Draw(canvas)

    title, sub = CAPTIONS[lang][key]
    ts = int(W * 0.062)
    ss = int(W * 0.033)
    f_t = ImageFont.truetype(FONT, ts)
    f_s = ImageFont.truetype(FONT, ss)

    top = int(H * 0.052)
    def wrap(text, font, maxw):
        if not any('\u4e00' <= c <= '\u9fff' for c in text):
            words, lines, cur = text.split(), [], ""
            for w in words:
                t = (cur + " " + w).strip()
                if d.textlength(t, font=font) <= maxw: cur = t
                else: lines.append(cur); cur = w
            if cur: lines.append(cur)
            return lines
        lines, cur = [], ""
        for ch in text:
            if d.textlength(cur + ch, font=font) <= maxw: cur += ch
            else: lines.append(cur); cur = ch
        if cur: lines.append(cur)
        return lines

    maxw = W - int(W * 0.16)
    y = top
    for line in wrap(title, f_t, maxw):
        d.text((W // 2, y), line, font=f_t, fill=INK, anchor="ma")
        y += int(ts * 1.28)
    y += int(ss * 0.35)
    for line in wrap(sub, f_s, maxw):
        d.text((W // 2, y), line, font=f_s, fill=GOLD, anchor="ma")
        y += int(ss * 1.42)

    card_top = y + int(H * 0.030)
    avail_h = H - card_top - int(H * 0.035)
    scale = min((W - int(W * 0.155)) / W, avail_h / H)
    cw, ch = int(W * scale), int(H * scale)
    card = rounded(shot.resize((cw, ch), Image.LANCZOS), int(cw * 0.075))

    shadow = Image.new("RGBA", (cw + 80, ch + 80), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle(
        [40, 46, cw + 40, ch + 46], int(cw * 0.075), fill=(120, 96, 70, 92))
    shadow = shadow.filter(ImageFilter.GaussianBlur(26))
    cx = (W - cw) // 2
    canvas.paste(shadow, (cx - 40, card_top - 40), shadow)
    canvas.paste(card, (cx, card_top), card)
    canvas.save(out_path, "PNG")
    return out_path

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    n = 0
    for f in sorted(glob.glob(os.path.join(SRC, "android_*.png"))):
        m = re.match(r"android_(zh|en)_(\d_\w+)\.png", os.path.basename(f))
        if not m: continue
        lang, key = m.group(1), m.group(2)
        if key not in CAPTIONS[lang]: continue
        idx = ORDER.index(key) + 1
        out = os.path.join(OUT, f"Play_{lang}_{idx}_{SLUG[key]}.png")
        build(f, lang, key, out)
        n += 1
    print(f"composed {n}")
