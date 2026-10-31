# 品牌图标 AI 提示词（改版）

> **日期**：2026-10-31 ｜ **用途**：AI 出草稿 → 手工重绘为矢量 → 入库
> **基础**：2026-10-31 评估的那版「黑猫 + 笔尖」。概念保留，四处改掉。

---

## 0. 这版改了什么，以及为什么

| # | 改动 | 原因 |
| :-- | :--- | :--- |
| 1 | 剪影换成**缅因猫**，**必须有耳簇** | 原版是泛用黑猫，而主角是有耳簇的缅因猫（生图提示词里反复要求 `ear tufts`）。耳簇同时解决「不是我的猫」和「黑猫剪影撞脸」两个问题 —— 它一眼就不同于所有通用猫图标 |
| 2 | **去掉笔尖里的爪印** | 爪印在笔尖里、笔尖在猫身上 = 两层嵌套。桌面 60pt 时爪印先糊、笔尖退化成白斑。一层就够：笔尖已经说完「会写」，爪印在印章与热力图里已经用过 |
| 3 | 纯黑 → **`#2D2725`**，底 **`#F2EADF`**，星与项圈 **`#D9955F`** | app 里**没有任何一处是纯黑**：日间墨色是茶褐 `#2D2725`，夜间是午夜蓝/深紫。图标该和第一屏同色 |
| 4 | 满幅方图，**不要把圆角画进画面** | 上一版把圆角方形连同米色留白画进了画布，iOS 会再套一次遮罩 → 米色边框 + 二次圆角 |

**保留**：笔尖负形（对应名称里的「猫会写日记 / A Cat Who Writes」）、四角星（Glim＝微光）、项圈（呼应 T10 的纪念日领结）。

---

## 1. 规格与安全区

| 项 | 值 |
| :--- | :--- |
| 画布 | 正方形，源图 ≥2048×2048 |
| 主体安全区 | **主体连同尾巴与星星必须落在画布中心 66% 以内** |
| iOS 入库 | `app-icon-1024.png`，1024×1024，**满幅、无圆角、无 alpha** |
| Android 入库 | `ic_launcher_bg.png`（纯 `#F2EADF`）+ `ic_launcher_fg.png`（猫+星+项圈，**带 alpha**） |
| Android 单色层 | `ic_launcher_monochrome.png`（纯白剪影 + alpha），用于 Android 13+ 主题图标 |

> **66% 这个数字不是估的**：`mipmap-anydpi-v26/ic_launcher.xml` 的注释里记着
> 「主体半径占画布 65.8%，圆形遮罩(66.7%)下不被裁切」。沿用同一条线。

> **这一版终于能正经分层了。** 现在的图标因为是连续光晕渐变，硬 alpha 拆分会在环内
> 留下灰绿残影，所以整幅塞进了背景层、前景层留空（见那份 xml 的注释），代价是没有视差。
> 新图标是平涂矢量，**可以干净地拆成前景/背景**，顺带把视差拿回来。

---

## 2. 参考图

附 `artwork/prompts/refs/角色参考-常态.jpg`，并明确说只参考**品种特征**：

> Use the attached image **only** as a breed reference for the cat's silhouette:
> Maine Coon — tufted ears with lynx tips, broad chest, long bushy tail.
> Do not copy its colors, texture or painting style. The output is a flat vector
> logo mark, not an illustration.

---

## 3. 全局风格词

```text
flat vector logo mark, single solid color silhouette, no gradient, no shading,
no outline, no texture, no highlight, geometric and confident shapes,
centered composition on a square canvas, generous even margin,
subject fully inside the central 66% of the canvas,
full-bleed square background with no rounded corners and no border,
no device frame, no app-store mockup, no multiple sizes, no drop shadow,
no text, no letters, no watermark, no logo type,
not photorealistic, not 3D, not glossy, not hand-painted, not watercolor
```

## 4. 全局负面词

```text
rounded corner frame, squircle border, icon mockup, multiple icon sizes,
device screen, drop shadow, inner shadow, gradient, glow, bevel, emboss,
3D render, photorealistic, glossy, plastic, watercolor, brush texture,
paw print inside the nib, two nested shapes, busy details,
plain black cat, generic cat, no ear tufts, round short ears,
dog, human, hand, text, letters, typography, watermark, signature,
cropped tail, cropped ears, subject touching the canvas edge,
low resolution, blurry, jpeg artifacts
```

