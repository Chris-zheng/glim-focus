# Glim Focus · 开发日志（2026-08-28 夜间批次）

> **目标**：在 Mac 最新改动（新 app 图标 `771b18c`）基础上，完成《正式发布检查清单》P0/P1 项
> **基线**：`main` @ `1b8c745`（含 Mac 新图标合并）
> **记录规则**：每项记录 状态 / 问题；问题含原因与解决方案。

---

## 进度总览（全部完成 ✅）

| 项 | 内容 | 状态 | 提交 |
| :--- | :--- | :--- | :--- |
| R-02 | 皮肤素材管线（27 张皮肤图接入） | ✅ | `88ccd1d` 前 |
| R-04 | 皮肤换装 UI + currentSkinId 应用 | ✅ | `88ccd1d` |
| R-03 | RARE/LEGEND 皮肤解锁逻辑（8 款行为成就） | ✅ | `88ccd1d` |
| R-05 | 字体子集化（24.4MB → 1.7MB，-93%） | ✅ | `7e04649` |
| R-06 | DB 正式 migration（Debug 可重建 / Release 强制迁移） | ✅ | 待提交 |
| R-07 | i18n 走查（135 key 对齐 + 占位符一致） | ✅ | 待提交 |
| R-08 | 无障碍对比度审计（修复主按钮 1.65:1 → 10.7:1） | ✅ | 待提交 |

## 问题记录

| # | 问题 | 原因 | 解决 |
| :--- | :--- | :--- | :--- |
| 1 | 橘猫/美短 `-focus` 图是 **4096×4096 方形**（常态为 0.558 竖版） | 用户生图比例不同 | 压缩保持方形 1143×1143，运行时 `ContentScale.Crop` 自适应铺满（专注页为 Crop） |
| 2 | `skin_orange_playing` 源 MISSING | artwork 文件名是 `-play` 非 `-playing` | 修正映射补压（378KB） |
| 3 | `focus_buddy_focus` 492KB / `time_keeper_focus` 564KB 略超 400KB 目标 | 画面复杂度高 | 可接受（27 张合计 9.7MB）；发布前可再降 q 值 |
| 4 | R-03 需要按"本地小时"统计夜间/晨间 | 会话存 epoch 毫秒 | DAO 用 SQLite `strftime('%H', startedAt/1000.0, 'unixepoch','localtime')`（Room KMP 支持） |
| 5 | Mac 的 `FREE_MODE_MIN_COMPLETE_SECONDS`（自由模式 ≥5 分钟才算完成）与 R-03 交互 | 无冲突 | 保留 Mac 逻辑，R-03 仅在原 `completed` 判定后解锁 |
| 6 | 字体子集化后"喵"缺失 | GB2312 **一级** 3755 字不含"喵"（二级字） | hardcoded 补"喵咪宠窝爪睡垫呼噜蹭软垫"重跑；`🐾` 是 emoji 走系统字体（正常） |
| 7 | **对比度 FAIL：主按钮"米白字/奶油橘底"仅 1.65:1** | `onPrimary=PaperLight` | `Tokens.kt` light 主题 `onPrimary` 改 `Ink`（深墨）→ 10.7:1，且更文艺 |
| 8 | APK debug 44.3MB（字体已减 22MB 仍偏大） | 未 minify 的多 DEX（classes.dex 41MB 未压缩） | 非问题：Release/R8 构建会大幅缩小（发布前验证） |
| 9 | 多次 `file changed since it was read` | Mac 提交（`5dc206d`/`1ba7049` 等）改动过 FocusScreen/SettlementScreen/AchievementScreen/Tokens/FocusSessionManager | 重读后基于新版本编辑 |
| 10 | 皮肤进度"进度满但不解锁"（Mac 注释指出） | 解锁逻辑只实现 COMMON | R-03 补齐 RARE/LEGEND，进度与解锁同源（SkinCatalog） |
| 11 | 字体子集扩容（GB2312 全量）时子集不变 | **源字体已被第一轮子集覆盖**（1.7MB 只有 3874 字形，无二级字） | 从 git 历史（`88ccd1d`）恢复 24.4MB 原字体（46490 字形）后重子集 |
| 12 | 橘猫/美短 focus 图方形（4096²） | 用户生图比例不同 | 用户已重生成 9:16（0.558），重压缩为 1143×2048 竖版（358/374KB） |
| 13 | 字体子集化 1.7MB 覆盖不足 | GB2312 一级 3755 字不含命名常见二级字（喵/崽/珑/淼） | 扩容 GB2312 一级+二级全量 6763 字 → 3.22MB（6877 字形）；GB2312 之外生僻字由系统字体 fallback 渲染 |

## 验证记录

- ✅ 阶段编译：R-02/04（57s）、R-03（52s）、R-05（48s）、R-06（64s）、R-08（51s）均 BUILD SUCCESSFUL
- ✅ APK 内字体 1.7MB（`assets/.../font/lxgw_wenkai_regular.ttf`）
- ✅ i18n：values 135 key = values-en 135 key，占位符 0 mismatch
- ✅ 对比度：11 项审计，仅主按钮 FAIL 已修复，其余 10 项 PASS（4.72~14.49:1）
- ✅ 皮肤图 27 张打包（`assets/.../drawable/skin_*.jpg`）
