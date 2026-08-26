# ART-STYLE — 猫猫美术风格圣经（v1.0 · 2026-08-24）

> 本文件是**所有美术生成提示词的唯一事实来源**。任何一张图（阶段/皮肤/配件）
> 都必须由 `scripts/prompt-builder.py` 从 `scripts/art-tokens.json` 拼装，
> **禁止手写散装提示词**（防止风格漂移）。生成后由批量质检脚本自动检查，
> 见「§7 质检门禁」。

---

## 1. 全局基调（所有图片共享）

一句话：**Lo-Fi 动漫 × 吉卜力 × 柔和粉彩 × 水彩 × 极简治愈**。

### 1.1 核心风格关键词（模板固定段，每张图必带）
```
Lo-Fi anime aesthetic, Studio Ghibli style, soft pastel colors, minimalist,
watercolor texture, cozy and warm vibe, healing illustration, soft lighting,
clean simple composition, cute kawaii
```

### 1.2 灯光方向（必须显式声明，全库一致）
- **光源：右上角**（`light source from the upper right`）
- **阴影：左下角**（`soft shadow cast to the lower left`）
- 与 App 运行时一致：台灯在右上（`catLightNight.shadowDxSign = -1`，影落左）。
- 任何一版灯光方向漂移 → 与运行时光影矛盾，直接打回。

### 1.3 线条风格
- 轮廓 = **暖棕铅笔线**（色 `#6B4F3A`），软、微抖、有手绘感
- **禁止**：纯黑描边、硬边、金属高光、发丝级细节

### 1.4 水彩纹理
- 纸面颗粒 + 边缘轻微晕染（bleed ≤ 4px）
- 主体内部允许留 2-3 处自然晕彩，但不允许大块深色污渍

### 1.5 毛绒度（2026-08-24 用户裁定：开）
- 全库统一：**very fluffy with plush soft fuzzy fur and a round fluffy silhouette**
- 与吉卜力/治愈系语感更契合，幼猫期"毛球"语义直接命中
- **副作用 + 配套调整**：
  - 胸前/项圈配件描述必须含 "nestled in the fluffy chest fur" 防被吞
  - 抠图管线参数：BG_THRESHOLD 8 → 12，EDGE_EROSION 1 → 0
  - 夜版 `day_for_night` 后深色皮肤（night/indigo）需额外校准一次

---

## 2. 背景（所有猫图共用同一背景色）

- **背景纯色：`#F4F3EE`**（暖米白），必须是**平面纯色**，无渐变、无阴影、无文字
- 该色与现有抠图管线参数（`BG_THRESHOLD=8`, `WASH_DIFF_MAX=22`）完全兼容
- 提示词里固定写：`clean flat solid light beige background`

### 为什么统一背景色？
12 张皮肤 + 5 张阶段共用同一 keying 管线。背景色不统一 → 每张图要单独调
阈值 → 画风必然漂移。**背景色是统一感的压舱石。**

---

## 3. 猫主体规范（阶段 & 皮肤共用）

### 3.1 基础造型词
```
a cute fluffy cat with pale pink inner ears and a soft white chest,
perfectly proportioned, gentle expression
```

### 3.2 构图
- 主体居中，约占画面 65%-80%
- 1:1 方形（`1024x1024`），主体底部距下缘 ≥ 4%（给 ContactShadow 留位）

### 3.3 统一特征（防串种）
- 粉内耳、白胸、圆眼、软蓬毛
- 姿态由阶段/皮肤配置决定（见 §4 §5），但**坐姿基准姿态**所有皮肤共用

---

## 4. 五个成长阶段（现有语义，5 阶段不变）

| 阶段 key | 文件 | 提示词核心（除 §1 固定段外） |
|---|---|---|
| `kitten` | `01-kitten` | 毛茸茸小圆球幼猫，闭眼熟睡 |
| `eyesOpen` | `02-eyes-open` | 幼猫第一次睁眼，好奇端坐，圆大眼睛 |
| `growth` | `03-growth` | 稍大体型的活泼幼猫，端坐好奇 |
| `midway` | `04-adult` | 优雅青春期猫，伸懒腰姿态 |
| `adult` | `05-awakened` | **成熟体基准猫**，优雅平静端坐（所有皮肤的原型） |

> ⚠️ 阶段 4 张/5 张：代码是 5 阶段（含 `eyesOpen`），**不改领域层**，只重生成美术。

---

## 5. 十二款皮肤（沿用现有 12 分支语义，只换美术）

每张皮肤 = `05-awakened` 成熟猫原型 + **分支 tier2 毛色** + **小型主题配件**。

