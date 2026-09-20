# Glim Focus

一个不惩罚你的专注应用：陪你坐着的猫会长大，会写日记，每周给你写一封信。
断一天不会失去任何东西 —— **不卖进度，成长与收集只能靠真实的专注时间换取。**

- **技术栈**：Kotlin Multiplatform（Android + iOS）、Compose Multiplatform、Room、Koin
- **官网**：<https://glim-app.online>
- **状态**：v1.0 双端审核中（2026-09-20）

## 代码结构

| 路径 | 内容 |
| :--- | :--- |
| `shared/` | 共享模块：领域逻辑、数据层（Room）、Compose UI、双端 expect/actual |
| `androidApp/` | Android 宿主 |
| `iosApp/` | iOS 宿主（Xcode 工程 + Xcode Cloud 的 `ci_scripts/`） |
| `web/` | 官网与 `/words`（Cloudflare Workers） |
| `backend/` | Supabase schema 与配置说明（v1.2 同步用，v1.0 未启用） |
| `tools/` `artwork/` | 版本号校验等脚本、商店素材与生成脚本 |

## 常用命令

```bash
./gradlew :shared:iosSimulatorArm64Test      # 共享层单测（iOS 模拟器）
./gradlew :shared:testAndroidHostTest        # 共享层单测（Android 宿主 JVM）
./gradlew :androidApp:assembleDebug          # Android 调试包
./gradlew :androidApp:bundleRelease          # Android 上架包（AAB）
```

首次克隆后执行一次，启用仓库内置的推送前检查：

```bash
git config core.hooksPath .githooks
```

## 文档

**全部文档已归类到 [`docs/`](docs/)，入口是 [docs/README.md](docs/README.md)。**

最常用的三份：

- **[现在要做什么](docs/00-现在要做什么.md)** —— 当前待办的唯一入口
- **[功能清单与使用说明](docs/01-产品与设计/功能清单与使用说明.md)** —— 已交付的功能与怎么用
- **[Bug 台账](docs/03-测试与质量/Bug台账.md)** —— 踩过的坑与教训
