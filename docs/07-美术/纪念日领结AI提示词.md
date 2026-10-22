# 纪念日领结 AI 提示词（T10）

> **日期**：2026-10-22 ｜ **对应任务**：[v1.1 开发计划](../06-规划与路线/v1.1开发计划.md) §二 **T10**（纪念日 100 / 365 天 + 领结 + 猫言）
> **风格基准**：与 [意图皮肤 AI 提示词](意图皮肤AI提示词-12张.md) 完全一致 —— 领结要和 20 款皮肤摆在一起不突兀
> **用途**：AI 生图初稿 + 人工精修；不直接当最终资产入库

---

## 0. 先定形态：三条路，**推荐第三条**

出图之前必须先定这个，否则画出来的东西可能用不了。

| 方案 | 做法 | 代价 |
| :--- | :--- | :--- |
| A. 戴在猫身上 | 领结作为透明 PNG 叠在猫图上 | **每款皮肤都要单独定位与缩放**。皮肤总数 14 → 20，等于 20 组锚点要手调，而且猫的姿态各不相同（坐 / 趴 / 背身），同一张领结不可能都贴对。**不建议** |
| B. 代码画 | 像 `design/MicroIcons.kt` 的 `drawPawPrint` 那样用 Canvas 画 | 零美术成本、自动跟随主题色，但**出不来水彩笔触**，和整屋手绘资产放一起会显得是另一个 app 的东西 |
| C. **贴纸**（推荐） | 领结是一枚**独立的小贴纸**，贴在纪念日那张卡/那页日记上，不戴在猫身上 | 只要 1–2 张图，没有锚点问题，与已做好的手账语汇（和纸胶带 `drawWashiTape`、爪印章、拍立得相框）天然同构 |

需求单写的是「**领结图 1–2 张**」—— 这个数量本身就只有 C 讲得通：戴在身上至少要 20 组。

> **叙事也更顺**：100 天那天猫不是「穿上礼服」，而是「你给它系过的那条领结，被压在日记里」。
> 与「它一直都在」是同一种语气，不需要一个庆典场面。

**选了 C，下面的提示词直接用。若改选 A**，则需要：① 去掉下方的「贴纸」构图要求，改为正面平视、单体居中；
② 为 20 款皮肤各定一组锚点（新增 `SkinSpec` 字段）；③ 工时从 0.5 天涨到 2 天以上。

---

## 1. 规格

| 项 | 值 |
| :--- | :--- |
| 数量 | **2 张**：`bowtie_100`（100 天）、`bowtie_365`（365 天） |
| 画布 | 正方形 1:1，源图 ≥2048×2048 |
| 入库 | **PNG，必须带 alpha 通道**，512×512，单张 ≤120KB |
| 入库命名 | `bowtie_100.png` / `bowtie_365.png`（Compose 资源名不能有非法字符） |

⚠️ **这是仓库第一个带透明通道的资产。** 现在 `composeResources/drawable/` 下 41 个文件**全是 JPG**
（JPG 没有 alpha）。所以：

- 压缩时**不要**走皮肤那条「转 JPG」的路，否则透明背景会被压成白底，贴在纸色卡上会出现一个白方块
- 生成阶段就要求模型输出**透明背景**；若模型只能给白底，精修时手工去背，别指望后期算法抠水彩边缘

---

## 2. 必须附带的参考图

为了笔触一致，每次生成都附上一张现有资产作风格参考（不是角色参考，领结里没有猫）：

- `shared/src/commonMain/composeResources/drawable/skin_angel.jpg`（水彩笔触与色温最典型）

对模型的话术：

> Use the attached image **only as a style reference** for brush texture, color temperature and paper
> grain. Do not copy its subject. The output must contain no cat and no character — only the object.

---

## 3. 全局风格提示词

```text
Hand-painted watercolor illustration of a single small object, sticker style,
warm muted literary palette, soft paper grain, delicate ink outline,
gentle watercolor bleeding at the edges, soft light from the upper right,
object centered with generous even margin, fully transparent background,
die-cut sticker silhouette with a thin soft paper-white edge,
no cat, no character, no hand, no text, no letters, no watermark, no logo,
no border, no frame, no drop shadow, no background pattern,
not photorealistic, not 3D render, not glossy, not plastic, not vector flat
```

## 4. 全局负面提示词

