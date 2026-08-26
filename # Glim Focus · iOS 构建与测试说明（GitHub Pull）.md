# Glim Focus · iOS 构建与测试说明（GitHub Pull 流程）

> 适用版本：`v0.1.0-test1`（提交 `611668f`）｜更新：2026-08-26  
> 对应测试用例：见《Glim Focus · 测试文档 v0.1》§三（TC-01 ~ TC-17，与 Android 一致）  
> 说明：**iOS 构建必须在 macOS + Xcode 上执行**；本文档先讲推送，再讲 Mac 拉取构建与测试。

---

## 一、前置要求（Mac 侧）

| 项 | 要求 | 说明 |
| :--- | :--- | :--- |
| macOS | 较新版本（支持 Xcode 26.x） | 模板 CI 使用 Xcode 26.3 |
| Xcode | 26.x | 首次打开需同意许可 |
| JDK | 17 或 21，且 `JAVA_HOME` 已设置 | Xcode 构建阶段会调 Gradle 编译 shared 框架 |
| git | 自带 | |
| 网络 | 可访问 GitHub / Maven / Google | 首次构建下载依赖较久 |

---

## 二、第一步：把代码推送到 GitHub（在 Windows/开发机上执行）

```bash
cd D:\MyProject\Glim

# 1) 关联远程仓库（GitHub 新建空仓库后执行一次）
git remote add origin https://github.com/Chris-zheng/glim-focus.git

# 2) 推送 main 分支 + 标签（含 v0.1.0-test1）
git push -u origin main --tags
```

> 若之前未配置 GitHub 凭据：Windows 建议装 [Git Credential Manager](https://github.com/git-ecosystem/git-credential-manager)（Git for Windows 自带），首次 push 弹窗登录即可。

---

## 三、第二步：Mac 上拉取并构建

### 方式 A：命令行（推荐，步骤清晰）

```bash
# 1) 克隆
git clone https://github.com/Chris-zheng/glim-focus.git
cd glim-focus

# 2) 确认 JDK（Xcode 构建 shared 框架需要）
java -version        # 若无 java：brew install --cask temurin@21 或 openjdk@21
echo $JAVA_HOME      # 为空则 export JAVA_HOME=$(/usr/libexec/java_home -v 21)

# 3) 命令行构建到模拟器（无需签名）
cd iosApp
xcodebuild -scheme iosApp -configuration Debug \
  -sdk iphonesimulator -arch arm64 \
  CODE_SIGNING_ALLOWED='NO' build

# 4) 安装到模拟器（构建产物路径视 DerivedData 而定）
open -a Simulator
xcrun simctl install booted <上一步产物路径>/iosApp.app
xcrun simctl launch booted com.chaozheng.glim
```

### 方式 B：Xcode 图形界面（真机/模拟器通用，推荐日常调试）

1. `open iosApp/iosApp.xcodeproj`
2. **真机测试必须配置签名**：打开 `iosApp/Configuration/Config.xcconfig`，填入你的 Apple 开发者 Team ID：
   ```
   TEAM_ID=你的10位TeamID
   BUNDLE_ID=com.chaozheng.glim
   APP_NAME=Glim Focus
   ```
   （Team ID 在 developer.apple.com → Membership 页查看；仅模拟器可留空 + 关闭签名）
3. 顶部选择目标：**iosApp → 任一 iPhone 模拟器 / 你的真机**
4. **Cmd+R 运行**（首次构建 shared 框架较慢，属正常）

---

## 四、测试步骤（iOS，与 Android 用例一致）

| 用例 | 操作 | 预期结果 |
| :--- | :--- | :--- |
| TC-01 | 启动 App | 首页 🐱 / "幼猫 · 缅因猫" / "今日专注 0 分钟" |
| TC-02~04 | 开始专注 → 选意图/时长 | 选中态正确 |
| TC-05 | 15 分钟倒计时 | 15:00 递减，误差 ≤1s |
| TC-06/07 | 单击切模式 / 双击隐形 | 切换生效 |
| TC-08/09 | 长按 5 秒结算 / 提前松手取消 | 结算弹窗 / 取消 |
| TC-10/11 | 切出 <20s 返回 / >20s 返回 | 继续 / 温馨结算 |
| TC-12/13 | 自然归零 / 完成回首页 | 自动结算 / 今日分钟刷新 |
| TC-14 | 上滑杀进程重开 | 数据保留（Room 持久化） |

**iOS 专项检查**：
- 首次启动数据库创建正常（无闪退）——验证 `BundledSQLiteDriver` 接入（KNW-05）
- 隐形微光模式、长按进度环在 iOS 渲染正常
- 切出/切回（Home 键/上滑）宽容保护行为与 Android 一致

---

## 五、构建/运行常见问题

| 现象 | 处理 |
| :--- | :--- |
| 构建失败：`Please set JAVA_HOME` | 终端 `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`；Xcode 内可在 Build Phase 前设置，或重启 Xcode |
| 首次构建极慢 / 卡在 Gradle | 正常，需下载 Gradle 发行版 + 依赖（几百 MB）；保持网络通畅 |
| 真机报签名错误 | 检查 Config.xcconfig 的 TEAM_ID；Xcode → Signing & Capabilities 重新选 Team |
| `bundle id` 冲突 | 真机上若已装同名包，先卸载 |
| 模拟器白屏 | 等待首次构建完成；清理 DerivedData 后重试（Xcode → Preferences → Locations 查看路径） |
| 编译错误与 Android 不一致 | 以最新 `main` 为准先 `git pull`；仍失败则截图报给开发 |

---

## 六、拉取最新版本的流程（以后每轮）

```bash
cd glim-focus
git pull origin main --tags     # 拉最新代码 + 新标签
# 重新构建运行（方式 A 或 B）
```

> 测试通过后开发会在 GitHub 打新 tag（如 `v0.1.0-test2`），你只需 `git pull --tags` 即可拿到对应版本。

---

## 七、验收口径

- **P0 用例（TC-01/02/05/08/10/11/12/13/14）全部通过** = 本轮验收通过
- 通过后通知开发，进入 Phase 1（账号同步）；P0 失败项按《测试文档 v0.1》§5.2 登记反馈
