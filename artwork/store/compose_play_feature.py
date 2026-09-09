# -*- coding: utf-8 -*-
"""Google Play 特色图 (feature graphic) 1024x500 生成 — v2 完整猫版。

版式：宣纸底横版 + 右侧完整灵猫（保持比例、不裁切、不压扁）+ 左侧暖金标题。

v1 的问题：竖版猫图被强 fit 进过窄区域，造成压扁 / 裁切 / 与标题重叠。
v2 修正：
- 右侧给猫一个正方形的"展示窗"(约 460x430)，完整竖图按 **高度** fit 进窗口，
  保持 1143:2048 原比例 → 宽约 240px 的完整猫，垂直居中。
- 猫只占右侧 x>= 约 540 区域，左侧纯文字，绝不重叠。
- 猫底衬一个极浅的暖色圆角块，让"完整但偏小"的猫不显得单薄。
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
PATCH = (243, 234, 222)  # 猫底衬极浅暖色

COPY = {
 "zh": ("它住在你手机里", "专注的时候，它就在旁边", "它记得你来的每一段时光"),
 "en": ("A cat that lives in your phone", "While you focus, it stays beside you",
        "It remembers every moment you came"),
}

title, sub, tag = COPY[LANG]
canvas = Image.new("RGB", (W, H), PAPER)
d = ImageDraw.Draw(canvas)

# ---- 右侧猫展示窗（先画，文字后画在左侧，互不重叠）----
# 窗口：右侧 x 从 540 到 990（宽 450），y 从 18 到 482（高 464）
win_x0, win_y0, win_x1, win_y1 = 548, 16, 988, 484
# 猫完整 fit：按高度适配竖图
cat = Image.open(CAT).convert("RGB")
target_h = win_y1 - win_y0 - 20          # 464 - 20 = 444 高
ratio = target_h / cat.height
disp_w = int(cat.width * ratio)          # ≈ 444 * 1143/2048 ≈ 248
disp_h = target_h
# 若宽度超窗则改按宽 fit（防意外）
if disp_w > (win_x1 - win_x0) - 20:
    ratio = ((win_x1 - win_x0) - 20) / cat.width
    disp_w = int(cat.width * ratio); disp_h = int(cat.height * ratio)
cat = cat.resize((disp_w, disp_h), Image.LANCZOS)

# 底衬圆角块：比猫大一圈，柔和融入纸底
pad = 26
patch_w = disp_w + pad * 2
patch_h = disp_h + pad * 2
patch_im = Image.new("RGBA", (patch_w, patch_h), (0,0,0,0))
ImageDraw.Draw(patch_im).rounded_rectangle(
    [0, 0, patch_w-1, patch_h-1], 28, fill=PATCH + (255,))
# 猫圆角蒙版
mask = Image.new("L", (disp_w, disp_h), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, disp_w-1, disp_h-1], 18, fill=255)
cat_rgba = cat.convert("RGBA"); cat_rgba.putalpha(mask)
# 合成底衬+猫
combo = Image.new("RGBA", (patch_w, patch_h), (0,0,0,0))
combo.paste(patch_im, (0,0), patch_im)
combo.paste(cat_rgba, (pad, pad), cat_rgba)
# 贴到窗口右侧垂直居中
patch_x = win_x1 - patch_w
patch_y = win_y0 + (win_y1 - win_y0 - patch_h) // 2
canvas.paste(combo, (patch_x, patch_y), combo)

# ---- 顶部细金线 ----
rule_y = int(H * 0.09)
d.rectangle([int(W*0.05), rule_y, int(W*0.50), rule_y+2], fill=(225, 219, 203))

# ---- 左侧文字区（x 到 ~500，绝不碰猫窗）----
tx = int(W * 0.065)
maxw_text = 440
f_title = ImageFont.truetype(FONT, 46)
f_sub   = ImageFont.truetype(FONT, 26)
f_tag   = ImageFont.truetype(FONT, 18)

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

y = int(H * 0.17)
for line in wrap(title, f_title, maxw_text):
    d.text((tx, y), line, font=f_title, fill=INK, anchor="la")
    y += 62
y += 14
for line in wrap(sub, f_sub, maxw_text - 20):
    d.text((tx, y), line, font=f_sub, fill=GOLD, anchor="la")
    y += 36
y += 28
d.line([tx, y-8, tx + 400, y-8], fill=(230, 220, 205), width=1)
for line in wrap(tag, f_tag, maxw_text - 20):
    d.text((tx, y), line, font=f_tag, fill=INKSUB, anchor="la")
    y += 28

canvas.save(OUT, "PNG")
print(f"feature v2 {OUT} ({LANG}) cat at {disp_w}x{disp_h}")
