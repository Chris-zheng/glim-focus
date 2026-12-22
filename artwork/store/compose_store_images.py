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
  "4_diary": ("专注结束后，它写下一句关于你的话", "它记得你来过"),
  "2_stats": ("你的专注指纹",        "热力图、连续天数，和只属于你的形状"),
  "3_skins": ("二十款水彩皮肤，一款都不卖", "养大它，再慢慢收集"),
  "5_setup": ("先说说，想做什么",    "六种意图，五档时长"),
  "7_settle": ("不看你坐了多久",     "只看你有没有陪它到最后"),
  "8_room":  ("它住在一个房间里",    "暖阳书房随昼夜变化，另四套随 Glim+ 解锁"),
  "9_widget": ("它也在桌面上",       "今天专注了多久，它此刻在做什么"),
 },
 "en": {
  "1_home":  ("It lives in your phone",     "While you focus, it stays beside you"),
  "6_focus": ("Time passes. It won't rush you", "Hide the numbers — the paw prints keep count"),
  "4_diary": ("After each focus session, it writes a line about you", "It remembers you came"),
  "2_stats": ("Your focus fingerprint",     "Heatmap, streaks, and a shape that's yours"),
  "3_skins": ("Twenty watercolour coats, none for sale", "Raise it first, then collect"),
  "5_setup": ("Tell it what you're up to",  "Six intents, five durations"),
  "7_settle": ("Not how long you sat",      "Only whether you stayed till the end"),
  "8_room":  ("It lives in a room",        "The study shifts with the day; four more with Glim+"),
  "9_widget": ("It's on your Home Screen too", "Today's minutes, and what it's doing right now"),
 },
}

# 展示顺序（关键）。首图 = 「它记得」，不是首页。
# 第一张图的转化权重最大，而首页的水彩猫放在几十个猫番茄钟旁边看不出区别；
# 唯一别人没有的是日记那一屏。依据《市场策略 v2》§五、《提审文案》§十三 A-8。
# 输出文件名按此顺序编号，上传时照文件名顺序传即可。
# v1.1（2026-12-22）：房间装扮进第 2 位、桌面小组件进第 5 位，挤掉「成就与指纹」与
# 「专注设置」—— 前者对转化没贡献，后者是流程中间态。房间是本版最直观的卖点，
# 必须早于首页出现。依据《v1.1 提交素材包》§9。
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

def build(path, lang, key, out_path, canvas_size=None):
    """canvas_size=None 时用截图自身尺寸；给定则按目标尺寸原生渲染。

    App Store 的 6.5" 槽位要 1284x2778 或 1242x2688，与 6.9" 的 1320x2868
    宽高比差约 0.4%。把成品图缩放过去会轻微变形，所以这里改成
    「换一块画布重画一遍」——标题按新宽度重新排版，截图只是被放进卡片里。
    """
    shot = Image.open(path).convert("RGB")
    W, H = canvas_size if canvas_size else shot.size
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
    sw, sh = shot.size
    # 卡片保持截图自身的宽高比，宽高各自受限，取较紧的那个
    scale = min((W - int(W * 0.155)) / sw, avail_h / sh)
    cw, ch = int(sw * scale), int(sh * scale)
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

# App Store 的 iPhone 槽位。键是文件名里的标签，值是 (宽, 高)。
# 6.5" 两个尺寸后台都收，任选其一即可。
# 槽位表。键是文件名标签，值是 (画布尺寸, 裸图前缀)。
# iPad 之前只能绕过 CLI 手工生成——而 iPad 截图是必交项（设备族 1,2），
# 少了它 App Store Connect 直接不让保存。
# 槽位名只是文件名的一段，真正要紧的是尺寸必须逐像素落在 Apple 的受理清单里。
# 清单见 https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/
#
# ⚠️ iPhone63 是**提交门禁**那一档。该页「Required device sizes」原文：
#     iPhone: At least one screenshot for iPhone with Dynamic Island (medium display).
# 「中号灵动岛」= iPhone 17 / 16 / 15 Pro 这一档，只收 1179×2556 或 1206×2622。
# 我们一直在出的 1320×2868 是**大号**灵动岛、1284×2778 是**大号** Face ID ——
# 两个都在受理清单上，但**都不是页面点名必需的那一档**。所以这里补 1206×2622。
# （同页另有「缺了就用 Face ID 大号缩放顶上」的回落说明，与上面那句口径不一致；
#  一张图的成本而已，按严的那条出，不赌。）
SLOTS = {
    "iPhone69":    ((1320, 2868), "iphone"),   # 灵动岛·大（17 Pro Max / Air…）
    "iPhone65":    ((1284, 2778), "iphone"),   # Face ID·大（14 Plus / 13 Pro Max…）
    "iPhone65alt": ((1242, 2688), "iphone"),   # Face ID·大（另一可选）
    "iPhone63":    ((1206, 2622), "iphone"),   # 灵动岛·中 ← 页面点名必需
    "iPhone61":    ((1179, 2556), "iphone"),   # 灵动岛·中（另一可选）
    "iPad13":      ((2064, 2752), "ipad"),     # ← 支持 iPad 则必需
}

IPHONE_SLOTS = {
    "iPhone69": (1320, 2868),   # 6.9"
    "iPhone65": (1284, 2778),   # 6.5"（另一可选：1242x2688）
    "iPhone65alt": (1242, 2688),
}

if __name__ == "__main__":
    import glob, re
    os.makedirs(OUT, exist_ok=True)
    slots = sys.argv[3].split(",") if len(sys.argv) > 3 else ["iPhone69"]
    n = 0
    for slot in slots:
        if slot not in SLOTS:
            raise SystemExit(f"未知槽位 {slot}；可用：{', '.join(SLOTS)}")
        size, prefix = SLOTS[slot]
        for f in sorted(glob.glob(os.path.join(SRC, f"{prefix}_*.png"))):
            m = re.match(rf"{prefix}_(zh|en)_(\d_\w+)\.png", os.path.basename(f))
            if not m: continue
            lang, key = m.group(1), m.group(2)
            if key not in CAPTIONS[lang]: continue
            if key not in ORDER: continue
            idx = ORDER.index(key) + 1
            build(f, lang, key,
                  os.path.join(OUT, f"AppStore_{slot}_{lang}_{idx}_{SLUG[key]}.png"),
                  canvas_size=size)
            n += 1
    print(f"合成 {n} 张：{', '.join(slots)}")