---

## 5. 三条 prompt

### 5.1 主图标 `icon-main`

```text
A flat vector app icon: one Maine Coon cat sitting in profile, facing right,
solid warm ink color #2D2725, on a plain paper-cream background #F2EADF.
The cat has clearly tufted ears with visible lynx tips and a long bushy tail
curving up behind it — the ear tufts must read instantly at small size.
A single large fountain-pen nib is carved out of the cat's chest as negative
space in the background cream color: a clean symmetrical nib with a centre slit
and a small round breather hole, nothing else inside it.
A small four-pointed sparkle in warm amber #D9955F floats above and left of
the cat's head. A thin amber #D9955F collar band around the neck.
flat vector logo mark, single solid color silhouette, no gradient, no shading,
no outline, no texture, geometric and confident shapes,
centered composition on a square canvas, generous even margin,
subject fully inside the central 66% of the canvas,
full-bleed square background with no rounded corners and no border,
no device frame, no app-store mockup, no multiple sizes, no drop shadow,
no text, no letters, no watermark,
not photorealistic, not 3D, not glossy, not hand-painted
```

### 5.2 Android 前景层 `icon-foreground`（透明底）

同一只猫，**去掉背景**，只留要浮在前景的东西。

```text
The same flat vector Maine Coon cat mark as before, identical silhouette, pose,
nib, sparkle and collar — but on a fully transparent background.
Only the cat (#2D2725), the amber sparkle (#D9955F) and the amber collar remain.
The pen nib stays as a hole punched through the cat, fully transparent,
not filled with cream.
flat vector, single solid color silhouette, no gradient, no shading, no outline,
subject fully inside the central 66% of the canvas, generous even margin,
no background, no checkerboard, no drop shadow, no text, no watermark,
not photorealistic, not 3D, not glossy
```

⚠️ 笔尖在这一层必须是**真的透空**，不能填成米色 —— 否则换背景色时胸口会出现一块色斑。

### 5.3 Android 主题图标单色层 `icon-monochrome`

```text
The same Maine Coon cat mark reduced to one single flat white shape on a fully
transparent background: cat body, tufted ears, bushy tail, the pen nib as a
transparent hole, and the four-pointed sparkle — all pure white #FFFFFF.
No collar. No second color anywhere. No gradient, no outline, no shading.
subject fully inside the central 66% of the canvas,
no background, no drop shadow, no text, no watermark
```

> 单色层**去掉项圈**：主题图标只有一个颜色，项圈会变成横穿脖子的一道断口。

---

## 6. 生成方法

1. 先出 `icon-main`，挑**笔尖最干净、耳簇最明显**的一张
2. **同一张图生图**做前景层与单色层 —— 换 seed 会得到另一只猫，三层就对不上了
3. 每条出 4–6 张；判断只看一件事：**缩到 60px 还认不认得出是猫 + 笔尖**
4. AI 出的是位图，**最终要手工重绘为矢量**再入库（平涂几何形状，重绘成本很低）

---

## 7. 验收清单

- [ ] 一眼能看出是**猫**，而且**有耳簇**（不是通用黑猫）
- [ ] 笔尖是**单层**负形，里面**没有**爪印
- [ ] 笔尖在 60px 下仍然认得出（这是唯一真正的判据）
- [ ] 颜色就是 `#2D2725` / `#F2EADF` / `#D9955F`，**没有纯黑**
- [ ] 满幅方图，画面里**没有**圆角、边框、投影、留白外框
- [ ] 主体（含尾巴与星星）在中心 **66%** 以内
- [ ] 前景层的笔尖**真的透空**，换底色不露馅
- [ ] 单色层无项圈、无第二色
- [ ] 三层是同一只猫（同轮廓、同姿态、同笔尖）

---

## 8. 入库之后要改的地方

- `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png`
- `androidApp/src/main/res/mipmap-*/ic_launcher_bg.png` / `_fg.png` / `_round.png`
- `mipmap-anydpi-v26/ic_launcher.xml`：**改回正常的前景/背景分层**，
  并把那段「整幅放背景层」的注释一并更新 —— 那个取舍是旧图标的渐变造成的，新图标不需要了
- 新增 `<monochrome>` 层（Android 13+ 主题图标）
- 商店截图与宣发物料里出现图标的地方要重出

> 换图标最好**和改名、v1.1 一起上**，别分三次动。
