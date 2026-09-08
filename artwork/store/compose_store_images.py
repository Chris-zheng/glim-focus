# -*- coding: utf-8 -*-
"""把裸截图合成为商店用的带文案图。

版式取自 app 自身：宣纸底、暖金标题、圆角设备卡片、投影。
标题字体用 app 同款霞鹜文楷，保证商店页和 app 内是同一副嗓子。
"""
import os, sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter

SRC   = sys.argv[1]
OUT   = sys.argv[2]
FONT  = "shared/src/commonMain/composeResources/font/lxgw_wenkai_regular.ttf"

PAPER   = (250, 244, 236)
INK     = (58, 50, 44)
GOLD    = (201, 139, 63)

CAPTIONS = {
 "zh": {
  "1_home":  ("它住在你手机里",      "专注的时候，它就在旁边"),
  "6_focus": ("时间会走，它不催你",  "双击藏起数字，边缘的爪印替你数着"),
  "4_diary": ("它记得你来过",        "每次专注后，它会写下一句"),
  "2_stats": ("你的专注指纹",        "热力图、连续天数，和只属于你的形状"),
  "3_skins": ("十五款水彩皮肤",      "养大它，再慢慢收集"),
  "5_setup": ("先说说，想做什么",    "六种意图，五档时长"),
  "7_settle": ("不看你坐了多久",     "只看你有没有陪它到最后"),
 },
 "en": {
  "1_home":  ("It lives in your phone",     "While you focus, it stays beside you"),
  "6_focus": ("Time passes. It won't rush you", "Hide the numbers — the paw prints keep count"),
  "4_diary": ("It remembers you came",      "After every session, it writes a line"),
  "2_stats": ("Your focus fingerprint",     "Heatmap, streaks, and a shape that's yours"),
  "3_skins": ("Fifteen watercolour coats",  "Raise it first, then collect"),
  "5_setup": ("Tell it what you're up to",  "Six intents, five durations"),
  "7_settle": ("Not how long you sat",      "Only whether you stayed till the end"),
 },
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
    # 标题按可用宽度折行
    def wrap(text, font, maxw):
        if not any('一' <= c <= '鿿' for c in text):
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

    # 设备卡片：等比缩放后圆角 + 投影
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
    import glob, re
    os.makedirs(OUT, exist_ok=True)
    n = 0
    for f in sorted(glob.glob(os.path.join(SRC, "iphone_*.png"))):
        m = re.match(r"iphone_(zh|en)_(\d_\w+)\.png", os.path.basename(f))
        if not m: continue
        lang, key = m.group(1), m.group(2)
        if key not in CAPTIONS[lang]: continue
        build(f, lang, key, os.path.join(OUT, f"AppStore_iPhone69_{lang}_{key}.png"))
        n += 1
    print(f"合成 {n} 张")