```text
cat, animal, character, human, hand, face, text, letters, typography,
watermark, signature, logo, border, frame, checkerboard background,
white background, solid background, gradient background, drop shadow,
3D render, photorealistic, glossy plastic, metallic sheen, neon,
oversaturated colors, multiple objects, cluttered, busy details,
low resolution, blurry, jpeg artifacts, cropped edges
```

---

## 5. 两张图

两张要**明显是同一条领结的两种状态**，不是两条不同的领结 —— 它讲的是时间，不是款式。

### 5.1 `bowtie_100` · 一百天

那条刚系上不久的领结，还新，但已经有人摸过。

```text
A single small hand-painted watercolor bow tie, soft dusty-rose fabric with a faint
cream pinstripe, neatly tied with two even loops and a small centre knot,
lying flat at a slight three-quarter angle as if just placed on a page,
fabric looks soft and lightly worn at the folds, one tiny loose thread at the edge,
hand-painted watercolor illustration of a single small object, sticker style,
warm muted literary palette, soft paper grain, delicate ink outline,
gentle watercolor bleeding at the edges, soft light from the upper right,
object centered with generous even margin, fully transparent background,
die-cut sticker silhouette with a thin soft paper-white edge,
no cat, no character, no hand, no text, no letters, no watermark, no logo,
no border, no frame, no drop shadow, no background pattern,
not photorealistic, not 3D render, not glossy, not plastic, not vector flat
```

### 5.2 `bowtie_365` · 一年

同一条领结，一年后。更软、更旧、颜色更沉，**不是更华丽**。

```text
The same small hand-painted watercolor bow tie as before, one year older:
the dusty-rose fabric faded slightly warmer and softer, edges gently frayed,
the folds relaxed and creased from being worn, the centre knot a little looser,
a single pressed dried flower petal tucked under one loop,
lying flat at the same slight three-quarter angle,
hand-painted watercolor illustration of a single small object, sticker style,
warm muted literary palette, soft paper grain, delicate ink outline,
gentle watercolor bleeding at the edges, soft light from the upper right,
object centered with generous even margin, fully transparent background,
die-cut sticker silhouette with a thin soft paper-white edge,
no cat, no character, no hand, no text, no letters, no watermark, no logo,
no border, no frame, no drop shadow, no background pattern,
not photorealistic, not 3D render, not glossy, not plastic, not vector flat
```

> **365 天不要做成「金色 / 奖牌 / 彩带」**。那会把纪念日变成成就系统，
> 而 T10 的 DoD 写着「到点触发一次，**不打扰、不打卡**」。
> 旧一点、软一点，才是「陪了一年」该有的样子。

---

## 6. 生成方法

1. 先出 `bowtie_100`，挑一张结构最干净的（两个环对称、结在中间、边缘不糊）。
2. **保持同一 seed + 图生图**做 `bowtie_365`，只改旧化程度与那片花瓣 —— 换 seed 会变成另一条领结。
3. 每张出 4–6 张候选，只留轮廓最清楚的一张：贴纸尺寸很小（512px），糊边会直接变成一团色块。
4. 透明背景逐张验：放到**纸色**（`#F7F1E6` 一类）和**深色卡**上各看一遍，别只在棋盘格上看。

---

## 7. 验收清单

- [ ] 两张是**同一条**领结的两种状态，不是两条不同款式
- [ ] 365 天比 100 天更旧、更软、更沉 —— 没有变华丽、没有金色与奖牌感
- [ ] 画面里没有猫、没有人、没有手
- [ ] 背景**真的透明**（放在纸色与深色上各验一遍，边缘无白框、无灰边）
- [ ] 无文字、无水印、无边框、无投影
- [ ] 结构清楚：两环对称、结居中，缩到 512px 仍认得出是领结
- [ ] 笔触与色温和既有 20 款皮肤放在一起不突兀
- [ ] 入库 PNG 512×512 带 alpha，单张 ≤120KB

---

## 8. 接入注记

- `namedAt` 已就位（`EyeOpeningScreen.kt:103` 首次命名写入，`AccountScreen.kt:296` 改名不覆盖），
  所以 T10 的代码量只在「到点判定 + 展示一次」。
- 两张图属于**纪念时刻卡**上的贴纸，容器复用 `design/Paper.kt` 的纸卡与 `drawWashiTape`，
  不需要新画风，也不进 `SkinCatalog` —— 它不是皮肤，别让皮肤总数从 20 再变。
- 猫言（纪念日文案）是另一项，见 T10 的「+ 猫言」；文案与图可以并行准备。
