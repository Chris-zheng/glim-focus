# -*- coding: utf-8 -*-
"""Google Play 特色图 (feature graphic) 1024x500 生成。

版式：宣纸底横版 + 右侧竖裁灵猫图 + 左侧暖金标题与短句。
与商店截图同款视觉语言（纸张底/暖金/霞鹜文楷），保证商店页一体。

用法: python3 compose_play_feature.py <输出.png> [zh|en]
"""
import os, sys
from PIL import Image, ImageDraw, ImageFont

OUT   = sys.argv[1]
LANG  = sys.argv[2] if len(sys.argv) > 2 else "zh"
FONT  = "shared/src/commonMain/composeResources/font/lxgw_wenkai_regular.ttf"
CAT   = "shared/src/commonMain/composeResources/drawable/cat_form_3.jpg"

W, H = 1024, 500
PAPER = (250, 244, 236)
INK   = (58, 50, 44)
GOLD  = (201, 139, 63)
INKSUB = (110, 102, 89)

COPY = {
 "zh": ("它住在你手机里", "专注的时候，它就在旁边", "它记得你来的每一段时光"),
 "en": ("A cat that lives in your phone", "While you focus, it stays beside you",
        "It remembers every moment you came"),
}

title, sub, tag = COPY[LANG]

canvas = Image.new("RGB", (W, H), PAPER)
d = ImageDraw.Draw(canvas)

# 细金线分隔标题区与图区
rule_y = int(H * 0.08)
d.rectangle([int(W*0.055), rule_y, int(W*0.055)+int(W*0.86), rule_y+2], fill=(225, 219, 203))

# ---- 标题区（左侧约 62%）----
tx = int(W * 0.07)
f_title = ImageFont.truetype(FONT, 44)
f_sub   = ImageFont.truetype(FONT, 24)
f_tag   = ImageFont.truetype(FONT, 18)

# 标题按可用宽度折行（英文按词）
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

maxw_title = int(W * 0.52)
y = int(H * 0.20)
for line in wrap(title, f_title, maxw_title):
    d.text((tx, y), line, font=f_title, fill=INK, anchor="la")
    y += 58
y += 12
for line in wrap(sub, f_sub, int(W*0.5)):
    d.text((tx, y), line, font=f_sub, fill=GOLD, anchor="la")
    y += 34
y += 26
# 底部一行小字（猫的承诺）
d.line([tx, y-10, tx + int(W*0.5), y-10], fill=(230, 220, 205), width=1)
for line in wrap(tag, f_tag, int(W*0.5)):
    d.text((tx, y), line, font=f_tag, fill=INKSUB, anchor="la")
    y += 26

# ---- 右侧：竖裁猫图，融入纸张 ---- 
cat = Image.open(CAT).convert("RGB")
# 灵猫竖图 1143x2048 → 裁成方块感但略宽，右侧显示
crop_w = 430
crop_h = int(2048 * (crop_w / 1143))
# 取上部（猫头/身体重心偏上）
box = (0, 0, 1143, crop_h) if crop_h <= 2048 else (0, 0, 1143, 2048)
cat = cat.crop((0, int(2048*0.06), 1143, min(2048, int(2048*0.06) + int(2048*(crop_w/1143)))))
# 缩放到右侧区域
right_x = int(W * 0.58)
right_w = W - right_x - int(W*0.03)
ratio = right_w / cat.width
disp_h = int(cat.height * ratio)
disp_h = min(disp_h, int(H * 0.86))
ratio = disp_h / cat.height
disp_w = int(cat.width * ratio)
cat = cat.resize((disp_w, disp_h), Image.LANCZOS)
# 圆角融入
mask = Image.new("L", (disp_w, disp_h), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, disp_w-1, disp_h-1], 24, fill=255)
cat_rgba = cat.convert("RGBA"); cat_rgba.putalpha(mask)
top = (H - disp_h) // 2
# 右侧居中(略右)
canvas.paste(cat_rgba, (right_x + (right_w - disp_w)//2, top), cat_rgba)

canvas.save(OUT, "PNG")
print(f"feature {OUT} ({LANG})")
