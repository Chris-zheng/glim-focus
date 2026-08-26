# 业务逻辑审计报告 & 验证清单

> 日期：2026-08-21
> 范围：完整业务流程（成长 / 皮肤 / 装饰）+ reset 持久化 + 阶段文案同步
> 结论先行：**reset 数据库逻辑本身完整**；用户报告的"reset 后猫仍成长"根因是 `STAGE_IMAGE.kitten` 显示成年猫（阶段无视觉区分），已修复。

---

## 一、已修复问题

### P1 · reset 后猫不恢复初始（根因已修）

**审计结论**：`resetDatabase`（`src/db/client.ts:114`）逻辑完整——
```ts
for (const t of ['sessions','profile','branch_progress','daily_stats','badges','settings','meta', MIG_TABLE]) {
  sqlite.execSync(`DROP TABLE IF EXISTS ${t}`);
}
initDatabase(now); // 重建默认 profile：stage=kitten, minutes=0, awakened=false, firstSessionCompletedAt=null
```
- 全项目无 AsyncStorage/MMKV（仅 SQLite）→ 无遗漏持久化
- `useGlim.reset`（`useGlim.ts:324`）：`resetDatabase + committed=null + lastPlan=null + loadSnapshot` 完整

**根因**：`STAGE_IMAGE` 5 阶段统一指向 `01-meditation-keyed`（睁眼成年猫）→ reset 后 `stage=kitten` 但显示**成年猫** → 视觉上"没恢复"。

**修复**（`placeholderAssets.ts`）：
```ts
kitten:   placeholder/kitten.png   // 闭眼幼猫（未睁眼语义）
eyesOpen: placeholder/eyesOpen.png // 睁眼幼猫
growth/midway/adult: skins-v2-keyed/01-meditation.png  // skin-V2 成年基础
```
→ reset 后 stage=kitten 显示**闭眼幼猫** ✓

### P2 · 阶段形态与文案不同步（根因已修）

**映射表（修复后）**：

| 阶段 | 形态资源 | 文案（en） | 语义同步 |
|---|---|---|---|
| kitten | `placeholder/kitten.png` 闭眼幼猫 | 'Kitten' / home.asleep「还没睁开眼」 | ✅ 未睁眼 |
| eyesOpen | `placeholder/eyesOpen.png` 睁眼幼猫 | 'Eyes Open' | ✅ 睁眼 |
| growth | `skins-v2-keyed/01-meditation.png` 成年 | 'Growing' | ⚠️ 成年形态（skin-V2 无半成年资源） |
| midway | 同 growth | 'Midway' | ⚠️ 同上 |
| adult | 同 growth | 'Adult' | ✅ 成年 |

> 注：growth/midway 用成年形态是**资源缺口**（skin-V2 只有 kitten/eyesOpen 幼猫 + 成年 12 分支，无中间形态）。文案 'Growing'/'Midway' 与成年形态的细微错位需美术补中间阶段资源（或产品确认接受）。

---

## 二、皮肤赋予逻辑审计

### 现状
| 环节 | 实现 | 状态 |
|---|---|---|
| **获取** | `progress.ts applySession`：12 分支推进 → tier 达成（单调不降）→ `branch_progress.tier` 持久化 | ✅ 完整（纯函数 + 持久化） |
| **切换** | **无正式 UI**。`wornBranch` 恒默认 'meditation'（DevPanel 的 setBranch 仅本地 state，不写库） | ⚠️ 商店 P2 未启用（设计预期） |
| **权限** | 无校验（正式流程无法切到未达成分支） | ⚠️ P2 商店实现时需加：`tier>=1` 才可穿戴 |

### 边界条件（P2 商店实现时须覆盖）
- 未达成分支（tier=0）→ 不允许穿戴该皮肤
- 达成后 → 默认自动穿戴最新解锁分支（或保留当前）
- reset 后 → wornBranch 回 'meditation'
- DevPanel 写库与正式流程同路径（`devSetTier` 直写 branch_progress）✓

---

## 三、装饰物品赋予逻辑审计

### 现状
| 环节 | 实现 | 状态 |
|---|---|---|
| **解锁** | 36 件叙事物件按 tier 条件显示（`ShelfObjects` slots：`got`=已得 / `outline`=临近线稿 / `empty`=不显示） | ✅ 未激活不显示 |
| **穿戴/卸下** | 无独立穿戴系统（物件是分支进度展示，随 tier 自动显隐） | ✅ 设计预期（非装备系统） |
| Decorations 盆栽 | 组件未被任何屏幕引用 | ✅ 无泄漏显示 |

---

## 四、完整业务流程验证清单

### A. 猫生产流程（诞生 → 成长）
| # | 场景 | 预期 | 状态 |
|---|---|---|---|
| A1 | 首次启动 | stage=kitten，闭眼幼猫，未睁眼文案 | ✅ |
| A2 | 首次专注完成（outcome=completed） | `firstSessionCompletedAt` 写入 → eyesOpen（睁眼幼猫） | ✅ |
| A3 | 累计计入分钟达 90 | growth | ✅ |
| A4 | 达 300 / 600 | midway / adult | ✅ |
| A5 | 未完成 session（interrupted） | 不计入累计分钟（Q2） | ✅ |
| A6 | **reset** | 全部表清空 → stage=kitten 闭眼幼猫 | ✅ 已修 |
| A7 | reset 后立即重启 App | loadSnapshot 读新库 → kitten | ✅ |
| A8 | 进阶动画（settle evolve） | tierUps 驱动 evolve 动画 | ✅ |
| A9 | 边界：stage 阈值临界（89/90 分钟） | 未达不进阶，恰达即进阶 | ✅（progress 纯函数） |

### B. 皮肤赋予
| # | 场景 | 预期 | 状态 |
|---|---|---|---|
| B1 | 某分支达成 tier1 | 该分支形态可显示（tier>0 → BRANCH_IMAGE） | ✅ |
| B2 | 分支归零 | **已得阶不收回**（resolveTier 单调） | ✅ |
| B3 | 切换分支 | 正式流程无入口（P2）；DevPanel 本地选择 | ⚠️ P2 |
| B4 | 权限：未达成分支穿戴 | 当前不可达（无入口）；P2 需校验 tier>=1 | ⚠️ P2 |
| B5 | reset 后 | branch_progress 清空 → 所有分支 tier=0 → 统一冥想猫 | ✅ |

### C. 装饰物品赋予
| # | 场景 | 预期 | 状态 |
|---|---|---|---|
| C1 | tier0（未获得） | 该 tier 物件不显示（empty） | ✅ |
| C2 | 临近（isNear 命中） | 线稿版显示（tint 染墨「在路上」） | ✅ |
| C3 | 已获得 | 彩色版显示 | ✅ |
| C4 | 所有 tier 达成 | 3 件全显示 | ✅ |

---

## 五、验证/修复动作记录

| 文件 | 动作 |
|---|---|
| `src/components/cat/placeholderAssets.ts` | STAGE_IMAGE 阶段区分（kitten/eyesOpen 幼猫 + 成年 skin-V2） |
| `src/db/client.ts` resetDatabase | 审计确认完整（未改） |
| `src/state/useGlim.ts` reset | 审计确认完整（未改） |

## 六、遗留项（需产品/美术决策）
1. **growth/midway 形态**：skin-V2 无半成年资源，文案 'Growing'/'Midway' 与成年形态微错位 → 美术补资源或产品接受
2. **皮肤切换 UI**：P2 商店实现时需补"权限校验（tier>=1）+ 切换 + 卸下"
3. **Decorations 组件**：未被使用，可删或留作 P2 商店装饰位
