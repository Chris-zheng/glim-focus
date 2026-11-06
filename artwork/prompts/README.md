# 生图工作区（Gemini Nano Banana → 手工描绘）

> 所有待生成图片的提示词与参考图都在这个文件夹里，**一个文件一张图**，直接复制粘贴即可。
> 文字版说明见 [意图皮肤 AI 提示词](../../docs/07-美术/意图皮肤AI提示词-12张.md) 与
> [纪念日领结 AI 提示词](../../docs/07-美术/纪念日领结AI提示词.md) —— 那两份讲"为什么这么画"，
> 这里只放"拿来就用"的内容。

```
artwork/prompts/
├── refs/                     ← 每次生成都要附上的参考图
│   ├── 角色参考-常态.jpg       必附：锁定是同一只缅因猫
│   ├── 角色参考-focus.jpg      做 focus 态时附这张
│   └── 风格参考-水彩笔触.jpg    只作笔触/色温参考（领结那组用）
├── 01-意图皮肤/   12 张（T12）  6 款 × 常态/focus
├── 02-纪念日领结/  2 张（T10）  同一条领结的两种状态
└── 03-品牌图标/    3 层          主图标 + Android 前景层 + 单色层
```

---

## 怎么用（Nano Banana）

### 意图皮肤（12 张）

1. **附上 `refs/角色参考-常态.jpg`**，并在对话里先说一句：

   > Use the attached image as the exact character reference. Preserve the same Maine Coon cat:
   > face shape, ear tufts, fur pattern, eye color, body proportions, age and gentle temperament.
   > Only change the outfit/accessories, lighting and background. Do not change species or breed.

2. 粘贴 `01-意图皮肤/50-xxx.txt` 的全文（**风格词已经写在每条里了**，不用再拼）。
3. 负面词用 `_全局负面词.txt`（Nano Banana 没有独立负面框时，就接在正文后面说 "Avoid: …"）。
4. **focus 态必须用图生图**：拿上一步满意的那张当输入，再粘 `50-xxx-focus.txt`。
   换一次从头生成就会变成另一只猫。
5. 每条出 4–6 张，只留**猫脸最稳、构图最干净**的一张当草稿。

### 纪念日领结（2 张）

1. 附 `refs/风格参考-水彩笔触.jpg`，但要明确说：

   > Use the attached image **only as a style reference** for brush texture, color temperature
   > and paper grain. Do not copy its subject. The output must contain no cat and no character.

2. 粘 `bowtie_100.txt` → 挑一张结构干净的（两环对称、结在中间）。
3. **同一张图生图**做 `bowtie_365.txt` —— 它们必须是同一条领结的两种状态，不是两条领结。

### 品牌图标（3 层）

1. 附 `refs/角色参考-常态.jpg`，并说明**只参考品种特征**（耳簇、宽胸、长尾），不要抄它的颜色与画风
2. 先出 `icon-main.txt`，挑**笔尖最干净、耳簇最明显**的一张
3. **同一张图生图**出 `icon-foreground.txt`（透明底）与 `icon-monochrome.txt`（纯白单色）——
   换 seed 会得到另一只猫，三层就对不上了
4. 判断只看一件事：**缩到 60px 还认不认得出是猫 + 笔尖**

> 完整规格、安全区与入库路径见
> [品牌图标 AI 提示词](../../docs/07-美术/品牌图标AI提示词.md)。

---

## 出图之后的规格（草稿阶段不用管，描绘完要对）

| | 意图皮肤 | 领结 | 品牌图标 |
| :--- | :--- | :--- | :--- |
| 比例 | 竖版 9:16 | 正方形 1:1 | 正方形 1:1 |
| 源图 | ≥3072×5504 | ≥2048×2048 | ≥2048×2048 |
| 入库 | **1143×2048 JPG**，≤400KB | **512×512 PNG（带 alpha）**，≤120KB | iOS **1024×1024 PNG 无 alpha**；Android 前景/单色层**带 alpha** |
| 入库命名 | `skin_scholar.jpg` … | `bowtie_100.png` / `bowtie_365.png` | `app-icon-1024.png` / `ic_launcher_fg.png` … |

⚠️ **领结是仓库第一个带透明通道的资产**（`composeResources/drawable/` 下 41 个文件全是 JPG）。
压缩时不要走皮肤那条转 JPG 的路，否则透明背景会被压成白底，贴在纸色卡上出现一个白方块。

---

## 两条验收硬线

**意图皮肤**：6 款必须是同一只猫；每款两态的构图、姿态、配件、镜头必须一致，
**只有光、氛围、眼神和少量粒子不同**。摆在现有 14 款旁边不能色温突兀。

**领结**：365 天那张要比 100 天**更旧、更软、更沉**，不是更华丽。
金色、奖牌、彩带都不要 —— 那会把纪念日变成成就系统，而它的设计原则是「不打扰、不打卡」。

完整验收清单在两份 docs 里（各自的「验收清单」一节）。
