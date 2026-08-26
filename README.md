# Glim Focus

> **KMP + Compose Multiplatform 双端应用**（Android + iOS，包名/Bundle ID：`com.chaozheng.glim`）
>
> 产品文档见仓库根目录 `# Glim Focus · *.md`（项目说明 / 差距分析 / 双端计划 / 皮肤图鉴 / Phase 0 周级任务清单）。
> 当前基座为 JetBrains 官方 [KMP-App-Template](https://github.com/Kotlin/KMP-App-Template)（Museum 示例），用于验证双端工具链。

## 构建

```bash
# Android debug
./gradlew :androidApp:assembleDebug   # Windows: gradlew.bat

# iOS（需 macOS + Xcode，在 Mac 上执行）
cd iosApp && xcodebuild -scheme iosApp -configuration Debug -sdk iphonesimulator -arch arm64 CODE_SIGNING_ALLOWED='NO'
```

> 沙箱/受限环境下需重定向用户目录（普通终端可忽略）：
> ```bash
> export GRADLE_USER_HOME=<workspace>/.gradle-home
> export ANDROID_USER_HOME=<workspace>/.android-home
> ```

## 模板说明（待替换）

以下为官方模板（Museum 示例）自带内容，作为工具链验证基座，将随 Glim 功能开发逐步替换：
- `shared/`：KMP 共享模块（commonMain 业务+UI / androidMain / iosMain）
- `androidApp/`：Android 入口
- `iosApp/`：iOS 入口（SwiftUI 壳 + Xcode 工程）
- 依赖：Compose Multiplatform、Navigation、Ktor、Coil、Koin、kotlinx.serialization
- 数据源：Metropolitan Museum API 示例（`list.json`）

---

## 模板原文（KMP-App-Template）

[![official project](http://jb.gg/badges/official.svg)](https://confluence.jetbrains.com/display/ALL/JetBrains+on+GitHub)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

This is a basic Kotlin Multiplatform app template for Android and iOS. It includes shared business logic and data handling, and a shared UI implementation using Compose Multiplatform.

> The template is also available [with native UI written in Jetpack Compose and SwiftUI](https://github.com/kotlin/KMP-App-Template-Native).
>
> The [`kotlin-toolchain` branch](https://github.com/Kotlin/KMP-App-Template/tree/kotlin-toolchain) showcases the same project configured with the [Kotlin Toolchain](https://github.com/JetBrains/kotlin-toolchain).

![Screenshots of the app](images/screenshots.png)

### Technologies

The data displayed by the app is from [The Metropolitan Museum of Art Collection API](https://metmuseum.github.io/).

The app uses the following multiplatform dependencies in its implementation:

- [Compose Multiplatform](https://jb.gg/compose) for UI
- [Compose Navigation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-navigation-routing.html)
- [Ktor](https://ktor.io/) for networking
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) for JSON handling
- [Coil](https://github.com/coil-kt/coil) for image loading
- [Koin](https://github.com/InsertKoinIO/koin) for dependency injection

> These are just some of the possible libraries to use for these tasks with Kotlin Multiplatform, and their usage here isn't a strong recommendation for these specific libraries over the available alternatives. You can find a wide variety of curated multiplatform libraries in the [kmp-awesome](https://github.com/terrakok/kmp-awesome) repository.
