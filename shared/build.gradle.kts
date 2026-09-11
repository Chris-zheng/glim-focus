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

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.appcompat) // Per-app language（API<33 向后兼容）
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
