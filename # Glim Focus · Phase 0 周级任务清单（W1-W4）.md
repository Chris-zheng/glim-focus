# Glim Focus · Phase 0 周级任务清单（W1–W4）

> **周期**：2026-09-01 ~ 09-27（4 周）｜**执行人**：单人全栈  
> **对应**：《Glim Focus · 双端开发进度计划表 v1》Phase 0 / 里程碑 M0  
> **出口标准（M0 DoD）**：双端空壳可构建；共享层双端编译通过；包名 `com.chaozheng.glim` 注册完成；素材管线方案定稿；CI 双端构建跑通  
> **2026-08-26 决策**：旧 Android 代码**弃用**（兼容性风险），**从零构建**；先出 Android 可测版本，iOS 由开发者本机验证；原"迁移/回归"任务全部改为"按 v1.2 文档重实现"。

---

## 0. 开工前硬性检查（决定了 iOS 侧可行性与工期）

| # | 检查项 | 若不满足的后果 | 预案 |
| :--- | :--- | :--- | :--- |
| 0.1 | **macOS + Xcode 可用**（本地 iOS 开发前提） | iOS 无法本地编译/真机调试，Phase 2 验证日失效 | 立即采购 Mac mini / 云 Mac；或全程依赖 GitHub Actions macOS runner + 远程签名（真机验证受限，风险高，不推荐） |
| 0.2 | **Apple Developer Program 申请**（$99/年） | 账号审核 1~2 周，拖到 W3 会影响证书/TestFlight | **W1 第一天提交**，其他工作并行 |
| 0.3 | Google Play Console 注册（$25 一次性） | 影响 M4 发布，不影响开发 | W1 完成 |
| 0.4 | 工具链版本确认：JDK 17+、Kotlin 2.x、CMP 1.8+、Android Studio、Xcode 16+ | CMP 版本兼容问题会吃掉大量排错时间 | W1 用官方模板先验证一套"能编译的最小工程"，再动业务代码 |

---

## 1. 每周时间预算（约 42h，单人）

| 投入方向 | 每周预算 | 说明 |
| :--- | :---: | :--- |
| 共享层 + Android | ~22h | 主战场，共享层优先原则 |
| iOS 侧 | ~8h | 含**每周固定「iOS 验证日」**（至少半天，建议周三或周四下午） |
| 后端 / CI / 素材 | ~8h | Supabase、流水线、素材管线脚本 |
| 文档 / 验收 / 缓冲 | ~4h | 里程碑检查点、决策归档、意外缓冲 |

> 每周五下午固定做**双端构建 + 本周检查点复盘**，不允许把问题拖到下周。

---

## 2. 周级任务分解

### W1（09-01 ~ 09-07）｜环境与工程奠基

| # | 任务 | 关键交付物 | 验收检查点 |
| :--- | :--- | :--- | :--- |
| 1.1 | 提交 Apple Developer 申请（第一天）；注册 Google Play Console | 账号在途/就绪 | 申请已提交（0.2） |
| 2.1 | 包名 `com.chaozheng.glim` 注册预留：App Store Bundle ID + Play applicationId | 双端标识注册记录 | 两商店可查 |
| 2.2 | 确认 macOS/Xcode 环境（0.1）；安装 JDK/Kotlin/CMP 工具链 | 工具链清单 | 官方 CMP 模板在本机编译通过 |
| 2.3 | 创建 monorepo：`shared/` + `androidApp/` + `iosApp/` + `backend/`，Git 分支策略、README、.gitignore | 仓库骨架 | 空仓可提交 |
| 2.4 | 用 CMP 官方模板初始化 KMP 工程，验证 shared 逻辑在 Android 与 iOS(K/N) 双端编译 | **双端 Hello World** | Android APK 安装运行；iOS 模拟器运行 |
| 2.5 | 梳理现有 Android 代码资产：模块清单、依赖清单、Android-only API 清单（Context/资源/系统服务） | 代码资产清单 | 为 W2 迁移提供依据 |

**W1 检查点**：✅ 双端 Hello World 跑通；包名注册完成；Apple 账号已提交。

### W2（09-08 ~ 09-14）｜数据模型与共享逻辑迁移（同步地基）

| # | 任务 | 关键交付物 | 验收检查点 |
| :--- | :--- | :--- | :--- |
| 2.1 | **Room → Room KMP 迁移**：现有 DAO/Entity 迁入 `shared/` | shared 数据层 | shared 在双端编译通过 |
| 2.2 | **数据模型改造（地基关键）**：全部实体改 **UUID 主键 + `updated_at` + `tombstone` 软删除**；`focus_session` 增加**会话幂等键** | 数据模型 v1、迁移文档 | 旧数据可迁移；模型评审通过 |
| 2.3 | 从零实现业务骨架（数据层先行）：计时引擎核心模型、猫咪 EXP/等级、意图标签定义 | shared 业务层骨架 | Android 端数据层读写跑通 |
| 2.4 | Supabase 项目创建 + **Schema v1**：`users` / `devices` / `sync_meta` / `focus_sessions`；RLS 策略初稿 | Schema 迁移脚本、RLS 文档 | Schema 评审通过 |
| 2.5 | **design tokens 仓库**：色彩 / 动效参数（呼吸 1200~1800ms 等）/ 间距 / 字号，双端共用常量源 | tokens 模块 | Android/iOS 引用同一常量 |

