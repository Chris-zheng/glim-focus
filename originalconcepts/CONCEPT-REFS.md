# 概念参考图与 AI 出图提示词

> 配套文档：`PRD-v0.5.md` §6 · `ART-AND-PROGRESSION.md` §E
> 日期：2026-08-15
> 来源：自 `PRD-v0.4.md` §6.5 移出（AUDIT-v0.4 F10：产品设计文档里不该放 80 行 MJ 参数）
> 状态：**内部对齐用，不是交付物**

---

## 0. 使用边界（先读这一节）

### ✅ 可以用来做什么
- 你自己、开发、策划三方对齐"大概长什么样"。
- S1（扁平）与 S3（线稿+平涂+纸纹）的风格取向讨论。
- 低保真布局与视觉密度的参照。

### ❌ 不可以用来做什么

| 禁止事项 | 原因 |
|---|---|
| **作为分享卡 / 表情包 / 任何商用资产的母版** | AI 产物的著作权状态在中国与美国均不稳定；一旦其造型进入商用资产链，权属存疑，且与美术委托书 §E.8「转让完整著作权」直接冲突 |
| **直接用于 App Store 截图或营销素材** | 同上；且中国区对 AI 生成内容有标识义务（图上"AI生成"水印即为此） |
| **未经询问就发给候选美术** | 见下方 §0.1 |

### 0.1 ⚠️ 发给美术之前，先问一句

`D-04（美术合作）是全项目最大的单点风险`。相当一部分插画师明确拒绝以 AI 生成图作为参考或风格锚点，在报价对话里递上一张 AI 图，可能直接终止合作意向。

**默认做法：**
1. 用**真实参考**沟通风格 —— 《猫咪后院》《旅行青蛙》截图 + 本项目色板（`#F7F1E8` / `#F0B27A` / `#9FB3C8`）+ 线稿要求的文字描述。
2. 只有在对方明确表示"可以看 AI 参考"时，才附上本文档的图。

---

## 1. 猫咪形象概念稿（冥想猫 · 幼猫初始态）

![猫咪形象概念稿 · 冥想猫幼猫蜷睡](assets/cat-mascot-concept.png)

### 1.1 已验证成立的部分

这张图最大的价值是**证明了 S3 风格可达**：

- 线稿有"手"的痕迹（粗细不匀、起收笔可见），没有矢量的机械感 ✅
- 纸纹质感成立 ✅
- 头身比接近 1 : 1.2，符合 §4.1 幼猫态 ✅
- 奶白 `#F7F1E8` + 奶油橘 `#F0B27A` 的色板准确 ✅
- 蜷睡姿态、闭眼，符合幼猫态规格 ✅

### 1.2 ⚠️ 与规格冲突、必须随图注明的部分

| 图上是 | 规格要求 | 后果 |
|---|---|---|
| **柔和渐变 / 淡彩晕染**，阴影烘在填色里 | **平涂 + 配色组（color group）** | **这是最危险的一条。** 美术照着这张图画，交付的就是阴影烘死的填色资产 —— 那正是无法参数化换色的做法，**18 形态的成本模型当场失效** |
| 背上一颗暖金光点，标注为"对应 Glim/微光 的世界观" | v0.5 中文名已改为「灯下」，**「微光」已否决** | 说明文字需更新；光点本身保留（Glim 仍是英文首选） |

> **随图必须附上这句话：**
> 「**这张图的柔和渐变不作数。最终资产必须是平涂 + 独立线稿层 + 配色组驱动**，见委托书 §E.3。渐变阴影会让分支换色失效。」

### 1.3 提示词

<details>
<summary>猫咪形象 · 英文 · 适配 MJ / DALL·E / SD</summary>

```
Minimalist hand-drawn line art sketch of an adorable baby kitten curled into a sleeping cat-loaf shape, eyes closed peacefully, round chubby face, small upright triangular ears, tiny whiskers, head much bigger than body (head-to-body ratio about 1:1.2), soft breathing pose, delicate ink line art in a Japanese healing storybook style, FLAT cel-shaded cream-white fur with gentle warm orange accents and NO gradient shading, a single tiny warm golden glowing light resting softly on the kitten's back, centered composition on warm cream paper texture, generous negative space, cozy calm dreamy mood, concept art for a cozy focus app mascot, no text, no watermark
```

> **v0.5 修改**：原提示词会产出渐变淡彩，已加入 `FLAT cel-shaded ... NO gradient shading` 以贴近 S3 的平涂要求。若仍出渐变，说明该模型难以稳定产出平涂 —— 那就更不该拿它当美术锚点。

