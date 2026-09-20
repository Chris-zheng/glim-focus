# ⚠️ 工作流变更：main 分支已启用保护，不能再直接 push

**生效时间**：2026-08-30
**影响**：所有推送到 `main` 的操作会被拒绝，必须改走 Pull Request。

---

## 一、你会看到的报错

下次执行 `git push origin main` 时：

```
! [remote rejected] main -> main (protected branch hook declined)
error: failed to push some refs to 'https://github.com/Chris-zheng/glim-focus.git'
```

**这不是权限问题，也不是账号出错**，是分支保护按预期生效了。不需要重新登录或换 token。

---

## 二、新的日常流程

原来的做法（已失效）：

```bash
git add -A
git commit -m "..."
git push origin main          # ← 现在会被拒绝
```

改成：

```bash
# 1. 从最新的 main 开个分支
git checkout main
git pull

git checkout -b feat/你的改动名        # 分支名随意，建议 feat/ fix/ docs/ 开头

# 2. 正常提交
git add -A
git commit -m "..."

# 3. 推分支（不是 main）
git push -u origin feat/你的改动名

# 4. 开 PR
gh pr create --fill                    # 装了 GitHub CLI 用这个
# 没装就打开推送后终端里显示的那个链接，点 "Create pull request"

# 5. 等 CI 两个检查变绿（约 9 分钟），点 Merge

# 6. 合并后清理
git checkout main && git pull
git branch -d feat/你的改动名
```

**不需要别人批准**。Required approvals 设的是 0，你自己点 Merge 就行。

---

## 三、为什么要改

2026-08-28 到 08-30 之间，main 上**连续 8 个提交的 CI 都是红的**，iOS 端完全编译不过。

根因是一行 import：`DatabaseFactory.ios.kt` 用了 `isDebugBuild` 但没导入，
而 `DatabaseFactory.android.kt` 有。在 Android 上开发时 IDE 自动补了 import，
iOS 那份没人编译，所以本地完全看不出问题。

CI 其实**第一时间就报错了**，而且连报 8 次。但因为：

1. 两个检查没设成 required —— 红灯不阻断合并
2. 直接 push 到 main 不经过任何关卡

结果就是在一个编译不过的 main 上又推进了 8 个提交。

**双机分工下，CI 是唯一能同时看到两端的地方。** 现在让它真正具备约束力。

---

## 四、必须两端都绿才能合并

| 检查名 | 内容 |
| :--- | :--- |
| `android-build` | `:androidApp:assembleDebug` |
| `ios-build` | `:shared` iOS 目标编译 + 单元测试 + 完整 `xcodebuild` |

其中 `ios-build` 是你在 Windows 上**无法本地验证**的部分——它存在的意义就是替你把关。
如果 PR 上 `ios-build` 红了，多半是 iOS 端特有的问题（缺 import、缺 opt-in、
Kotlin/Native 限制等），把报错贴出来即可，Mac 端会处理。

---

## 五、紧急情况

CI 本身故障、但必须立刻推 main 时，让仓库管理员执行：

```bash
gh api -X DELETE repos/Chris-zheng/glim-focus/branches/main/protection
```

处理完后必须重新启用。**不要养成绕过的习惯**——这条规则存在的原因就是上一次没人管红灯。

---

## 六、其他没有变化的部分

- 克隆、拉取、切分支、本地构建：完全不变
- tag 的推送：不受影响
- `artwork/`、文档、web/ 的改动：同样走 PR，但通常 CI 很快
