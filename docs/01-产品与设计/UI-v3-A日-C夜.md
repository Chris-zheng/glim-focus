# UI v3 · 日间 A × 夜间 C（2026-10-27 拍板）

> **一句话**：保留现有 41 张白底水彩猫（一张不重绘），只换 UI 的色彩、字体、间距、圆角。
> 日间走 **A · 纸雕陪伴**（暖纸 / 奶油橘 / 18dp），夜间走 **C · 窗边的纸剧场**（夜窗 / 暖金 / 22dp）。
>
> 色值真源在代码：`shared/src/commonMain/kotlin/com/chaozheng/glim/design/Tokens.kt`。
> 本文只记录决策与映射，改值请改 Tokens 并同步这张表。

## 一、为什么是 A + C，而不是三选一

| 方向 | 结论 | 原因 |
| :--- | :--- | :--- |
| A 纸雕陪伴 | **日间主方向** | 暖纸、克制的信息层级、纸雕猫的可爱度；最贴近现有水彩资产与「手账」定位 |
| B 文字优先 | 不采用为界面主方向 | 冷调编辑纸会削弱陪伴感；它的排版手法可留给日记 / 信件 / 分享卡 |
| C 纸剧场 | **夜间主方向** | 夜窗、暖金、低亮度是真正属于晚上的情绪；日间长期使用会偏重偏暗 |

两个方向共用一副骨架（字号层级、间距刻度、组件结构），只换调色板与圆角 ——
这样切换主题时版式不跳，维护也只有一套。

## 二、映射表

| 角色 | 日间 A | 夜间 C | 代码 |
| :--- | :--- | :--- | :--- |
| paper | `#F2EADF` | `#171A23` | `GlimColors.PaperLight` |
| paperDeep | `#E8DDCD` | `#10131A` | `GlimPalette.paperDeep` |
| card | `#FFFDF8` | `#252635` | `GlimColors.CardWarm` |
| cardAlt | `#F7EFE4` | `#1E2130` | `GlimColors.CardAlt` |
| ink | `#2D2725` | `#F5ECDF` | `GlimColors.Ink` |
| inkSub | `#756A63` | `#C9C0B5` | `GlimColors.InkSub` |
| inkMuted | `#7B6F65` | `#A8A6B0` | `GlimColors.InkMuted` |
| accent | `#D9955F` | `#D8A35D` | `GlimColors.CreamOrange` |
| accentDeep | `#C98B3F` | `#E6BC80` | `GlimColors.CreamOrangeDark` |
| accentInk | `#6F4424` | `#F0D6A8` | `GlimColors.AccentInk` |
| onAccent | `#201A16` | `#201A16` | `GlimColors.OnAccent` |
| border / line | `rgba(117,106,99,.20)` | `rgba(245,236,223,.18)` | `GlimColors.CardBorderWarm` |
| shadow | `rgba(86,56,28,.09)` | `rgba(0,0,0,.30)` | `GlimColors.ShadowWarm` |
| glow | `#FFC978` / 18% | `#FFC978` / 22% | `GlimColors.GlowLight` |
| 圆角 | 18dp | 22dp | `GlimShape.card` |
| 页面留白 | 24dp | 24dp | `GlimSpacing.gutter` |
| 卡片内边距 | 20dp | 20dp | `GlimSpacing.cardPadding` |

### 字体

- 标题 / 数字 / 猫咪说的话：**霞鹜文楷 LXGW WenKai**（现有资源，未换字体文件）。
- 正文 / 数据 / 按钮：系统无衬线（保持可读性与中英混排稳定）。
- 字号层级收紧为编辑式：display 50 / headline 28 / title 19·16·14 / body 16·14·12 / label 14·12·10。
  行距 1.6–1.7，弱标签字距拉开到 1.2sp。夜间沿用同一套字号，只换颜色。

### 间距

新增 `GlimSpacing`（2/4/8/12/16/20/24/32/40）作为唯一刻度。
首页、卡片、专注面板已按这套刻度重排；日间与夜间共用，避免昼夜切换时布局跳动。