**参数建议**
- Midjourney：`--ar 1:1 --style raw --stylize 250 --v 6`
- DALL·E 3：`1024x1024`，style `natural`，quality `hd`
- Stable Diffusion：`MeinaMix` / `AnythingV5`；`DPM++ 2M Karras`，steps 30–40，CFG 7，LoRA `FlatIllustration`

**分支变体（改关键词即可）**
- 晨光猫：`cream-white fur` → `light golden fur (#F3D9A4)`；光点 → `a soft sun-shaped glow pattern on the back`
- 夜行猫：`cream-white fur` → `deep indigo fur (#2E3A5C)`；`warm golden` → `cool moonlight silver`
- 学霸猫：保留底色，加 `tiny round eyeglasses on the forehead`

</details>

---

## 2. App 界面概念稿（4 屏）

![App 总体界面概念稿](assets/app-ui-wireframe-concept.png)

| 屏 | 对应 § | 核心元素 |
|---|---|---|
| 首页 · 猫的房间 | §4.6 / §5 / §6.1 | 房间背景（位图）、猫居中、底部大圆「开始专注」、墙上小物件 |
| 专注中 | §5 | 大号倒计时、猫趴睡、白噪音开关，其余 UI 全隐藏 |
| 统计 | §4.2 / §11 | 分支进度条、头像、成长时间线入口 |
| 徽章墙 | §4.4 | 见下方 ⚠️ |

### 2.1 ⚠️ 与规格冲突的部分

| 图上是 | 规格要求 | 说明 |
|---|---|---|
| 徽章＝**通用奖杯图标**，且是**独立一屏** | §4.4：徽章是**实体小摆件**（沙漏 / 黄铜日轮别针 / 打结红绳），长在**房间墙上的木架**里 | 画成奖杯并单列一屏，等于把 §4.4 最省成本的设计（一份资产同时是成就系统和房间装饰）还原成普通成就页 |
| 首页是**橘猫**；形象图是**奶白猫** | 冥想猫初始态 `#F7F1E8` 奶白 | **两张概念图彼此也不一致**，一起发出去会造成困惑 |
| 首页猫是成猫比例 | 首次打开应是幼猫态 1 : 1.2 | —— |
| 缺**结算页**与**睁眼 / 进化时刻** | §4.1 称睁眼是"全产品最重要的 3 秒" | 所谓"关键路径"漏掉了关键的那两屏 |

**v0.5 待补：** 重出一版 4 屏，把徽章墙改为"房间木架上的实体小摆件"，并补结算页与睁眼时刻两屏（可做成 6 屏）。

### 2.2 提示词

<details>
<summary>App 界面 · 英文 · 适配 MJ / DALL·E / SD</summary>

```
Hand-drawn minimal line wireframe concept sketch of a cozy focus-timer mobile app, four smartphone screens laid out in a horizontal row on warm cream paper: screen one is a cozy cat room with a small cream-white sleeping kitten in the center, a large round start-focus button at the bottom and a wooden wall shelf holding tiny keepsake objects (an hourglass, a small brass sun pin, a knotted red cord); screen two is a focus timer with a large countdown number, a sleeping cat and a small speaker icon for white noise; screen three is a statistics screen with several small horizontal progress bars and a tiny cat avatar; screen four is a settlement screen showing the kitten opening its eyes for the first time with a soft glow. Thin black ink outline doodle style, FLAT warm color hints of cream, soft orange and light blue-grey, no gradient shading, clean uncluttered minimal layout, abstract scribble placeholder lines where text would be, no readable text, no letters, cozy healing atmosphere, product wireframe concept sketch
```

> **v0.5 修改**：徽章由 `shelf trophy icons` 改为 `wooden wall shelf holding tiny keepsake objects`；第四屏由徽章墙改为**结算 / 睁眼时刻**；猫改为 `cream-white`；加 `FLAT ... no gradient shading`。

**参数建议**
- Midjourney：`--ar 3:2 --style raw --stylize 200 --v 6`
- DALL·E 3：`1536x1024`，style `natural`，quality `hd`；单屏用 `1024x1792`
- Stable Diffusion：加 `ControlNet`（canny + depth）锁线框结构；可先单屏再拼接

</details>

---

## 3. 出图注意事项

- 提示词里的 `no text / no readable text` 是关键 —— 避免 AI 在 UI 控件里生成乱码中文。
- 若只要单屏，去掉 `four smartphone screens laid out in a horizontal row`。
- 每次出图后，先对照 §1.2 / §2.1 的冲突表检查一遍，再决定要不要给别人看。
