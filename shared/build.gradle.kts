import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.ksp)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    androidLibrary {
        namespace = "com.chaozheng.glim.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        // 启用 Android 宿主测试（JVM），让 commonTest 能在 Windows 上直接跑。
        //
        // 起因：commonTest 里一直有测试（计时器判定、日记选句等），但此前只有
        // iOS 目标会执行它们 —— Gradle 会警告 "commonTest source directory exists,
        // but android host tests are not enabled"。结果是逻辑回归只能等 iOS CI
        // 或内测发现（code 4 的"倒计时到点不结算"就是这么漏出去的）。
        // 打开之后 `gradlew :shared:testAndroidHostTest` 在本地就能拦住这类问题。
        withHostTest {}

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
    }

    sourceSets {
        // RevenueCat KMP 的 iOS 实现走 cinterop 调原生 StoreKit，需要这个 opt-in。
        // 放在 sourceSets 级别而不是逐文件 @OptIn：我们自己的代码里并不直接碰
        // cinterop 类型，是 SDK 的 iOS actual 需要它（A-5 §三 最后一行）。
        named { it.lowercase().startsWith("ios") }.configureEach {
            languageSettings { optIn("kotlinx.cinterop.ExperimentalForeignApi") }
        }

        androidMain.dependencies {
            implementation(libs.androidx.appcompat) // Per-app language（API<33 向后兼容）
            implementation(libs.androidx.activity.compose) // 物理/侧滑返回键拦截
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.ktor.client.okhttp) // Supabase 网络引擎（Android）
            implementation(libs.posthog.android) // 匿名行为分析（PostHog）
            implementation(libs.play.review) // Play In-App Review（评分引导）
        }
        iosMain.dependencies {
            // iOS 需要 bundled SQLite 驱动（Room KMP）
            implementation(libs.sqlite.bundled)
            implementation(libs.ktor.client.darwin) // Supabase 网络引擎（iOS）
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        iosTest.dependencies {
            // 迁移测试要在真的 SQLite 上跑一遍 ALTER TABLE —— 只断言 SQL 字符串
            // 抓不到"表名写错""列类型不对"这类真实故障。
            //
            // 放 iosTest 而不是 commonTest：Android 宿主测试跑在普通 JVM 上，
            // sqlite-bundled 的 android 变体要靠 Android 的方式加载 .so，
            // 在宿主 JVM 上会 ExceptionInInitializerError（CI 上实测）。
            // 迁移 SQL 与平台无关，在 iOS 目标上验过即可。
            implementation(libs.sqlite.bundled)
        }

        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)

            implementation(libs.koin.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.androidx.lifecycle.runtimeCompose) // 生命周期（宽容保护 / 状态收集）

            // Room KMP（离线优先本地库，跨端共用）
            implementation(libs.room.runtime)

            // RevenueCat（T2 内购：两端共用一套权益判定）
            // Android 侧会带入 Play Billing 与 AndroidX App Startup ——
            // ⚠️ 不要删 androidx.startup.InitializationProvider，SDK 靠它拿 Context（A-5 §六·7）
            implementation(libs.purchases.kmp.core)

            // Supabase（M1 账号 + 跨端同步）
            implementation(libs.supabase.core)
            implementation(libs.supabase.auth)
            implementation(libs.supabase.postgrest)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)

    // Room KMP 编译器（KSP）：为每个 target 配置
    add("kspAndroid", libs.room.compiler)
    add("kspIosArm64", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.chaozheng.glim.shared.generated.resources"
}
