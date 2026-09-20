# Glim Focus · Android Studio 测试步骤说明

> 适用版本：`v0.1.0-test1`（提交 `611668f`）｜更新：2026-08-26  
> 对应测试用例：见《Glim Focus · 测试文档 v0.1》§三（TC-01 ~ TC-17）

---

## 一、前置要求

| 项 | 要求 | 说明 |
| :--- | :--- | :--- |
| Android Studio | 建议 **2025.2 及以上**（支持 AGP 9.1 / Kotlin 2.4） | 过低版本无法解析 Gradle 脚本 |
| JDK | Android Studio 自带 JBR 21 即可（无需单独装） | 若提示 JDK 问题，Settings → Gradle → Gradle JDK 选 21 |
| Android SDK | API 36/37 平台（`local.properties` 已指向本机 SDK） | 项目 compileSdk=37；缺平台时 AS 会提示安装 |
| 设备 | 真机（推荐）或模拟器（API 33+） | 专注计时建议真机测（模拟器可测但宽容保护/耗电不准） |

---

## 二、打开项目

1. **File → Open**，选择仓库根目录（`D:\MyProject\Glim`），打开后等待 **Gradle Sync** 完成（首次较慢，需下载依赖）。
2. Sync 成功标志：无红色错误；右侧 Gradle 面板可展开 `androidApp` / `shared`。
3. 若 Sync 报错：菜单 **File → Sync Project with Gradle Files** 重试；仍失败则 **File → Invalidate Caches / Restart**。

> 注：本项目是 KMP 工程（`shared` 为共享模块）。Android 入口在 `androidApp` 模块，**运行配置选 androidApp，不要选 shared**。

---

## 三、运行 App

1. 顶部运行配置下拉框 → **androidApp**（若未出现，点 "Add Configuration" → Android App → Module 选 `androidApp`）。
2. 选择目标设备（真机需开启 USB 调试；模拟器请先创建 AVD）。
3. 点 ▶ **Run**（或 Shift+F10）。构建产物：`androidApp/build/outputs/apk/debug/androidApp-debug.apk`。

**首次运行注意**：Kotlin 编译 + Room KSP 处理较慢（1~3 分钟），属正常；控制台出现 `Kotlin daemon tsmarker AccessDenied` 警告可忽略（不影响构建结果）。

---

## 四、测试步骤（按用例顺序）

### 4.1 首页（TC-01）
启动 App → 应显示 🐱、"幼猫 · 缅因猫"、"今日专注 0 分钟"、"开始专注"。无崩溃即通过。

### 4.2 专注设置（TC-02 ~ TC-04）
点"开始专注" → 设置页：
- 点选任意意图（学习/深度工作/阅读/编程/创意/冥想）→ 选中态高亮（TC-03）
- 点选时长 15/25/45/60/90 → 选中态高亮；点"自由" → 选中"自由"（TC-04）

### 4.3 专注进行（TC-05 ~ TC-09）
选 15 分钟 + 任意意图 → 点"开始"：
- **TC-05**：大数字从 15:00 递减，观察 1 分钟误差 ≤1 秒
- **TC-06**：单击时间区域 → 变正计时（数字递增），下方提示切为"正计时"；再单击切回
- **TC-07**：双击时间区域 → 数字变 ◕，提示"隐形微光模式"；再双击恢复
- **TC-09**：按住底部圆形按钮 2 秒松手 → 进度环回零、不结算、计时继续
- **TC-08**：按住圆形按钮不放 5 秒 → 进度环走满 → 弹结算窗

### 4.4 宽容保护（TC-10 / TC-11）
- 专注中按 Home 键切出（勿杀进程），**5 秒内**点回 App → 计时继续、无弹窗（TC-10）
- 专注中切出，等 **25 秒**再点回 → 弹温馨结算窗（TC-11）

### 4.5 结算与数据（TC-12 ~ TC-15）
- **TC-12**：重新开始一次 1 分钟倒计时并等它自然归零 → 自动弹结算窗
- **TC-13**：点"完成"回首页 → "今日专注 X 分钟"数值已增加（实时）
- **TC-14**：从最近任务划掉 App 重启 → 今日分钟与猫咪 EXP 保留
- **TC-15**：累计专注满 5 分钟后查看首页 → 形态从"幼猫"变"成猫"

### 4.6 长测项（TC-16）
累计专注达 3 小时 → 结算弹窗提示"解锁新皮肤：橘猫"。可临时用模拟器"快进"不便时，改为多轮短专注累计（数值调优留待上线）。

---

## 五、测试结果反馈

1. 对照《测试文档 v0.1》§5.3 记录每个用例结果。
2. 发现问题按 §5.2 模板登记（含复现步骤 + 截图/Logcat）。
3. Logcat 定位：控制台底部 "Logcat" 页，包名过滤 `com.chaozheng.glim`；崩溃抓取 `AndroidRuntime` 段。

---

## 六、常见问题

| 现象 | 处理 |
| :--- | :--- |
| Sync 报 `Could not resolve ... room/ksp` | 网络问题，重试 Sync；确认可访问 maven.google.com |
| 运行报 `SDK location not found` | 确认 `local.properties` 存在且 `sdk.dir` 正确 |
| 安装失败 `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | 卸载旧包后重装（签名不同） |
| 界面卡在旧版本 | 先卸载重装，确认安装的是最新 debug APK |
