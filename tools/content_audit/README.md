# 内容审计 / Golden Set / 复核队列

零依赖的本地与 CI 内容门禁，覆盖：

- `shared/src/commonMain/composeResources/values*/strings.xml`
- `androidApp/src/main/res/values*/strings.xml`
- `iosApp/GlimWidget/*.lproj/Localizable.strings`
- `DiaryTemplates.kt` / `LetterGenerator.kt` 的模板
- 其余 Kotlin / Swift 源码里的用户可见字符串（进入复核队列）

## 命令

```bash
# 生成报告（不阻断）
python3 tools/content_audit/audit.py

# CI 口径：违规或 golden 反例失败时退出 1
python3 tools/content_audit/audit.py --check

# 生成并直接打开复核队列
python3 tools/content_audit/audit.py --open
```

报告位置：`build/content-audit/index.html`（CI artifact 名称：`content-audit-report`）。

## 三类结果

| 状态 | 含义 | 是否阻断 CI |
| :--- | :--- | :--- |
| `violation` | 命中禁词/内疚语气/连续天数等硬规则 | 是 |
| `review` | 命中依恋/催促类表达，或源码硬编码文案 | 否 |
| `pass` | 未命中任何规则 | 否 |

## Golden Set

- `golden.json` 是**审计规则自己的反例集**：固定文本 → 期望 `pass / review / violation`，
  并尽量钉住具体规则 id。规则改错时会先在这里失败。
- 日记生成的 golden set 在 `shared/src/commonTest/.../DiaryGoldenSetTest.kt`：
  固定 UTC 时区、随机种子与内存历史，把完整输出钉死。模板改动会让它变红，
  必须显式更新 golden，而不是静默替换用户已经读过的话。

## 改规则时

1. 先加/改 `golden.json` 的反例；
2. 再改 `rules.json`；
3. 跑 `python3 tools/content_audit/audit.py --check`；
4. 打开 `build/content-audit/index.html`，确认复核队列里没有误报；
5. 文案/模板本身改动时，同步更新 `DiaryGoldenSetTest` 的期望输出。