## 三、猫图怎么处理（不改图）

- **首页**：猫图**整幅作背景**（等比铺满宽度、完整不裁切），白底映射为纸色后与页面无缝。
  文字区不再使用卡片或边框 —— 顶部与底部各一层「纸色 → 透明」渐变，让文字直接融进画面。
  圆形小键也只留图标本身，没有底色和描边。
- **日间**：白点映射为页面纸色，水彩的纸纹保留，画面没有白色方块。
- **夜间**：同一张图映射为一层被月光照亮的夜窗（比页面纸略亮一档），
  叠加午夜蓝与暖金月光；猫还是那只猫，只是被夜色罩住 —— 不重绘、不做剪影、不换图。
- **专注页夜间**：整幅水彩压暗成夜窗，文字切到场景暖米白。

> 实现注意：iOS 上 `drawImage` 的 `BlendMode.Multiply` 在部分绘制层里不生效（真机实测白底原样保留）。
> `design/Paper.kt` 用颜色矩阵把白点映射到纸色，并在需要时加一个 `CompositingStrategy.Offscreen`
> 绘制层；这是渲染兼容层，不是设计选择。

## 四、落地文件

| 文件 | 改动 |
| :--- | :--- |
| `design/Tokens.kt` | 调色板 v3（日 A / 夜 C）、排版 v3、`GlimSpacing`、`GlimShape`、主题槽位补齐 |
| `design/Paper.kt` | `drawArtworkContain`、纸色颜色矩阵、`PaperCard` 圆角/内边距 |
| `design/cozy/CozyCard.kt` | 圆角跟主题（18/22）、夜间无投影、描边/底色走 palette |
| `design/cozy/WashiTape.kt` | 胶带默认色走 palette |
| `design/CatBreath.kt` | `rememberCatBreathScale`：Canvas 内缩放，避免离屏层破坏叠底 |
| `ui/home/HomeScreen.kt` | 首页：猫图整幅作背景、文字区只用渐变融入（无卡片/边框）、小键去底去描边 |
| `ui/focus/FocusScreen.kt` | 夜间专注压成夜窗；设置页日夜对比度；浅色插画上固定深墨 |
| `ui/diary/DiaryScreen.kt` | 空白本子的墨色固定为浅纸深墨 |
| `ui/paywall/PaywallScreen.kt` | 顶部猫图改为相纸 + 纸色映射（夜间不刺眼） |

## 五、验证

- iOS 模拟器（iPhone 17 Pro）真机截图：
  [`tools/design-spike/glim-ui-2026-10/after/`](../../tools/design-spike/glim-ui-2026-10/after/)
  - 首页 [日间](../../tools/design-spike/glim-ui-2026-10/after/home-day.png) / [夜间](../../tools/design-spike/glim-ui-2026-10/after/home-night.png)
  - 专注 [日间](../../tools/design-spike/glim-ui-2026-10/after/focus-day.png) / [夜间](../../tools/design-spike/glim-ui-2026-10/after/focus-night.png)
  - 日记 [日间](../../tools/design-spike/glim-ui-2026-10/after/diary-day.png) / [夜间](../../tools/design-spike/glim-ui-2026-10/after/diary-night.png)
  - 对照板 [首页](../../tools/design-spike/glim-ui-2026-10/after/board-home-day-night.png) / [专注](../../tools/design-spike/glim-ui-2026-10/after/board-focus-day-night.png)
- `./gradlew :shared:iosSimulatorArm64Test` 通过。

## 六、未做 / 后续

- 猫图一张未改；如果 A 要成立得更彻底，未来仍值得做一次「基础猫 + 配件 + 配色」的模块化精修。
- 结算页、分享卡、成就页、设置页已随调色板/排版自动昼夜切换，但尚未逐屏做版式重排。
- 本轮没有改文案；A 的原型文案（「陪它坐一会儿」等）留待文案走查。