**W2 检查点**：✅ shared 数据+业务层双端编译；Schema v1 定稿；旧数据迁移验证通过。

### W3（09-15 ~ 09-21）｜双端壳 + CI + 素材管线

| # | 任务 | 关键交付物 | 验收检查点 |
| :--- | :--- | :--- | :--- |
| 3.1 | Android Compose UI 迁入 shared（CMP 化）：替换 Android-only API 为 expect/actual | shared UI 层 | 主页/专注页在 Android 跑通 |
| 3.2 | iOS 工程骨架完成：CMP iOS target + Xcode 工程配置；空壳真机可安装 | iOS 空壳 | 真机 Debug 包安装成功 |
| 3.3 | **CI 双端流水线**：GitHub Actions（Android assembleDebug + iOS framework/ipa 构建）+ fastlane 基础配置 + 产物 artifact | CI workflow | 一次 push 产出双端构建产物 |
| 3.4 | **素材管线**：38 张分类清单 + 皮肤命名映射定稿；压缩方案验证（7~10MB JPG → WebP <500KB 样例）；背景处理方案决策（推荐整幅插画融入氛围背景） | 素材清单、压缩样例、方案文档 | 样例达标；方案定稿 |
| 3.5 | 版权登记：artwork 来源（AI 生成/外包）商用条款确认并留档 | 版权登记记录 | 合规留档完成 |

**W3 检查点**：✅ 双端构建过 CI；素材管线方案定稿；iOS 真机可装。

### W4（09-22 ~ 09-27）｜收口、回归与 M0 验收

| # | 任务 | 关键交付物 | 验收检查点 |
| :--- | :--- | :--- | :--- |
| 4.1 | 素材管线落地脚本：批量压缩 38 张 → 多密度（mdpi~xxxhdpi）输出 | 资源包、管线脚本 | 全部素材达标入库 |
| 4.2 | **基础骨架验收（从零构建）**：数据层读写验证（插入会话/查询今日时长）、首页占位展示、Android 构建绿；v1.2 功能清单按 Phase 2 逐个重实现 | 骨架验收记录 | 数据读写 + 首页 + 构建通过 |
| 4.3 | **iOS 渲染冒烟**：呼吸光晕/粒子在 iOS 模拟器性能初测（R2 风险缓解） | 冒烟报告 | 记录基线，异常项列入 Phase 2 |
| 4.4 | 决策归档：D1–D11 定稿确认、本清单执行留痕 | 决策归档文档 | 全部 ✅ |
| 4.5 | **M0 出口评审**：对照 §3 清单逐项核对；Phase 1 启动准备（Supabase Auth 实际配置、同步引擎设计细化） | M0 评审结论 | 全部 DoD 达成 |

**W4 检查点**：✅ M0 全部 DoD 达成，进入 Phase 1（09-28 起，M1 账号与同步打通）。

---

## 3. M0 出口检查清单（09-27 前逐项打勾）

- [ ] 包名 `com.chaozheng.glim` 已在 App Store + Play Store 注册预留
- [ ] KMP 工程（shared/androidApp/iosApp）在双端编译通过，Hello World + 真机可装
- [ ] 数据模型：UUID 主键 + `updated_at` + tombstone + 会话幂等键 完成
- [ ] **Glim 基础骨架构建通过**（数据模型 + Room + 首页占位），Android 构建绿（从零构建）
- [ ] Supabase Schema v1（users/devices/sync_meta/focus_sessions）+ RLS 初稿定稿
- [ ] CI 双端构建流水线跑通（一次 push 双产物）
- [x] 素材管线方案定稿 + 批量压缩脚本落地（38 张，310.8MB → 14.5MB；`scripts/ImageOptimizer.java`）
- [ ] design tokens 仓库可用，双端引用同一常量
- [ ] artwork 版权登记留档
- [ ] 决策 D1–D11 归档完成

---

## 4. 风险与预案（Phase 0 专属）

| # | 风险 | 影响 | 预案 |
| :--- | :--- | :--- | :--- |
| P-1 | 没有 Mac / Xcode 环境（0.1） | iOS 侧全盘受阻 | W1 内解决（买 Mac mini / 云 Mac）；绝不拖到 W3 |
| P-2 | Apple Developer 审核慢 | 证书/TestFlight 延后 | W1 第一天提交；审核期间并行做 W2~W3 任务 |
| P-3 | CMP 工具链版本兼容问题 | 排错吃掉整周 | W1 先验证官方模板；锁定版本组合写进 README |
| P-4 | 旧代码迁移比预期大（Room KMP API 差异、Android-only API 多） | 周计划失守 | **范围裁剪**：先迁核心（计时/猫咪/数据/标签），声景 DSP、图表等允许后移 Phase 2；宁可功能后移，不拖里程碑 |
| P-5 | 单人负荷过载 | 倦怠、质量下滑 | 严格执行每周 iOS 验证日与周五复盘；W4 留缓冲；超载时启用计划表 Phase 2 裁剪杠杆 |