| key | 中文 | tier2 色 | 毛色描述词 | 配件 |
|---|---|---|---|---|
| `meditation` | 冥想猫 | `#F2ECE2` | cream white | 额前粉白莲花 |
| `gleaner` | 拾光猫 | `#F5E3A8` | warm golden | 爪边金色萤火虫 |
| `morning` | 晨光猫 | `#F7C948` | sunny yellow | 颈前金色太阳挂坠 |
| `sprint` | 冲刺猫 | `#F08A6A` | coral orange | 胸前金色闪电 |
| `cofocus` | 合练猫 | `#F0A8B8` | soft pink | 项圈两颗红心 |
| `steadfast` | 坚守猫 | `#CFC9DB` | silver lavender | 胸前银色盾牌 |
| `rhythm` | 节律猫 | `#8B7BB8` | violet purple | 项圈小铜铃 |
| `night` | 夜行猫 | `#2E3A5C` | deep indigo | 月牙吊坠 + 小星 |
| `undisturbed` | 无扰猫 | `#A8C6D8` | pale sky blue | 头顶小云 + zzz |
| `deepdive` | 深潜猫 | `#6FB3AB` | teal | 头顶潜水镜 + 气泡 |
| `broad` | 广览猫 | `#A3B87E` | sage green | 圆框眼镜 + 小书 |
| `scholar` | 学霸猫 | `#B08F6E` | warm brown | 学士帽 + 小圆眼镜 |

> 配件 = 2026-08-23 已确认的 12 个语义配件。生成时**直接烘焙进图**，
> 不再走 PIL 后期叠加（除非 i2i 质检再次裁耳）。

---

## 6. 日/夜双版本策略

- **只生成日版**（17 张 = 5 阶段 + 12 皮肤），夜版由
  `day_for_night` 变换统一生成（`R*0.60-8, G*0.60, B*0.60+16`）——
  保证全部夜版光影完全一致，避免逐张生成带来的漂移。
- 唯一例外：如某张皮肤夜版质感明显失衡（如 `night` 深蓝夜色会过暗），
  单独用 ImageGen 出夜间样张校准变换系数，再全局套用。

---

## 7. 质检门禁（批量生成后自动跑，不过就打回）

1. **背景一致性**：四角 50×50 采样均值与 `#F4F3EE` 的 max 通道差 < 8
2. **光源方向**：右上 1/4 区亮度均值 > 左下 1/4 区（差值 ≥ 8/255）
3. **主体占比**：不透明像素占比 15%-40%
4. **裁切**：主体上下左右与画布边缘间距 ≥ 1.5%（防裁耳）
5. **夜间变换抽查**：夜版主体色温落在冷蓝区间（B 通道 > R 通道）

### 7.1 §8 骨架一致性（2026-08-24 用户裁定：硬约束）
- **12 张皮肤必须共用同一骨架**（身体形状、姿态、头/耳/尾比例）
- 只能改的：毛色 + 配件（及「周围」悬浮元素如云朵/气泡/星星）
- **禁止**：用 text-to-image 独立生成 12 张（会随机 drift 姿态）
- **必须用 image-to-image**：以 `master-base-fluffy.png`（已确认的毛绒英雄猫）为唯一母版，每张皮肤 i2i 出图
- i2i 提示词模板（`build_skin_i2i`）固定段：*"Keep the exact same cat body shape, sitting pose, face, head shape, ear shape, tail, and proportions as the input image. Do NOT change the pose, body structure, head position, or silhouette at all. Only recolor the cat's fur to the color specified and add the one accessory specified. If the accessory floats, keep it clearly separated from the body and never alter the body for it."*
- **自动质检门**：`--skeleton <master> <i2i_output>` 计算剪影 IoU
  - 阈值 **≥ 0.82** 才算骨架一致
  - 失败 → 自动重生成（最多 3 次）
  - 3 次仍失败 → 标记人工 review

---

## 8. 工作流（防返工）

1. `prompt-builder.py --samples` → 生成 **master-base-fluffy**（母版猫，仅 1 张）
2. 用户确认母版风格 → 母版图像 = `master-base-fluffy.png`
3. `prompt-builder.py --i2i-skin <key>` × 12 → i2i 出 12 皮肤，全部以母版为 input
4. 每张 i2i 跑 `§7.1 骨架 IoU`（≥ 0.82）+ `§7 质检门` → 不过自动重生成
5. 出 12 张 contact sheet 给用户最终过目
6. 用户过 → 5 阶段（`--stage` 用 t2i，母版是「成熟体」，阶段各自是幼/成长/青春姿态变体）
7. 全部生成后 `process-cats-v4.py`（pipeline 同步调整 BG_THRESHOLD/EDGE_EROSION）→ 抠图 + 夜版 day_for_night
8. 输出 `assets/cats-v4/`，一次性切 `placeholderAssets.ts` 引用
9. 真机验证日夜/结算/台灯

> 所有生成产物先落 `assets/cats-v4/_raw/`，确认后才进正式目录。
> `cats-v2/` 全套保留作回滚，**不原地覆盖**。
